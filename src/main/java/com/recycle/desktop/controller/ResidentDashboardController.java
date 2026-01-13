package com.recycle.desktop.controller;

import com.recycle.desktop.model.LeaderboardEntry;
import com.recycle.desktop.model.PickupRequest;
import com.recycle.desktop.model.User;
import com.recycle.desktop.service.DatabaseService;
import com.recycle.desktop.service.SessionService;
import com.recycle.desktop.util.NavigationManager;
import javafx.application.Platform;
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
import java.util.ResourceBundle;

/**
 * Controller for the Resident Dashboard.
 * Main interface for residents to manage their pickup requests and view leaderboard.
 */
public class ResidentDashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label welcomeLabel;
    @FXML private Label pointsLabel;
    @FXML private Button homeButton;
    @FXML private Button addButton;
    @FXML private Button chatButton;
    @FXML private Button leaderboardButton;
    @FXML private Button profileButton;

    private final DatabaseService databaseService = DatabaseService.getInstance();
    private final SessionService sessionService = SessionService.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        User user = sessionService.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername());
            pointsLabel.setText("⭐ " + user.getPoints() + " pts");
        }
        
        // Show home view by default
        showHome();
    }

    @FXML
    private void handleLogout() {
        sessionService.logout();
        NavigationManager.getInstance().navigateTo("login");
    }

    @FXML
    public void showHome() {
        setActiveButton(homeButton);
        refreshUserData();
        loadMyRequests();
    }

    @FXML
    public void showAddRequest() {
        setActiveButton(addButton);
        try {
            URL resource = getClass().getResource("/fxml/AddRequestView.fxml");
            if (resource != null) {
                FXMLLoader loader = new FXMLLoader(resource);
                Parent addRequestView = loader.load();
                AddRequestController controller = loader.getController();
                controller.setDashboardController(this);
                contentArea.getChildren().setAll(addRequestView);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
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
    public void showLeaderboard() {
        setActiveButton(leaderboardButton);
        loadLeaderboard();
    }

    @FXML
    public void showProfile() {
        setActiveButton(profileButton);
        loadProfile();
    }

    private void loadMyRequests() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_LEFT);
        
        Label title = new Label("My Pickup Requests");
        title.getStyleClass().add("section-title");
        container.getChildren().add(title);

        String userId = sessionService.getCurrentUserId();
        List<PickupRequest> requests = databaseService.getRequestsByUserId(userId);

        if (requests.isEmpty()) {
            VBox emptyState = createEmptyState("📦", "No active requests", 
                "Click 'New Request' to submit a pickup request");
            container.getChildren().add(emptyState);
        } else {
            VBox requestsList = new VBox(10);
            for (PickupRequest request : requests) {
                requestsList.getChildren().add(createRequestCard(request));
            }
            ScrollPane scrollPane = new ScrollPane(requestsList);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            VBox.setVgrow(scrollPane, Priority.ALWAYS);
            container.getChildren().add(scrollPane);
        }

        contentArea.getChildren().setAll(container);
    }

    private HBox createRequestCard(PickupRequest request) {
        HBox card = new HBox(15);
        card.getStyleClass().add("request-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));

        VBox details = new VBox(5);
        HBox.setHgrow(details, Priority.ALWAYS);

        Label titleLabel = new Label(request.getSummary());
        titleLabel.getStyleClass().add("request-title");

        Label addressLabel = new Label("📍 " + (request.getAddress() != null ? request.getAddress() : "Address not specified"));
        addressLabel.getStyleClass().add("request-detail");

        Label dateLabel = new Label("📅 " + request.getFormattedCreatedAt());
        dateLabel.getStyleClass().add("request-detail");

        if (request.getCollectorName() != null) {
            Label collectorLabel = new Label("👷 Assigned to: " + request.getCollectorName());
            collectorLabel.getStyleClass().add("request-detail");
            details.getChildren().addAll(titleLabel, addressLabel, dateLabel, collectorLabel);
        } else {
            details.getChildren().addAll(titleLabel, addressLabel, dateLabel);
        }

        Label statusLabel = new Label(request.getStatus().getDisplayName());
        statusLabel.getStyleClass().add("status-" + request.getStatus().name().toLowerCase());

        card.getChildren().addAll(details, statusLabel);
        return card;
    }

    private void loadLeaderboard() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("🏆 Leaderboard");
        title.getStyleClass().add("section-title");

        List<LeaderboardEntry> entries = databaseService.getLeaderboard(50);

        VBox leaderboardList = new VBox(0);
        leaderboardList.getStyleClass().add("leaderboard-container");
        leaderboardList.setMaxWidth(600);

        if (entries.isEmpty()) {
            Label emptyLabel = new Label("No entries yet. Start recycling to appear on the leaderboard!");
            emptyLabel.getStyleClass().add("empty-state-text");
            leaderboardList.getChildren().add(emptyLabel);
        } else {
            for (LeaderboardEntry entry : entries) {
                HBox item = createLeaderboardItem(entry);
                leaderboardList.getChildren().add(item);
            }
        }

        ScrollPane scrollPane = new ScrollPane(leaderboardList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        container.getChildren().addAll(title, scrollPane);
        contentArea.getChildren().setAll(container);
    }

    private HBox createLeaderboardItem(LeaderboardEntry entry) {
        HBox item = new HBox(20);
        item.getStyleClass().add("leaderboard-item");
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 20, 12, 20));

        if (entry.getRank() <= 3) {
            item.getStyleClass().add("rank-" + entry.getRank());
        }

        Label rankLabel = new Label(entry.getRankDisplay());
        rankLabel.getStyleClass().add("leaderboard-rank");
        rankLabel.setMinWidth(50);

        Label nameLabel = new Label(entry.getUsername());
        nameLabel.getStyleClass().add("leaderboard-name");
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        // Highlight current user
        if (entry.getUserId().equals(sessionService.getCurrentUserId())) {
            nameLabel.setText(entry.getUsername() + " (You)");
            nameLabel.setStyle("-fx-text-fill: #2e7d32;");
        }

        Label pointsLabel = new Label(entry.getPoints() + " pts");
        pointsLabel.getStyleClass().add("leaderboard-points");

        item.getChildren().addAll(rankLabel, nameLabel, pointsLabel);
        return item;
    }

    private void loadProfile() {
        User user = sessionService.getCurrentUser();
        if (user == null) return;

        // Refresh user data
        sessionService.refreshCurrentUser();
        user = sessionService.getCurrentUser();

        VBox container = new VBox(30);
        container.setAlignment(Pos.CENTER);
        container.getStyleClass().add("profile-container");
        container.setMaxWidth(500);

        // Avatar
        Label avatar = new Label("👤");
        avatar.getStyleClass().add("profile-avatar");

        // Name
        Label nameLabel = new Label(user.getUsername());
        nameLabel.getStyleClass().add("profile-name");

        // Role badge
        Label roleLabel = new Label(user.getRole().name());
        roleLabel.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 15;");

        // Location
        Label locationLabel = new Label("📍 " + user.getLocation());
        locationLabel.getStyleClass().add("profile-location");

        // Email
        Label emailLabel = new Label("✉ " + user.getEmail());
        emailLabel.getStyleClass().add("profile-location");

        // Points card
        VBox pointsCard = new VBox(5);
        pointsCard.setAlignment(Pos.CENTER);
        Label pointsTitleLabel = new Label("Your Points");
        pointsTitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");
        Label pointsValueLabel = new Label(String.valueOf(user.getPoints()));
        pointsValueLabel.getStyleClass().add("profile-points");
        pointsCard.getChildren().addAll(pointsTitleLabel, pointsValueLabel);
        pointsCard.setStyle("-fx-background-color: #2e7d32; -fx-padding: 20; -fx-background-radius: 15;");

        // Edit profile button
        Button editButton = new Button("Edit Profile");
        editButton.getStyleClass().add("secondary-button");
        User finalUser = user;
        editButton.setOnAction(e -> showEditProfileDialog(finalUser));

        container.getChildren().addAll(avatar, nameLabel, roleLabel, locationLabel, emailLabel, pointsCard, editButton);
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

    private void setActiveButton(Button activeButton) {
        homeButton.getStyleClass().remove("sidebar-button-active");
        addButton.getStyleClass().remove("sidebar-button-active");
        chatButton.getStyleClass().remove("sidebar-button-active");
        leaderboardButton.getStyleClass().remove("sidebar-button-active");
        profileButton.getStyleClass().remove("sidebar-button-active");
        
        activeButton.getStyleClass().add("sidebar-button-active");
    }

    public void refreshUserData() {
        sessionService.refreshCurrentUser();
        User user = sessionService.getCurrentUser();
        if (user != null) {
            pointsLabel.setText("⭐ " + user.getPoints() + " pts");
        }
    }
}
