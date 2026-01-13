package com.recycle.desktop.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a pickup request submitted by a resident for recyclable waste collection.
 */
public class PickupRequest {
    private String requestId;
    private String userId;
    private String residentName;
    private String wasteTypes;
    private double totalWeight;
    private RequestStatus status;
    private double latitude;
    private double longitude;
    private String address;
    private String photoPath;
    private String assignedTo;
    private String collectorName;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private long pointsAwarded;

    public enum RequestStatus {
        PENDING("Pending"),
        ASSIGNED("Assigned"),
        COMPLETED("Completed"),
        CANCELLED("Cancelled");

        private final String displayName;

        RequestStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static RequestStatus fromString(String text) {
            for (RequestStatus s : RequestStatus.values()) {
                if (s.displayName.equalsIgnoreCase(text) || s.name().equalsIgnoreCase(text)) {
                    return s;
                }
            }
            return PENDING;
        }
    }

    public PickupRequest() {
        this.status = RequestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public PickupRequest(String requestId, String userId, String wasteTypes, double totalWeight,
                         double latitude, double longitude) {
        this.requestId = requestId;
        this.userId = userId;
        this.wasteTypes = wasteTypes;
        this.totalWeight = totalWeight;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = RequestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getResidentName() {
        return residentName;
    }

    public void setResidentName(String residentName) {
        this.residentName = residentName;
    }

    public String getWasteTypes() {
        return wasteTypes;
    }

    public void setWasteTypes(String wasteTypes) {
        this.wasteTypes = wasteTypes;
    }

    public double getTotalWeight() {
        return totalWeight;
    }

    public void setTotalWeight(double totalWeight) {
        this.totalWeight = totalWeight;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getCollectorName() {
        return collectorName;
    }

    public void setCollectorName(String collectorName) {
        this.collectorName = collectorName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public long getPointsAwarded() {
        return pointsAwarded;
    }

    public void setPointsAwarded(long pointsAwarded) {
        this.pointsAwarded = pointsAwarded;
    }

    public String getFormattedCreatedAt() {
        return createdAt != null ? createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "";
    }

    public String getCoordinates() {
        return String.format("%.4f, %.4f", latitude, longitude);
    }

    public String getSummary() {
        return wasteTypes + " (" + totalWeight + "kg)";
    }

    @Override
    public String toString() {
        return "Request #" + requestId + " - " + wasteTypes + " (" + status.getDisplayName() + ")";
    }
}
