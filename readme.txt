
PROJECT INFORMATION:
--------------------
Project Name    : Event Management System
Course          : Object-Oriented Programming (OOP) in Java
Academic Year   : 2024-2025
Database        : SQLite (event_management.db)
GUI Framework   : Java Swing/AWT
IDE Used        : IntelliJ IDEA


SYSTEM OVERVIEW:
----------------
A comprehensive event management system that allows administrators to create
and manage events, venues, and track participant registrations. Users can
browse available events, register for events, and submit complaints when
events are fully booked.


KEY FEATURES:
-------------
✓ User Authentication (Admin & User roles)
✓ User Registration System
✓ Event Management (Create, View, Track)
✓ Venue Management with Availability Checking
✓ Participant Registration with Capacity Limits
✓ Attendance Tracking System
✓ Complaint Management System
✓ Date/Time Conflict Detection for Venues
✓ Professional GUI Design with Modern Interface


================================================================================
                        INSTALLATION INSTRUCTIONS
================================================================================

PREREQUISITES:
--------------
1. Java Development Kit (JDK) 8 or higher
2. IntelliJ IDEA (Community or Ultimate Edition)
3. SQLite JDBC Driver (sqlite-jdbc-3.44.1.0.jar)


STEP-BY-STEP SETUP:
-------------------

Step 1: Extract Project Files
------------------------------
- Extract the entire project folder to your desired location
- Ensure all files are preserved in their original structure


Step 2: Download SQLite JDBC Driver
------------------------------------
Download from: https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/
File: sqlite-jdbc-3.44.1.0.jar

OR use the provided JAR file in the "lib" folder (if included)


Step 3: Open Project in IntelliJ IDEA
--------------------------------------
1. Launch IntelliJ IDEA
2. Click "Open" or "File" → "Open"
3. Navigate to and select the project folder
4. Click "OK"


Step 4: Add SQLite Library to Project
--------------------------------------
Method 1 (Recommended):
1. Press: Ctrl + Alt + Shift + S (Windows/Linux) or Cmd + ; (Mac)
2. Click "Libraries" on the left panel
3. Click the "+" button → Select "Java"
4. Navigate to and select "sqlite-jdbc-3.44.1.0.jar"
5. Click "OK" → "Apply" → "OK"

Method 2 (Alternative):
1. Right-click on the JAR file in the project
2. Select "Add as Library..."
3. Click "OK"


Step 5: Run the Application
----------------------------
1. Locate "EventManagementSystem.java" in the src folder
2. Right-click on the file
3. Select "Run 'EventManagementSystem.main()'"
4. The login window will appear


================================================================================
                           LOGIN CREDENTIALS
================================================================================

DEFAULT ACCOUNTS:
-----------------

ADMIN ACCOUNT:
  Username: admin
  Password: admin123
  
USER ACCOUNT:
  Username: user
  Password: user123

NOTE: You can also create new accounts using the "Register here" link on the
      login page. Choose "Admin" or "User" role during registration.


================================================================================
                              HOW TO USE
================================================================================

FOR ADMINISTRATORS:
-------------------
1. Login using admin credentials
2. Navigate through tabs:
   - Events Tab: Create new events, view registrations, track attendance
   - Venues Tab: Add and manage venue locations
   - Participants Tab: View all registered participants
   - Complaints Tab: Review and manage user complaints

3. Creating an Event:
   - Click "Add Event" button
   - Fill in event details (name, description, venue, date, time, capacity)
   - System automatically checks venue availability
   - Click "Save Event"

4. Managing Registrations:
   - Select an event from the table
   - Click "View Registrations"
   - Mark attendance for participants

5. Handling Complaints:
   - View all submitted complaints
   - Mark as "Resolved" or "Pending"


FOR USERS:
----------
1. Login using user credentials (or register a new account)
2. Navigate through tabs:
   - Browse Events: View all available events
   - My Registrations: View your registered events (demo version)
   - Submit Complaint: File complaints for any event

3. Registering for Events:
   - Select an event from the list
   - Click "Register for Event"
   - Fill in your details (name, email, phone)
   - Click "Register"
   
4. When Event is Full:
   - System will notify you that the event is fully booked
   - Option to submit a complaint to admin


================================================================================
                            DATABASE INFORMATION
================================================================================

DATABASE TYPE: SQLite (Embedded Database)
DATABASE FILE: event_management.db

LOCATION:
---------
The database file is automatically created in the project root directory when
you first run the application.

Path: [ProjectFolder]/event_management.db


DATABASE TABLES:
----------------
1. users          - User authentication and roles
2. venues         - Venue information
3. events         - Event details
4. participants   - Participant information
5. registrations  - Event registrations and attendance
6. complaints     - User complaints


SAMPLE DATA:
------------
The database is automatically populated with:
- 2 default users (admin and user)
- 3 sample venues (Main Auditorium, Conference Room 1, Outdoor Arena)


DATABASE BACKUP:
----------------
To backup your database, simply copy the "event_management.db" file to a
safe location. To restore, replace the file with your backup.


================================================================================
                            PROJECT STRUCTURE
================================================================================

