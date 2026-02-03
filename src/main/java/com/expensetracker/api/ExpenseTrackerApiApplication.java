package com.expensetracker.api;

import com.expensetracker.api.config.DotenvConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ExpenseTrackerApiApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(ExpenseTrackerApiApplication.class);
		app.addInitializers(new DotenvConfig());
		app.run(args);
	}

}
