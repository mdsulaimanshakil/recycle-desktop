package com.recycle.desktop.service;

import com.recycle.desktop.model.User;

/**
 * Service for managing user session state.
 * Implements singleton pattern to maintain global session.
 */
public class SessionService {
    private static SessionService instance;
    private User currentUser;

    private SessionService() {
    }

    public static synchronized SessionService getInstance() {
        if (instance == null) {
            instance = new SessionService();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
    }

    public String getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : null;
    }

    public User.UserRole getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    /**
     * Refreshes the current user data from database.
     */
    public void refreshCurrentUser() {
        if (currentUser != null) {
            User refreshed = DatabaseService.getInstance().getUserById(currentUser.getId());
            if (refreshed != null) {
                this.currentUser = refreshed;
            }
        }
    }
}
