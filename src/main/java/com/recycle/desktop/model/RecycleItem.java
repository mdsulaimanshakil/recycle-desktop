package com.recycle.desktop.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a recycling item that can be added to a pickup request.
 */
public class RecycleItem {
    private long id;
    private String category;
    private double quantity;
    private String description;
    private String photoPath;
    private LocalDateTime timestamp;

    public enum Category {
        PLASTIC("Plastic"),
        GLASS("Glass"),
        PAPER("Paper"),
        METAL("Metal"),
        ELECTRONICS("Electronics"),
        OTHER("Other");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static Category fromString(String text) {
            for (Category c : Category.values()) {
                if (c.displayName.equalsIgnoreCase(text)) {
                    return c;
                }
            }
            return OTHER;
        }
    }

    public RecycleItem() {
        this.timestamp = LocalDateTime.now();
    }

    public RecycleItem(String category, double quantity, String description) {
        this.category = category;
        this.quantity = quantity;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        return category + " - " + quantity + "kg";
    }
}
