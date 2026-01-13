package com.recycle.desktop.controller;

import com.recycle.desktop.model.User;
import com.recycle.desktop.model.User.UserRole;
import com.recycle.desktop.service.DatabaseService;
import com.recycle.desktop.service.SessionService;
import com.recycle.desktop.util.NavigationManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Sign Up view.
 * Handles new user registration with validation.
 */
public class SignUpController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField cityField;
    @FXML private TextField countryField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button registerButton;
    @FXML private Label errorLabel;
    @FXML private ProgressIndicator progressIndicator;

    private final DatabaseService databaseService = DatabaseService.getInstance();
    private final SessionService sessionService = SessionService.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize role combo box
        roleComboBox.getItems().addAll("Resident", "Collector", "Admin");
        roleComboBox.setValue("Resident");
        
        // Clear error on input change
        usernameField.textProperty().addListener((obs, old, newVal) -> clearError());
        emailField.textProperty().addListener((obs, old, newVal) -> clearError());
        passwordField.textProperty().addListener((obs, old, newVal) -> clearError());
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String city = cityField.getText().trim();
        String country = countryField.getText().trim();
        String selectedRole = roleComboBox.getValue();

        // Validate username format (lowercase start, alphanumeric, max 17 chars)
        if (!User.isValidUsername(username)) {
            showError("Invalid username. Must start with lowercase letter, contain only letters/numbers, max 17 chars.");
            usernameField.requestFocus();
            return;
        }

        // Validate email format
        if (!User.isValidEmail(email)) {
            showError("Please enter a valid email address");
            emailField.requestFocus();
            return;
        }

        // Ensure password meets minimum security requirements
        if (!User.isValidPassword(password)) {
            showError("Password must be at least 6 characters");
            passwordField.requestFocus();
            return;
        }

        setLoading(true);

        // Perform registration checks in background thread
        new Thread(() -> {
            // Check if username is already taken
            if (databaseService.isUsernameTaken(username)) {
                Platform.runLater(() -> {
                    setLoading(false);
                    showError("Username is already taken");
                    usernameField.requestFocus();
                });
                return;
            }

            // Check if email is already registered
            if (databaseService.isEmailTaken(email)) {
                Platform.runLater(() -> {
                    setLoading(false);
                    showError("Email is already registered");
                    emailField.requestFocus();
                });
                return;
            }

            // All validations passed - create the new user account
            UserRole role = UserRole.valueOf(selectedRole.toUpperCase());
            User newUser = databaseService.createUser(email, username, password, city, country, role);

            Platform.runLater(() -> {
                setLoading(false);
                
                if (newUser == null) {
                    showError("Failed to create account. Please try again.");
                    return;
                }

                // Auto-login after registration
                sessionService.setCurrentUser(newUser);
                navigateToDashboard(newUser.getRole());
            });
        }).start();
    }

    @FXML
    private void handleLogin() {
        NavigationManager.getInstance().navigateTo("login");
    }

    private void navigateToDashboard(UserRole role) {
        switch (role) {
            case RESIDENT:
                NavigationManager.getInstance().navigateTo("resident-dashboard");
                break;
            case COLLECTOR:
                NavigationManager.getInstance().navigateTo("collector-dashboard");
                break;
            case ADMIN:
                NavigationManager.getInstance().navigateTo("admin-dashboard");
                break;
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }

    private void setLoading(boolean loading) {
        progressIndicator.setVisible(loading);
        registerButton.setDisable(loading);
        usernameField.setDisable(loading);
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        cityField.setDisable(loading);
        countryField.setDisable(loading);
        roleComboBox.setDisable(loading);
    }
}
