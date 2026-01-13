package com.recycle.desktop;

import com.recycle.desktop.service.DatabaseService;
import com.recycle.desktop.util.NavigationManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the ReCycle Desktop Application.
 * A JavaFX-based desktop application for recycling waste pickup management.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize database connection and create tables if they don't exist
        DatabaseService.getInstance().initialize();
        
        // Set up navigation manager to handle view switching
        NavigationManager.getInstance().setPrimaryStage(primaryStage);
        
        // Configure the main application window
        primaryStage.setTitle("ReCycle - Waste Recycling Management");
        primaryStage.setMinWidth(1000);  // Minimum width for proper UI display
        primaryStage.setMinHeight(700);  // Minimum height for proper UI display
        
        // Begin at the login screen - users must authenticate first
        NavigationManager.getInstance().navigateTo("login");
        
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Clean up database connections and resources when app closes
        DatabaseService.getInstance().shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
