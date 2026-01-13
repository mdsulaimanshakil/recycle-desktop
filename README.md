# ReCycle Desktop Application

A JavaFX-based desktop application for managing waste recycling and pickup services. This application connects residents, waste collectors, and administrators in an efficient waste management ecosystem.

---

## 👨‍💻 Developer

<div align="center">

### **Md Sulaiman (Shakil)**

🎓 **Roll:** 2207011  
🏛️ **Department of Computer Science and Engineering**  
🏫 **Khulna University of Engineering & Technology (KUET)**

[![GitHub](https://img.shields.io/badge/GitHub-mdsulaimanshakil-blue?style=flat&logo=github)](https://github.com/mdsulaimanshakil)

</div>

---

## Features

### For Residents
- **Submit Pickup Requests**: Create requests for recyclable waste pickup with location details
- **Track Requests**: Monitor the status of your pickup requests (Pending, Assigned, Completed)
- **Earn Points**: Get rewarded with points for each completed recycling request
- **Leaderboard**: Compete with other residents and see your ranking
- **Chat**: Communicate with collectors and administrators

### For Collectors
- **View Assigned Tasks**: See all pickup requests assigned to you
- **Complete Pickups**: Mark tasks as completed after collecting waste
- **Location Details**: Access GPS coordinates and addresses for each pickup
- **Chat**: Communicate with residents and administrators

### For Administrators
- **Manage Requests**: View all pending pickup requests
- **Assign Collectors**: Assign available collectors to pending requests
- **User Management**: View and manage all system users
- **Chat**: Communicate with all users in the system

## Technology Stack

- **Java**: Core programming language
- **JavaFX**: UI framework for building the desktop interface
- **SQLite**: Lightweight database for data persistence
- **BCrypt**: Secure password hashing
- **Maven**: Build and dependency management

## Project Structure

```
src/main/java/com/recycle/desktop/
├── App.java                      # Main application entry point
├── controller/                   # UI controllers
│   ├── LoginController.java
│   ├── SignUpController.java
│   ├── ResidentDashboardController.java
│   ├── CollectorDashboardController.java
│   ├── AdminDashboardController.java
│   ├── AddRequestController.java
│   └── ChatController.java
├── model/                        # Data models
│   ├── User.java
│   ├── PickupRequest.java
│   ├── RecycleItem.java
│   ├── ChatMessage.java
│   ├── ChatContact.java
│   └── LeaderboardEntry.java
├── service/                      # Business logic
│   ├── DatabaseService.java     # Database operations
│   └── SessionService.java      # User session management
└── util/                         # Utilities
    └── NavigationManager.java   # View navigation handler

src/main/resources/
├── fxml/                         # FXML view definitions
└── css/                          # Stylesheets
```

## Database Schema

### Users Table
Stores user account information with roles (Resident, Collector, Admin)

### Pickup Requests Table
Tracks all waste pickup requests with status, location, and assignment details

### Chat Messages Table
Manages messaging between users

## Getting Started

### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher

### Building the Project
```bash
mvn clean install
```

### Running the Application
```bash
mvn javafx:run
```

## User Roles

1. **Resident**: Can submit pickup requests and earn points
2. **Collector**: Can view and complete assigned pickup tasks
3. **Admin**: Can manage requests, assign collectors, and oversee the system

## Security

- Passwords are securely hashed using BCrypt before storage
- User sessions are managed to prevent unauthorized access
- Role-based access control ensures users only see appropriate features

## Contributing

This is a desktop version of the ReCycle waste management system, designed to complement the mobile and web versions of the platform.

---

## 📧 Contact

For questions or support, please reach out to:
- **Developer:** Md Sulaiman (Shakil)
- **Institution:** KUET, Department of CSE
- **GitHub:** [@mdsulaimanshakil](https://github.com/mdsulaimanshakil)

---


