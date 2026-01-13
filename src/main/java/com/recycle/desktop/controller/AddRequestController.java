package com.recycle.desktop.controller;

import com.recycle.desktop.model.RecycleItem;
import com.recycle.desktop.service.DatabaseService;
import com.recycle.desktop.service.SessionService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Add Request view.
 * Allows residents to create new pickup requests with recyclable items.
 */
public class AddRequestController implements Initializable {

    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField quantityField;
    @FXML private TextArea descriptionField;
    @FXML private ListView<RecycleItem> itemsListView;
    @FXML private Label totalWeightLabel;
    @FXML private TextField addressField;
    @FXML private TextField latitudeField;
    @FXML private TextField longitudeField;
    @FXML private Label errorLabel;

    private final ObservableList<RecycleItem> items = FXCollections.observableArrayList();
    private final DatabaseService databaseService = DatabaseService.getInstance();
    private final SessionService sessionService = SessionService.getInstance();
    
    private ResidentDashboardController dashboardController;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize category combo box
        categoryComboBox.getItems().addAll(
            "Plastic", "Glass", "Paper", "Metal", "Electronics", "Other"
        );
        categoryComboBox.setValue("Plastic");

        // Initialize list view
        itemsListView.setItems(items);
        itemsListView.setCellFactory(lv -> new ListCell<RecycleItem>() {
            @Override
            protected void updateItem(RecycleItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String text = item.getCategory() + " - " + item.getQuantity() + " kg";
                    if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                        text += " (" + item.getDescription() + ")";
                    }
                    setText(text);
                }
            }
        });

        // Set default location (example coordinates)
        latitudeField.setText("40.7128");
        longitudeField.setText("-74.0060");

        // Clear error on input change
        quantityField.textProperty().addListener((obs, old, newVal) -> clearError());
        addressField.textProperty().addListener((obs, old, newVal) -> clearError());
    }

    public void setDashboardController(ResidentDashboardController controller) {
        this.dashboardController = controller;
    }

    @FXML
    private void handleAddItem() {
        String category = categoryComboBox.getValue();
        String quantityStr = quantityField.getText().trim();
        String description = descriptionField.getText().trim();

        // Validation
        if (quantityStr.isEmpty()) {
            showError("Please enter quantity");
            quantityField.requestFocus();
            return;
        }

        // Parse and validate the quantity
        double quantity;
        try {
            quantity = Double.parseDouble(quantityStr);
            if (quantity <= 0) {
                showError("Quantity must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Invalid quantity. Please enter a number.");
            return;
        }

        // Create a new item and add it to the list
        RecycleItem item = new RecycleItem(category, quantity, description);
        items.add(item);

        // Recalculate and display the total weight
        updateTotalWeight();

        // Clear input fields for next item entry
        quantityField.clear();
        descriptionField.clear();
        categoryComboBox.setValue("Plastic");

        clearError();
    }

    @FXML
    private void handleRemoveItem() {
        RecycleItem selected = itemsListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            items.remove(selected);
            updateTotalWeight();
        } else {
            showError("Please select an item to remove");
        }
    }

    @FXML
    private void handleSubmit() {
        // Make sure user has added at least one recyclable item
        if (items.isEmpty()) {
            showError("Please add at least one item");
            return;
        }

        // Verify that pickup address is provided
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            showError("Please enter pickup address");
            addressField.requestFocus();
            return;
        }

        // Parse and validate GPS coordinates
        double latitude, longitude;
        try {
            latitude = Double.parseDouble(latitudeField.getText().trim());
            longitude = Double.parseDouble(longitudeField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Invalid coordinates");
            return;
        }

        // Consolidate all items into a single request
        // Build comma-separated list of waste types and sum up total weight
        StringBuilder wasteTypes = new StringBuilder();
        double totalWeight = 0;

        for (int i = 0; i < items.size(); i++) {
            RecycleItem item = items.get(i);
            if (i > 0) {
                wasteTypes.append(", ");
            }
            wasteTypes.append(item.getCategory());
            totalWeight += item.getQuantity();
        }

        // Submit the pickup request to the database
        String userId = sessionService.getCurrentUserId();
        var request = databaseService.createPickupRequest(
            userId, wasteTypes.toString(), totalWeight, latitude, longitude, address
        );

        if (request != null) {
            // Show success confirmation with the generated request ID
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Your pickup request has been submitted successfully!\n\nRequest ID: " + request.getRequestId());
            alert.showAndWait();

            // Navigate back to dashboard home view
            if (dashboardController != null) {
                dashboardController.showHome();
            }
        } else {
            showError("Failed to submit request. Please try again.");
        }
    }

    @FXML
    private void handleCancel() {
        if (dashboardController != null) {
            dashboardController.showHome();
        }
    }

    private void updateTotalWeight() {
        double total = items.stream()
            .mapToDouble(RecycleItem::getQuantity)
            .sum();
        totalWeightLabel.setText(String.format("%.2f kg", total));
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }
}
