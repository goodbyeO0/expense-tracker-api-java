package com.expensetracker.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.ResponseFormatJsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

@Slf4j
@Service
public class OpenAiService {

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String model;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Extract transaction details from PDF using OpenAI
     *
     * @param pdfPath Path to the PDF file
     * @return ReceiptData with extracted information
     */
    public ReceiptData extractFromPdf(Path pdfPath) throws IOException {
        log.debug("Extracting data from PDF: {}", pdfPath);

        // Extract text from PDF
        String text = extractTextFromPdf(pdfPath);
        log.debug("Extracted text length: {} characters", text.length());

        // Initialize OpenAI client
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .build();

        // Build ChatCompletion params
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .addUserMessage(buildPrompt(text))
                .model(model)
                .temperature(0.0)
                .responseFormat(ChatCompletionCreateParams.ResponseFormat.ofJsonObject(
                        ResponseFormatJsonObject.builder().build()))
                .build();

        // Call OpenAI API
        ChatCompletion chatCompletion = client.chat().completions().create(params);
        String extractedData = chatCompletion.choices().get(0).message().content().orElse("No content");

        log.debug("OpenAI response: {}", extractedData);

        // Parse JSON response
        return parseReceiptData(extractedData);
    }

    /**
     * Extract text from PDF using PDFBox
     */
    private String extractTextFromPdf(Path pdfPath) throws IOException {
        File file = pdfPath.toFile();
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper textStripper = new PDFTextStripper();
            textStripper.setStartPage(1);
            textStripper.setEndPage(document.getNumberOfPages());
            return textStripper.getText(document);
        }
    }

    /**
     * Build prompt for OpenAI
     */
    private String buildPrompt(String text) {
        return """
                You are a banking transaction extractor. Extract the following fields from the receipt/text below and return as JSON:
                - amount: the transaction amount (include currency symbol if present)
                - recipient_name: the name of the person/business receiving the payment
                - bank_name: the bank name
                - date: transaction date (in DD/MM/YYYY or similar format)
                - time: transaction time (in HH:MM or similar format)
                - reference_id: the transaction reference number

                Return ONLY a valid JSON object with this exact format:
                {
                    "amount": "...",
                    "recipient_name": "...",
                    "bank_name": "...",
                    "date": "...",
                    "time": "...",
                    "reference_id": "..."
                }

                If a field cannot be found, use "N/A" for that field.

                Here is the text to extract from:
                ----------------------------------------
                %s
                ----------------------------------------
                """.formatted(text);
    }

    /**
     * Parse JSON response from OpenAI
     */
    private ReceiptData parseReceiptData(String jsonData) {
        try {
            JsonNode root = objectMapper.readTree(jsonData);

            return ReceiptData.builder()
                    .amount(root.has("amount") ? root.get("amount").asText() : "N/A")
                    .recipientName(root.has("recipient_name") ? root.get("recipient_name").asText() : "N/A")
                    .bankName(root.has("bank_name") ? root.get("bank_name").asText() : "N/A")
                    .date(root.has("date") ? root.get("date").asText() : "N/A")
                    .time(root.has("time") ? root.get("time").asText() : "N/A")
                    .referenceId(root.has("reference_id") ? root.get("reference_id").asText() : "N/A")
                    .build();
        } catch (Exception e) {
            log.error("Failed to parse receipt data: {}", jsonData, e);
            throw new RuntimeException("Failed to parse receipt data from OpenAI response", e);
        }
    }

    /**
     * DTO for receipt data extracted by OpenAI
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ReceiptData {
        private String amount;
        private String recipientName;
        private String bankName;
        private String date;
        private String time;
        private String referenceId;
    }
}
