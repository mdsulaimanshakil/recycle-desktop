package com.recycle.desktop.service;

import com.recycle.desktop.model.*;
import com.recycle.desktop.model.User.UserRole;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service class for managing SQLite database operations.
 * Implements singleton pattern for shared database access.
 */
public class DatabaseService {
    private static DatabaseService instance;
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:recycle.db";

    private DatabaseService() {
    }

    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    public void initialize() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Users table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id TEXT PRIMARY KEY,
                email TEXT UNIQUE NOT NULL,
                username TEXT UNIQUE NOT NULL,
                password_hash TEXT NOT NULL,
                city TEXT,
                country TEXT,
                role TEXT NOT NULL,
                profile_image_path TEXT,
                points INTEGER DEFAULT 0,
                created_at TEXT
            )
        """);

        // Pickup requests table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS pickup_requests (
                request_id TEXT PRIMARY KEY,
                user_id TEXT NOT NULL,
                waste_types TEXT,
                total_weight REAL,
                status TEXT DEFAULT 'PENDING',
                latitude REAL,
                longitude REAL,
                address TEXT,
                photo_path TEXT,
                assigned_to TEXT,
                points_awarded INTEGER DEFAULT 0,
                created_at TEXT,
                completed_at TEXT,
                FOREIGN KEY (user_id) REFERENCES users(id),
                FOREIGN KEY (assigned_to) REFERENCES users(id)
            )
        """);

        // Chat messages table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS chat_messages (
                message_id TEXT PRIMARY KEY,
                sender_id TEXT NOT NULL,
                receiver_id TEXT NOT NULL,
                message TEXT,
                timestamp TEXT,
                is_read INTEGER DEFAULT 0,
                FOREIGN KEY (sender_id) REFERENCES users(id),
                FOREIGN KEY (receiver_id) REFERENCES users(id)
            )
        """);

        stmt.close();
    }



    // User operations
    
    /**
     * Creates a new user in the database with hashed password.
     * This method generates a unique UUID for the user and securely hashes their password
     * using BCrypt before storing it in the database.
     */
    public User createUser(String email, String username, String password, String city, String country, UserRole role) {
        // Generate a unique identifier for this user
        String id = UUID.randomUUID().toString();
        
        // Hash the password for security - never store plain text passwords!
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        
        String sql = "INSERT INTO users (id, email, username, password_hash, city, country, role, points, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.setString(2, email);
            pstmt.setString(3, username);
            pstmt.setString(4, passwordHash);
            pstmt.setString(5, city);
            pstmt.setString(6, country);
            pstmt.setString(7, role.name());
            pstmt.setString(8, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            
            User user = new User(id, email, username, city, country, role);
            user.setPasswordHash(passwordHash);
            return user;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Authenticates a user by checking their email and password.
     * Uses BCrypt to compare the provided password with the stored hash.
     * Returns the User object if authentication succeeds, null otherwise.
     */
    public User authenticateUser(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Get the stored password hash from database
                String storedHash = rs.getString("password_hash");
                
                // Compare the provided password with the stored hash
                if (BCrypt.checkpw(password, storedHash)) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getUserById(String userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isUsernameTaken(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isEmailTaken(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void updateUser(User user) {
        String sql = "UPDATE users SET city = ?, country = ?, profile_image_path = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getCity());
            pstmt.setString(2, user.getCountry());
            pstmt.setString(3, user.getProfileImagePath());
            pstmt.setString(4, user.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateUserPoints(String userId, long points) {
        String sql = "UPDATE users SET points = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, points);
            pstmt.setString(2, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Adds points to a user's total score.
     * This is typically called when a user completes a recycling request.
     */
    public void addUserPoints(String userId, long pointsToAdd) {
        // Use SQL increment to add points atomically - prevents race conditions
        String sql = "UPDATE users SET points = points + ? WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, pointsToAdd);
            pstmt.setString(2, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<User> getUsersByRole(UserRole role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, role.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Retrieves the top users for the leaderboard.
     * Only includes residents who have earned points, sorted by highest score first.
     */
    public List<LeaderboardEntry> getLeaderboard(int limit) {
        List<LeaderboardEntry> entries = new ArrayList<>();
        
        // Query only residents with points > 0, sorted by highest points first
        String sql = "SELECT id, username, points, profile_image_path FROM users WHERE role = 'RESIDENT' AND points > 0 ORDER BY points DESC LIMIT ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            // Assign ranking starting from 1 for the highest scorer
            int rank = 1;
            while (rs.next()) {
                LeaderboardEntry entry = new LeaderboardEntry();
                entry.setRank(rank++);
                entry.setUserId(rs.getString("id"));
                entry.setUsername(rs.getString("username"));
                entry.setPoints(rs.getLong("points"));
                entry.setProfileImagePath(rs.getString("profile_image_path"));
                entries.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entries;
    }

    // Pickup Request operations
    
    /**
     * Creates a new pickup request for recyclable waste.
     * Generates a short, readable request ID and stores location details.
     */
    public PickupRequest createPickupRequest(String userId, String wasteTypes, double totalWeight, 
                                              double latitude, double longitude, String address) {
        // Generate a short, readable request ID (e.g., "A3B5C7D9") instead of full UUID
        String requestId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        String sql = "INSERT INTO pickup_requests (request_id, user_id, waste_types, total_weight, status, latitude, longitude, address, created_at) VALUES (?, ?, ?, ?, 'PENDING', ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, requestId);
            pstmt.setString(2, userId);
            pstmt.setString(3, wasteTypes);
            pstmt.setDouble(4, totalWeight);
            pstmt.setDouble(5, latitude);
            pstmt.setDouble(6, longitude);
            pstmt.setString(7, address);
            pstmt.setString(8, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            
            PickupRequest request = new PickupRequest(requestId, userId, wasteTypes, totalWeight, latitude, longitude);
            request.setAddress(address);
            return request;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<PickupRequest> getRequestsByUserId(String userId) {
        List<PickupRequest> requests = new ArrayList<>();
        String sql = """
            SELECT pr.*, u.username as resident_name, c.username as collector_name 
            FROM pickup_requests pr 
            LEFT JOIN users u ON pr.user_id = u.id 
            LEFT JOIN users c ON pr.assigned_to = c.id 
            WHERE pr.user_id = ? AND pr.status != 'COMPLETED'
            ORDER BY pr.created_at DESC
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                requests.add(mapResultSetToPickupRequest(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public List<PickupRequest> getPendingRequests() {
        List<PickupRequest> requests = new ArrayList<>();
        String sql = """
            SELECT pr.*, u.username as resident_name, c.username as collector_name 
            FROM pickup_requests pr 
            LEFT JOIN users u ON pr.user_id = u.id 
            LEFT JOIN users c ON pr.assigned_to = c.id 
            WHERE pr.status = 'PENDING'
            ORDER BY pr.created_at DESC
        """;
        
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                requests.add(mapResultSetToPickupRequest(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public List<PickupRequest> getRequestsAssignedTo(String collectorId) {
        List<PickupRequest> requests = new ArrayList<>();
        String sql = """
            SELECT pr.*, u.username as resident_name, c.username as collector_name 
            FROM pickup_requests pr 
            LEFT JOIN users u ON pr.user_id = u.id 
            LEFT JOIN users c ON pr.assigned_to = c.id 
            WHERE pr.assigned_to = ? AND pr.status = 'ASSIGNED'
            ORDER BY pr.created_at DESC
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, collectorId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                requests.add(mapResultSetToPickupRequest(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    /**
     * Assigns a collector to a pending pickup request.
     * Changes the request status from PENDING to ASSIGNED.
     */
    public void assignCollector(String requestId, String collectorId) {
        String sql = "UPDATE pickup_requests SET assigned_to = ?, status = 'ASSIGNED' WHERE request_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, collectorId);
            pstmt.setString(2, requestId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Marks a pickup request as completed and records the points awarded.
     * Sets the completion timestamp to track when the pickup was finished.
     */
    public void completeRequest(String requestId, long pointsAwarded) {
        String sql = "UPDATE pickup_requests SET status = 'COMPLETED', points_awarded = ?, completed_at = ? WHERE request_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setLong(1, pointsAwarded);
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.setString(3, requestId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public PickupRequest getRequestById(String requestId) {
        String sql = """
            SELECT pr.*, u.username as resident_name, c.username as collector_name 
            FROM pickup_requests pr 
            LEFT JOIN users u ON pr.user_id = u.id 
            LEFT JOIN users c ON pr.assigned_to = c.id 
            WHERE pr.request_id = ?
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, requestId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPickupRequest(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Chat operations
    
    /**
     * Saves a new chat message to the database.
     * Messages start as unread (is_read = 0) and will be marked as read when viewed.
     */
    public ChatMessage saveMessage(String senderId, String receiverId, String message) {
        String messageId = UUID.randomUUID().toString();
        String sql = "INSERT INTO chat_messages (message_id, sender_id, receiver_id, message, timestamp, is_read) VALUES (?, ?, ?, ?, ?, 0)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, messageId);
            pstmt.setString(2, senderId);
            pstmt.setString(3, receiverId);
            pstmt.setString(4, message);
            pstmt.setString(5, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            
            return new ChatMessage(messageId, senderId, receiverId, message);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<ChatMessage> getMessagesBetweenUsers(String userId1, String userId2) {
        List<ChatMessage> messages = new ArrayList<>();
        String sql = """
            SELECT cm.*, u.username as sender_name 
            FROM chat_messages cm 
            LEFT JOIN users u ON cm.sender_id = u.id 
            WHERE (cm.sender_id = ? AND cm.receiver_id = ?) OR (cm.sender_id = ? AND cm.receiver_id = ?)
            ORDER BY cm.timestamp ASC
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, userId1);
            pstmt.setString(2, userId2);
            pstmt.setString(3, userId2);
            pstmt.setString(4, userId1);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ChatMessage msg = new ChatMessage();
                msg.setMessageId(rs.getString("message_id"));
                msg.setSenderId(rs.getString("sender_id"));
                msg.setReceiverId(rs.getString("receiver_id"));
                msg.setSenderName(rs.getString("sender_name"));
                msg.setMessage(rs.getString("message"));
                String timestampStr = rs.getString("timestamp");
                if (timestampStr != null) {
                    msg.setTimestamp(LocalDateTime.parse(timestampStr));
                }
                msg.setRead(rs.getInt("is_read") == 1);
                messages.add(msg);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    /**
     * Gets the list of users that the current user can chat with.
     * Access is role-based:
     * - Residents can chat with admins and collectors
     * - Collectors can chat with admins and residents
     * - Admins can chat with everyone
     */
    public List<ChatContact> getChatContacts(String userId, UserRole userRole) {
        List<ChatContact> contacts = new ArrayList<>();
        
        // Determine which users are available to chat based on role
        String sql;
        if (userRole == UserRole.RESIDENT) {
            // Residents can chat with admins and their assigned collectors
            sql = "SELECT DISTINCT id, username, role FROM users WHERE role = 'ADMIN' OR role = 'COLLECTOR'";
        } else if (userRole == UserRole.COLLECTOR) {
            // Collectors can chat with admins and residents they're assigned to
            sql = "SELECT DISTINCT id, username, role FROM users WHERE role = 'ADMIN' OR role = 'RESIDENT'";
        } else {
            // Admins can chat with everyone
            sql = "SELECT id, username, role FROM users WHERE id != ?";
        }
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            if (userRole == UserRole.ADMIN) {
                pstmt.setString(1, userId);
            }
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String contactId = rs.getString("id");
                if (!contactId.equals(userId)) {
                    ChatContact contact = new ChatContact();
                    contact.setUserId(contactId);
                    contact.setUsername(rs.getString("username"));
                    contact.setRole(rs.getString("role"));
                    contacts.add(contact);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return contacts;
    }

    // Helper methods
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getString("id"));
        user.setEmail(rs.getString("email"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setCity(rs.getString("city"));
        user.setCountry(rs.getString("country"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setProfileImagePath(rs.getString("profile_image_path"));
        user.setPoints(rs.getLong("points"));
        return user;
    }

    private PickupRequest mapResultSetToPickupRequest(ResultSet rs) throws SQLException {
        PickupRequest request = new PickupRequest();
        request.setRequestId(rs.getString("request_id"));
        request.setUserId(rs.getString("user_id"));
        request.setResidentName(rs.getString("resident_name"));
        request.setWasteTypes(rs.getString("waste_types"));
        request.setTotalWeight(rs.getDouble("total_weight"));
        request.setStatus(PickupRequest.RequestStatus.valueOf(rs.getString("status")));
        request.setLatitude(rs.getDouble("latitude"));
        request.setLongitude(rs.getDouble("longitude"));
        request.setAddress(rs.getString("address"));
        request.setPhotoPath(rs.getString("photo_path"));
        request.setAssignedTo(rs.getString("assigned_to"));
        request.setCollectorName(rs.getString("collector_name"));
        request.setPointsAwarded(rs.getLong("points_awarded"));
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            request.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        String completedAt = rs.getString("completed_at");
        if (completedAt != null) {
            request.setCompletedAt(LocalDateTime.parse(completedAt));
        }
        return request;
    }

    public void shutdown() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
