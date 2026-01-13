package com.recycle.desktop.controller;

import com.recycle.desktop.model.ChatContact;
import com.recycle.desktop.model.ChatMessage;
import com.recycle.desktop.model.User;
import com.recycle.desktop.service.DatabaseService;
import com.recycle.desktop.service.SessionService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Controller for the Chat view.
 * Handles messaging between users.
 */
public class ChatController implements Initializable {

    @FXML private TextField searchField;
    @FXML private ListView<ChatContact> contactsListView;
    @FXML private Label contactNameLabel;
    @FXML private Label contactRoleLabel;
    @FXML private VBox messagesContainer;
    @FXML private ScrollPane messagesScrollPane;
    @FXML private TextField messageField;
    @FXML private Button sendButton;

    private final ObservableList<ChatContact> contacts = FXCollections.observableArrayList();
    private final DatabaseService databaseService = DatabaseService.getInstance();
    private final SessionService sessionService = SessionService.getInstance();
    
    private ChatContact selectedContact;
    private Timer refreshTimer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize contacts list
        contactsListView.setItems(contacts);
        contactsListView.setCellFactory(lv -> new ListCell<ChatContact>() {
            @Override
            protected void updateItem(ChatContact contact, boolean empty) {
                super.updateItem(contact, empty);
                if (empty || contact == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox container = new HBox(10);
                    container.setAlignment(Pos.CENTER_LEFT);
                    container.setPadding(new Insets(8));
                    
                    Label avatar = new Label("👤");
                    avatar.setStyle("-fx-font-size: 18px;");
                    
                    VBox info = new VBox(2);
                    Label nameLabel = new Label(contact.getUsername());
                    nameLabel.setStyle("-fx-font-weight: bold;");
                    Label roleLabel = new Label(contact.getDisplayRole());
                    roleLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #757575;");
                    info.getChildren().addAll(nameLabel, roleLabel);
                    
                    container.getChildren().addAll(avatar, info);
                    setGraphic(container);
                }
            }
        });

        // Handle contact selection
        contactsListView.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    selectContact(newSelection);
                }
            }
        );

        // Search functionality
        searchField.textProperty().addListener((obs, old, newValue) -> filterContacts(newValue));

        // Load contacts
        loadContacts();

        // Disable input until contact is selected
        messageField.setDisable(true);
        sendButton.setDisable(true);

        // Start refresh timer for messages
        startMessageRefresh();
    }

    private void loadContacts() {
        User currentUser = sessionService.getCurrentUser();
        if (currentUser == null) return;

        List<ChatContact> contactList = databaseService.getChatContacts(
            currentUser.getId(), currentUser.getRole()
        );
        contacts.setAll(contactList);
    }

    private void filterContacts(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            loadContacts();
            return;
        }

        String lowerSearch = searchText.toLowerCase();
        User currentUser = sessionService.getCurrentUser();
        List<ChatContact> allContacts = databaseService.getChatContacts(
            currentUser.getId(), currentUser.getRole()
        );
        
        contacts.setAll(allContacts.stream()
            .filter(c -> c.getUsername().toLowerCase().contains(lowerSearch) ||
                        c.getRole().toLowerCase().contains(lowerSearch))
            .toList());
    }

    private void selectContact(ChatContact contact) {
        selectedContact = contact;
        contactNameLabel.setText(contact.getUsername());
        contactRoleLabel.setText(contact.getDisplayRole());
        
        messageField.setDisable(false);
        sendButton.setDisable(false);
        
        loadMessages();
    }

    private void loadMessages() {
        if (selectedContact == null) return;

        String currentUserId = sessionService.getCurrentUserId();
        List<ChatMessage> messages = databaseService.getMessagesBetweenUsers(
            currentUserId, selectedContact.getUserId()
        );

        messagesContainer.getChildren().clear();

        if (messages.isEmpty()) {
            Label emptyLabel = new Label("No messages yet. Start the conversation!");
            emptyLabel.setStyle("-fx-text-fill: #757575;");
            messagesContainer.getChildren().add(emptyLabel);
        } else {
            for (ChatMessage message : messages) {
                messagesContainer.getChildren().add(createMessageBubble(message, currentUserId));
            }
        }

        // Scroll to bottom
        Platform.runLater(() -> messagesScrollPane.setVvalue(1.0));
    }

    private HBox createMessageBubble(ChatMessage message, String currentUserId) {
        HBox container = new HBox();
        container.setPadding(new Insets(5, 0, 5, 0));

        VBox bubble = new VBox(3);
        bubble.setPadding(new Insets(10, 15, 10, 15));
        bubble.setMaxWidth(350);

        Label messageLabel = new Label(message.getMessage());
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("message-text");

        Label timeLabel = new Label(message.getFormattedTime());
        timeLabel.getStyleClass().add("message-time");

        bubble.getChildren().addAll(messageLabel, timeLabel);

        boolean isSent = message.getSenderId().equals(currentUserId);
        
        if (isSent) {
            container.setAlignment(Pos.CENTER_RIGHT);
            bubble.setAlignment(Pos.CENTER_RIGHT);
            bubble.setStyle("-fx-background-color: #2e7d32; -fx-background-radius: 15 15 0 15;");
            messageLabel.setStyle("-fx-text-fill: white;");
            timeLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 10px;");
        } else {
            container.setAlignment(Pos.CENTER_LEFT);
            bubble.setAlignment(Pos.CENTER_LEFT);
            bubble.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 15 15 15 0;");
            messageLabel.setStyle("-fx-text-fill: #212121;");
            timeLabel.setStyle("-fx-text-fill: #757575; -fx-font-size: 10px;");
        }

        container.getChildren().add(bubble);
        return container;
    }

    @FXML
    private void handleSendMessage() {
        if (selectedContact == null) return;

        String messageText = messageField.getText().trim();
        if (messageText.isEmpty()) return;

        String currentUserId = sessionService.getCurrentUserId();
        ChatMessage message = databaseService.saveMessage(
            currentUserId, selectedContact.getUserId(), messageText
        );

        if (message != null) {
            messageField.clear();
            loadMessages();
        }
    }

    private void startMessageRefresh() {
        refreshTimer = new Timer(true);
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (selectedContact != null) {
                    Platform.runLater(() -> loadMessages());
                }
            }
        }, 5000, 5000); // Refresh every 5 seconds
    }

    public void cleanup() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
        }
    }
}
