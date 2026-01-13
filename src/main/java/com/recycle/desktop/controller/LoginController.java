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
 * Controller for the Login view.
 * Handles user authentication and navigation to appropriate dashboard based on role.
 */
public class LoginController implements Initializable {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button loginButton;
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
        emailField.textProperty().addListener((obs, old, newVal) -> clearError());
        passwordField.textProperty().addListener((obs, old, newVal) -> clearError());
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String selectedRole = roleComboBox.getValue();

        // Basic input validation
        if (email.isEmpty()) {
            showError("Please enter your email");
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter your password");
            return;
        }

        setLoading(true);

        // Perform authentication in background thread to avoid UI freezing
        new Thread(() -> {
            // Check credentials against database
            User user = databaseService.authenticateUser(email, password);
            
            // Return to UI thread to update interface
            Platform.runLater(() -> {
                setLoading(false);
                
                if (user == null) {
                    showError("Invalid email or password");
                    return;
                }

                // Verify that the user is trying to login with the correct role
                UserRole expectedRole = UserRole.valueOf(selectedRole.toUpperCase());
                if (user.getRole() != expectedRole) {
                    showError("Access denied. You are not registered as a " + selectedRole);
                    return;
                }

                // Login successful! Store session and navigate to appropriate dashboard
                sessionService.setCurrentUser(user);
                navigateToDashboard(user.getRole());
            });
        }).start();
    }

    @FXML
    private void handleSignUp() {
        NavigationManager.getInstance().navigateTo("signup");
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
        loginButton.setDisable(loading);
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        roleComboBox.setDisable(loading);
    }
}
