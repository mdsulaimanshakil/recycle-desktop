package com.recycle.desktop.model;

import java.util.regex.Pattern;

/**
 * Represents a user in the ReCycle system.
 * Users can have roles: RESIDENT, COLLECTOR, or ADMIN.
 */
public class User {
    private String id;
    private String email;
    private String username;
    private String passwordHash;
    private String city;
    private String country;
    private UserRole role;
    private String profileImagePath;
    private long points;

    public enum UserRole {
        RESIDENT, COLLECTOR, ADMIN
    }

    public User() {
        this.points = 0;
    }

    public User(String id, String email, String username, String city, String country, UserRole role) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.city = city;
        this.country = country;
        this.role = role;
        this.points = 0;
    }

    // Validation methods
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        if (username.length() > 17) {
            return false;
        }
        String regex = "^[a-z][a-zA-Z1-9]*$";
        return Pattern.matches(regex, username);
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        String regex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return Pattern.matches(regex, email);
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }

    public void setProfileImagePath(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }

    public long getPoints() {
        return points;
    }

    public void setPoints(long points) {
        this.points = points;
    }

    public void addPoints(long points) {
        this.points += points;
    }

    public String getLocation() {
        String loc = "";
        if (city != null && !city.isEmpty()) {
            loc = city;
        }
        if (country != null && !country.isEmpty()) {
            if (!loc.isEmpty()) {
                loc += ", ";
            }
            loc += country;
        }
        return loc.isEmpty() ? "Not specified" : loc;
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
