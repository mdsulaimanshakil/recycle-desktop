package com.recycle.desktop.controller;

import com.recycle.desktop.model.PickupRequest;
import com.recycle.desktop.model.User;
import com.recycle.desktop.service.DatabaseService;
import com.recycle.desktop.service.SessionService;
import com.recycle.desktop.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the Collector Dashboard.
 * Collectors can view and manage their assigned pickup tasks.
 */
public class CollectorDashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label welcomeLabel;
    @FXML private Button tasksButton;
    @FXML private Button chatButton;
    @FXML private Button profileButton;

    private final DatabaseService databaseService = DatabaseService.getInstance();
    private final SessionService sessionService = SessionService.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        User user = sessionService.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername() + " (Collector)");
        }
        
        // Show tasks by default
        showTasks();
    }

    @FXML
    private void handleLogout() {
        sessionService.logout();
        NavigationManager.getInstance().navigateTo("login");
    }

    @FXML
    public void showTasks() {
        setActiveButton(tasksButton);
        loadTasks();
    }

    @FXML
    public void showChat() {
        setActiveButton(chatButton);
        try {
            URL resource = getClass().getResource("/fxml/ChatView.fxml");
            if (resource != null) {
                FXMLLoader loader = new FXMLLoader(resource);
                Parent chatView = loader.load();
                contentArea.getChildren().setAll(chatView);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void showProfile() {
        setActiveButton(profileButton);
        loadProfile();
    }

    private void loadTasks() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("📋 My Assigned Tasks");
        title.getStyleClass().add("section-title");
        container.getChildren().add(title);

        String collectorId = sessionService.getCurrentUserId();
        List<PickupRequest> tasks = databaseService.getRequestsAssignedTo(collectorId);

        if (tasks.isEmpty()) {
            VBox emptyState = createEmptyState("📭", "No tasks assigned", 
                "You currently have no pickup tasks assigned");
            container.getChildren().add(emptyState);
        } else {
            VBox tasksList = new VBox(10);
            for (PickupRequest task : tasks) {
                tasksList.getChildren().add(createTaskCard(task));
            }
            ScrollPane scrollPane = new ScrollPane(tasksList);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            VBox.setVgrow(scrollPane, Priority.ALWAYS);
            container.getChildren().add(scrollPane);
        }

        contentArea.getChildren().setAll(container);
    }

    private HBox createTaskCard(PickupRequest task) {
        HBox card = new HBox(15);
        card.getStyleClass().add("request-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));

        VBox details = new VBox(5);
        HBox.setHgrow(details, Priority.ALWAYS);

        Label titleLabel = new Label("Task #" + task.getRequestId());
        titleLabel.getStyleClass().add("request-title");

        Label wasteLabel = new Label("🗑 " + task.getSummary());
        wasteLabel.getStyleClass().add("request-detail");

        Label residentLabel = new Label("👤 Resident: " + (task.getResidentName() != null ? task.getResidentName() : "Unknown"));
        residentLabel.getStyleClass().add("request-detail");

        Label addressLabel = new Label("📍 " + (task.getAddress() != null ? task.getAddress() : task.getCoordinates()));
        addressLabel.getStyleClass().add("request-detail");

        Label coordsLabel = new Label("🌐 Coordinates: " + task.getCoordinates());
        coordsLabel.getStyleClass().add("request-detail");

        details.getChildren().addAll(titleLabel, wasteLabel, residentLabel, addressLabel, coordsLabel);

        VBox buttonBox = new VBox(8);
        buttonBox.setAlignment(Pos.CENTER);

        Label statusLabel = new Label(task.getStatus().getDisplayName());
        statusLabel.getStyleClass().add("status-assigned");

        Button mapButton = new Button("📍 View Map");
        mapButton.getStyleClass().add("secondary-button");
        mapButton.setStyle("-fx-font-size: 12px; -fx-padding: 5 10;");
        mapButton.setOnAction(e -> openMap(task.getLatitude(), task.getLongitude()));

        Button completeButton = new Button("✅ Complete");
        completeButton.getStyleClass().add("action-button");
        completeButton.setOnAction(e -> showCompleteDialog(task));

        buttonBox.getChildren().addAll(statusLabel, mapButton, completeButton);

        card.getChildren().addAll(details, buttonBox);
        return card;
    }

    private void openMap(double latitude, double longitude) {
        String url = String.format("https://www.openstreetmap.org/?mlat=%f&mlon=%f#map=15/%f/%f", 
            latitude, longitude, latitude, longitude);
        
        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Location");
            alert.setHeaderText("Pickup Location");
            alert.setContentText("Coordinates: " + latitude + ", " + longitude + "\n\nOpen this in your browser:\n" + url);
            alert.showAndWait();
        }
    }

    private void showCompleteDialog(PickupRequest task) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Complete Task");
        dialog.setHeaderText("Award points for this pickup");

        ButtonType awardButtonType = new ButtonType("Award & Complete", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(awardButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(20, 100, 10, 10));

        // Task details
        Label residentLabel = new Label("Resident: " + (task.getResidentName() != null ? task.getResidentName() : "Unknown"));
        Label wasteLabel = new Label("Waste: " + task.getSummary());
        
        // Suggested points (10 points per kg)
        long suggestedPoints = Math.round(task.getTotalWeight() * 10);
        
        TextField pointsField = new TextField(String.valueOf(suggestedPoints));
        pointsField.setPromptText("Points to award");

        Label suggestionLabel = new Label("(Suggested: 10 pts/kg)");
        suggestionLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #757575;");

        grid.add(residentLabel, 0, 0, 2, 1);
        grid.add(wasteLabel, 0, 1, 2, 1);
        grid.add(new Label("Points to award:"), 0, 2);
        grid.add(pointsField, 1, 2);
        grid.add(suggestionLabel, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        result.ifPresent(response -> {
            if (response == awardButtonType) {
                try {
                    long points = Long.parseLong(pointsField.getText().trim());
                    if (points <= 0) {
                        showError("Points must be greater than 0");
                        return;
                    }

                    // Award points to resident
                    databaseService.addUserPoints(task.getUserId(), points);
                    
                    // Complete the request
                    databaseService.completeRequest(task.getRequestId(), points);
                    
                    // Refresh the task list
                    showTasks();
                    
                    Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                    successAlert.setTitle("Success");
                    successAlert.setHeaderText(null);
                    successAlert.setContentText("Task completed! " + points + " points awarded to resident.");
                    successAlert.showAndWait();
                } catch (NumberFormatException e) {
                    showError("Please enter a valid number for points");
                }
            }
        });
    }

    private void loadProfile() {
        User user = sessionService.getCurrentUser();
        if (user == null) return;

        VBox container = new VBox(30);
        container.setAlignment(Pos.CENTER);
        container.getStyleClass().add("profile-container");
        container.setMaxWidth(500);

        Label avatar = new Label("👷");
        avatar.getStyleClass().add("profile-avatar");

        Label nameLabel = new Label(user.getUsername());
        nameLabel.getStyleClass().add("profile-name");

        Label roleLabel = new Label("COLLECTOR");
        roleLabel.setStyle("-fx-background-color: #7b1fa2; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 15;");

        Label locationLabel = new Label("📍 " + user.getLocation());
        locationLabel.getStyleClass().add("profile-location");

        Label emailLabel = new Label("✉ " + user.getEmail());
        emailLabel.getStyleClass().add("profile-location");

        Button editButton = new Button("Edit Profile");
        editButton.getStyleClass().add("secondary-button");
        editButton.setOnAction(e -> showEditProfileDialog(user));

        container.getChildren().addAll(avatar, nameLabel, roleLabel, locationLabel, emailLabel, editButton);
        contentArea.getChildren().setAll(container);
    }

    private void showEditProfileDialog(User user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText("Update your profile information");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField cityField = new TextField(user.getCity());
        TextField countryField = new TextField(user.getCountry());

        grid.add(new Label("City:"), 0, 0);
        grid.add(cityField, 1, 0);
        grid.add(new Label("Country:"), 0, 1);
        grid.add(countryField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(response -> {
            if (response == saveButtonType) {
                user.setCity(cityField.getText().trim());
                user.setCountry(countryField.getText().trim());
                databaseService.updateUser(user);
                sessionService.refreshCurrentUser();
                loadProfile();
            }
        });
    }

    private VBox createEmptyState(String icon, String title, String subtitle) {
        VBox emptyState = new VBox(10);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.getStyleClass().add("empty-state");
        emptyState.setPadding(new Insets(50));

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("empty-state-icon");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("empty-state-text");

        emptyState.getChildren().addAll(iconLabel, titleLabel, subtitleLabel);
        return emptyState;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setActiveButton(Button activeButton) {
        tasksButton.getStyleClass().remove("sidebar-button-active");
        chatButton.getStyleClass().remove("sidebar-button-active");
        profileButton.getStyleClass().remove("sidebar-button-active");
        
        activeButton.getStyleClass().add("sidebar-button-active");
    }
}
