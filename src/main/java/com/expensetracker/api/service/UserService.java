package com.expensetracker.api.service;

import com.expensetracker.api.entity.User;
import com.expensetracker.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CategoryService categoryService;

    public List<User> allUsers() {
        List<User> users = new ArrayList<>();
        userRepository.findAll().forEach(users::add);
        return users;
    }

    /**
     * Initialize default categories for a new user
     * Called after user registration
     */
    public void initializeUserData(User user) {
        log.debug("Initializing default data for new user: {}", user.getId());
        categoryService.initializeDefaultCategories(user.getId());
        log.info("Default data initialized for user: {}", user.getId());
    }
}
