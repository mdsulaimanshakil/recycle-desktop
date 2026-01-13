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
 * Controller for the Admin Dashboard.
 * Admins can view pending requests, assign collectors, and manage users.
 */
public class AdminDashboardController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Label welcomeLabel;
    @FXML private Button requestsButton;
    @FXML private Button chatButton;
    @FXML private Button usersButton;
    @FXML private Button profileButton;

    private final DatabaseService databaseService = DatabaseService.getInstance();
    private final SessionService sessionService = SessionService.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        User user = sessionService.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername() + " (Admin)");
        }
        
        // Show pending requests by default
        showPendingRequests();
    }

    @FXML
    private void handleLogout() {
        sessionService.logout();
        NavigationManager.getInstance().navigateTo("login");
    }

    @FXML
    public void showPendingRequests() {
        setActiveButton(requestsButton);
        loadPendingRequests();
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
    public void showUsers() {
        setActiveButton(usersButton);
        loadUsers();
    }

    @FXML
    public void showProfile() {
        setActiveButton(profileButton);
        loadProfile();
    }

    private void loadPendingRequests() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("📋 Pending Pickup Requests");
        title.getStyleClass().add("section-title");
        container.getChildren().add(title);

        List<PickupRequest> requests = databaseService.getPendingRequests();

        if (requests.isEmpty()) {
            VBox emptyState = createEmptyState("✅", "No pending requests", 
                "All requests have been assigned");
            container.getChildren().add(emptyState);
        } else {
            VBox requestsList = new VBox(10);
            for (PickupRequest request : requests) {
                requestsList.getChildren().add(createAdminRequestCard(request));
            }
            ScrollPane scrollPane = new ScrollPane(requestsList);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            VBox.setVgrow(scrollPane, Priority.ALWAYS);
            container.getChildren().add(scrollPane);
        }

        contentArea.getChildren().setAll(container);
    }

    private HBox createAdminRequestCard(PickupRequest request) {
        HBox card = new HBox(15);
        card.getStyleClass().add("request-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));

        VBox details = new VBox(5);
        HBox.setHgrow(details, Priority.ALWAYS);

        Label titleLabel = new Label("Request #" + request.getRequestId());
        titleLabel.getStyleClass().add("request-title");

        Label wasteLabel = new Label("🗑 " + request.getSummary());
        wasteLabel.getStyleClass().add("request-detail");

        Label residentLabel = new Label("👤 Resident: " + (request.getResidentName() != null ? request.getResidentName() : "Unknown"));
        residentLabel.getStyleClass().add("request-detail");

        Label addressLabel = new Label("📍 " + (request.getAddress() != null ? request.getAddress() : request.getCoordinates()));
        addressLabel.getStyleClass().add("request-detail");

        Label dateLabel = new Label("📅 " + request.getFormattedCreatedAt());
        dateLabel.getStyleClass().add("request-detail");

        details.getChildren().addAll(titleLabel, wasteLabel, residentLabel, addressLabel, dateLabel);

        // Assign button
        Button assignButton = new Button("Assign Collector");
        assignButton.getStyleClass().add("action-button");
        assignButton.setOnAction(e -> showAssignDialog(request));

        VBox buttonBox = new VBox(5);
        buttonBox.setAlignment(Pos.CENTER);
        
        Label statusLabel = new Label(request.getStatus().getDisplayName());
        statusLabel.getStyleClass().add("status-pending");
        
        buttonBox.getChildren().addAll(statusLabel, assignButton);

        card.getChildren().addAll(details, buttonBox);
        return card;
    }

    private void showAssignDialog(PickupRequest request) {
        List<User> collectors = databaseService.getUsersByRole(User.UserRole.COLLECTOR);

        if (collectors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Collectors");
            alert.setHeaderText(null);
            alert.setContentText("No collectors found in the system.");
            alert.showAndWait();
            return;
        }

        ChoiceDialog<User> dialog = new ChoiceDialog<>(collectors.get(0), collectors);
        dialog.setTitle("Assign Collector");
        dialog.setHeaderText("Select a collector to assign");
        dialog.setContentText("Collector:");

        Optional<User> result = dialog.showAndWait();
        result.ifPresent(collector -> {
            databaseService.assignCollector(request.getRequestId(), collector.getId());
            showPendingRequests(); // Refresh the list
            
            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("Success");
            successAlert.setHeaderText(null);
            successAlert.setContentText("Request assigned to " + collector.getUsername());
            successAlert.showAndWait();
        });
    }

    private void loadUsers() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("👥 System Users");
        title.getStyleClass().add("section-title");
        container.getChildren().add(title);

        // Create tabs for different user roles
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab residentsTab = new Tab("Residents");
        residentsTab.setContent(createUserListForRole(User.UserRole.RESIDENT));

        Tab collectorsTab = new Tab("Collectors");
        collectorsTab.setContent(createUserListForRole(User.UserRole.COLLECTOR));

        Tab adminsTab = new Tab("Admins");
        adminsTab.setContent(createUserListForRole(User.UserRole.ADMIN));

        tabPane.getTabs().addAll(residentsTab, collectorsTab, adminsTab);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        container.getChildren().add(tabPane);
        contentArea.getChildren().setAll(container);
    }

    private ScrollPane createUserListForRole(User.UserRole role) {
        VBox userList = new VBox(10);
        userList.setPadding(new Insets(15));

        List<User> users = databaseService.getUsersByRole(role);

        if (users.isEmpty()) {
            Label emptyLabel = new Label("No " + role.name().toLowerCase() + "s found");
            emptyLabel.getStyleClass().add("empty-state-text");
            userList.getChildren().add(emptyLabel);
        } else {
            for (User user : users) {
                userList.getChildren().add(createUserCard(user));
            }
        }

        ScrollPane scrollPane = new ScrollPane(userList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        return scrollPane;
    }

    private HBox createUserCard(User user) {
        HBox card = new HBox(15);
        card.getStyleClass().add("request-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12));

        Label avatar = new Label("👤");
        avatar.setStyle("-fx-font-size: 24px;");

        VBox details = new VBox(3);
        HBox.setHgrow(details, Priority.ALWAYS);

        Label nameLabel = new Label(user.getUsername());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label emailLabel = new Label(user.getEmail());
        emailLabel.getStyleClass().add("request-detail");

        Label locationLabel = new Label("📍 " + user.getLocation());
        locationLabel.getStyleClass().add("request-detail");

        details.getChildren().addAll(nameLabel, emailLabel, locationLabel);

        VBox rightBox = new VBox(5);
        rightBox.setAlignment(Pos.CENTER_RIGHT);

        if (user.getRole() == User.UserRole.RESIDENT) {
            Label pointsLabel = new Label("⭐ " + user.getPoints() + " pts");
            pointsLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e7d32;");
            rightBox.getChildren().add(pointsLabel);
        }

        card.getChildren().addAll(avatar, details, rightBox);
        return card;
    }

    private void loadProfile() {
        User user = sessionService.getCurrentUser();
        if (user == null) return;

        VBox container = new VBox(30);
        container.setAlignment(Pos.CENTER);
        container.getStyleClass().add("profile-container");
        container.setMaxWidth(500);

        Label avatar = new Label("👤");
        avatar.getStyleClass().add("profile-avatar");

        Label nameLabel = new Label(user.getUsername());
        nameLabel.getStyleClass().add("profile-name");

        Label roleLabel = new Label("ADMINISTRATOR");
        roleLabel.setStyle("-fx-background-color: #1565c0; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 15;");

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

    private void setActiveButton(Button activeButton) {
        requestsButton.getStyleClass().remove("sidebar-button-active");
        chatButton.getStyleClass().remove("sidebar-button-active");
        usersButton.getStyleClass().remove("sidebar-button-active");
        profileButton.getStyleClass().remove("sidebar-button-active");
        
        activeButton.getStyleClass().add("sidebar-button-active");
    }
}
