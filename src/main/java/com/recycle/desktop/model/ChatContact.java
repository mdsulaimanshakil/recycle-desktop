package com.recycle.desktop.model;

/**
 * Represents a contact for the chat feature.
 */
public class ChatContact {
    private String oderId;
    private String username;
    private String role;
    private String profileImagePath;
    private String lastMessage;
    private int unreadCount;

    public ChatContact() {
    }

    public ChatContact(String oderId, String username, String role) {
        this.oderId = oderId;
        this.username = username;
        this.role = role;
        this.unreadCount = 0;
    }

    // Getters and Setters
    public String getUserId() {
        return oderId;
    }

    public void setUserId(String oderId) {
        this.oderId = oderId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }

    public void setProfileImagePath(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }

    public String getDisplayRole() {
        if (role == null) return "";
        return role.substring(0, 1).toUpperCase() + role.substring(1).toLowerCase();
    }

    @Override
    public String toString() {
        return username + " (" + getDisplayRole() + ")";
    }
}
