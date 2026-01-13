package com.recycle.desktop.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages navigation between different views in the application.
 * Implements singleton pattern for centralized navigation control.
 */
public class NavigationManager {
    private static NavigationManager instance;
    private Stage primaryStage;
    private Scene mainScene;
    private final Map<String, String> viewPaths;

    private NavigationManager() {
        viewPaths = new HashMap<>();
        // Auth views
        viewPaths.put("login", "/fxml/LoginView.fxml");
        viewPaths.put("signup", "/fxml/SignUpView.fxml");
        
        // Main dashboard views
        viewPaths.put("resident-dashboard", "/fxml/ResidentDashboard.fxml");
        viewPaths.put("admin-dashboard", "/fxml/AdminDashboard.fxml");
        viewPaths.put("collector-dashboard", "/fxml/CollectorDashboard.fxml");
        
        // Feature views
        viewPaths.put("add-request", "/fxml/AddRequestView.fxml");
        viewPaths.put("chat", "/fxml/ChatView.fxml");
    }

    public static synchronized NavigationManager getInstance() {
        if (instance == null) {
            instance = new NavigationManager();
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void navigateTo(String viewName) {
        String fxmlPath = viewPaths.get(viewName);
        if (fxmlPath == null) {
            System.err.println("View not found: " + viewName);
            return;
        }

        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                System.err.println("FXML resource not found: " + fxmlPath);
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            
            if (mainScene == null) {
                mainScene = new Scene(root, 1200, 800);
                URL cssResource = getClass().getResource("/css/styles.css");
                if (cssResource != null) {
                    mainScene.getStylesheets().add(cssResource.toExternalForm());
                }
                primaryStage.setScene(mainScene);
            } else {
                mainScene.setRoot(root);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public <T> T navigateToWithController(String viewName) {
        String fxmlPath = viewPaths.get(viewName);
        if (fxmlPath == null) {
            System.err.println("View not found: " + viewName);
            return null;
        }

        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                System.err.println("FXML resource not found: " + fxmlPath);
                return null;
            }
            
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            
            if (mainScene == null) {
                mainScene = new Scene(root, 1200, 800);
                URL cssResource = getClass().getResource("/css/styles.css");
                if (cssResource != null) {
                    mainScene.getStylesheets().add(cssResource.toExternalForm());
                }
                primaryStage.setScene(mainScene);
            } else {
                mainScene.setRoot(root);
            }
            
            return loader.getController();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Parent loadView(String fxmlPath) throws IOException {
        URL resource = getClass().getResource(fxmlPath);
        if (resource == null) {
            throw new IOException("FXML resource not found: " + fxmlPath);
        }
        FXMLLoader loader = new FXMLLoader(resource);
        return loader.load();
    }

    public <T> T loadViewWithController(String fxmlPath) throws IOException {
        URL resource = getClass().getResource(fxmlPath);
        if (resource == null) {
            throw new IOException("FXML resource not found: " + fxmlPath);
        }
        FXMLLoader loader = new FXMLLoader(resource);
        loader.load();
        return loader.getController();
    }
}