EventManagementSystem/
│
├── src/
│   └── EventManagementSystem.java    (Main application file - 2000+ lines)
│
├── lib/
│   └── sqlite-jdbc-3.44.1.0.jar      (SQLite JDBC Driver)
│
├── event_management.db                (SQLite Database - Auto-created)
│
├── README.txt                         (This file)
│
└── [Other IntelliJ project files]


================================================================================
                         TECHNICAL SPECIFICATIONS
================================================================================

PROGRAMMING LANGUAGE: Java
Java Version: JDK 8 or higher
GUI Framework: Java Swing/AWT
Database: SQLite 3.44.1
Database Driver: JDBC (Java Database Connectivity)
Design Pattern: MVC (Model-View-Controller) inspired architecture
IDE: IntelliJ IDEA


OOP CONCEPTS DEMONSTRATED:
--------------------------
✓ Encapsulation (Private fields, Public getters/setters)
✓ Abstraction (DatabaseManager class, Model classes)
✓ Inheritance (GUI components extending Swing classes)
✓ Polymorphism (Method overriding, Interface implementation)
✓ Exception Handling (try-catch blocks, SQLException handling)
✓ Data Validation (Input validation, constraint checking)


CLASSES INCLUDED:
-----------------
1. EventManagementSystem    - Main application class
2. DatabaseManager          - Database operations handler
3. User                     - User model
4. Event                    - Event model
5. Venue                    - Venue model
6. Participant              - Participant model
7. Registration             - Registration model
8. Complaint                - Complaint model
9. LoginFrame               - Login and registration GUI
10. AdminDashboard          - Admin main interface
11. UserDashboard           - User main interface
12. EventManagementPanel    - Event management interface
13. VenueManagementPanel    - Venue management interface
14. ParticipantManagementPanel - Participant viewing interface
15. EventBrowsePanel        - User event browsing interface
16. MyRegistrationsPanel    - User registrations interface
17. ComplaintPanel          - Complaint management interface
18. RegistrationViewDialog  - View event registrations dialog


================================================================================
                            KEY FUNCTIONALITIES
================================================================================

1. USER MANAGEMENT:
   - User registration with role selection
   - Secure login authentication
   - Role-based access control (Admin/User)

2. EVENT MANAGEMENT:
   - Create events with date, time, and venue
   - Set capacity limits
   - View real-time registration count
   - Track available slots

3. VENUE MANAGEMENT:
   - Add venues with capacity
   - Check venue availability
   - Prevent double-booking conflicts

4. REGISTRATION SYSTEM:
   - Participant registration with validation
   - Duplicate registration prevention
   - Capacity enforcement
   - Registration tracking

5. ATTENDANCE TRACKING:
   - Mark participant attendance
   - View attendance reports
   - Historical tracking

6. COMPLAINT SYSTEM:
   - Auto-prompt when event is full
   - Submit detailed complaints
   - Admin review and status management
   - Track complaint resolution


================================================================================
                            TROUBLESHOOTING
================================================================================

PROBLEM: "Invalid credentials" error when logging in
SOLUTION: Ensure you're typing the correct credentials:
          Admin: admin/admin123
          User: user/user123
          (all lowercase, no spaces)

PROBLEM: Red underlines on "import java.sql.*"
SOLUTION: SQLite JDBC driver not added. Follow Step 4 in Installation.

PROBLEM: "No suitable driver found" error
SOLUTION: Add sqlite-jdbc JAR file to project libraries.

PROBLEM: Database file not found
SOLUTION: Run the application once. Database is auto-created on first run.

PROBLEM: Can't add event - "Venue unavailable"
SOLUTION: Choose a different date/time or different venue.

PROBLEM: GUI not displaying correctly
SOLUTION: Ensure you're using JDK 8 or higher.


================================================================================
                            CONTACT INFORMATION
================================================================================

For questions or support regarding this project, please contact:

Student Name: [Your Name]
Course: Object-Oriented Programming (OOP) in Java
Institution: [Your University/College Name]
Academic Year: 2024-2025
Email: [Your Email]


================================================================================
                              PROJECT NOTES
================================================================================

ACADEMIC INTEGRITY:
-------------------
This project was developed as part of the OOP course requirements.
All code is original and developed specifically for this assignment.

FUTURE ENHANCEMENTS:
--------------------
Potential improvements for future versions:
- Email notification system
- PDF report generation
- Advanced search and filtering
- Multi-language support
- Payment integration
- Calendar view for events
- Real-time notifications


ACKNOWLEDGMENTS:
----------------
- Anthropic Claude AI for development assistance
- IntelliJ IDEA for the development environment
- SQLite for the database engine
- Java Swing for GUI framework


================================================================================
                            VERSION HISTORY
================================================================================

Version 1.0 (December 2024)
- Initial release
- Core functionality implemented
- All required features working
- Professional GUI design
- Complete database integration


================================================================================
                         SUBMISSION CHECKLIST
================================================================================

Before submitting, ensure you have:
☑ Complete source code (EventManagementSystem.java)
☑ SQLite JDBC driver (sqlite-jdbc-3.44.1.0.jar)
☑ This README.txt file
☑ Database file (event_management.db) - if applicable
☑ All project files in proper structure
☑ Tested the application thoroughly
☑ Verified all features work correctly



Thank you for reviewing this Event Management System project!

For any issues or questions, please refer to the Troubleshooting section
or contact the developer using the information provided above.
