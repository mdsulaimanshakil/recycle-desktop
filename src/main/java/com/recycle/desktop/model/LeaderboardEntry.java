package com.recycle.desktop.model;

/**
 * Represents an entry in the leaderboard showing user rankings based on recycling points.
 */
public class LeaderboardEntry {
    private int rank;
    private String oderId;
    private String username;
    private long points;
    private String profileImagePath;

    public LeaderboardEntry() {
    }

    public LeaderboardEntry(String oderId, String username, long points) {
        this.oderId = oderId;
        this.username = username;
        this.points = points;
    }

    // Getters and Setters
    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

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

    public long getPoints() {
        return points;
    }

    public void setPoints(long points) {
        this.points = points;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }

    public void setProfileImagePath(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }

    public String getRankDisplay() {
        switch (rank) {
            case 1: return "🥇";
            case 2: return "🥈";
            case 3: return "🥉";
            default: return "#" + rank;
        }
    }

    @Override
    public String toString() {
        return getRankDisplay() + " " + username + " - " + points + " pts";
    }
}
