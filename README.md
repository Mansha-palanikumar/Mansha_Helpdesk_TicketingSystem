# Helpdesk Ticketing System

A full-stack Helpdesk Ticketing System built with **Spring Boot** (Backend) and **React** (Frontend).

## Prerequisites
*   Java 17+
*   Maven 3.6+
*   Node.js 16+
*   MySQL Database

## Database Setup
1.  Ensure MySQL is running.
2.  Create a database named `helpdesk_db` (or allow the app to create it).
3.  Update standard credentials in `src/main/resources/application.properties` if needed (Default: `root`/`root`).

## 🚀 Running the Backend (Spring Boot)
1.  Open a terminal in the root directory (`HelpDesk_Ticketing_System`).
2.  Run the application:
    ```bash
    mvn spring-boot:run
    ```
    *Alternatively, run `HelpdeskApplication.java` from your IDE.*

The backend will start on **http://localhost:8080**.

## 💻 Running the Frontend (React)
1.  Open a new terminal.
2.  Navigate to the frontend folder:
    ```bash
    cd helpdesk-frontend
    ```
3.  Install dependencies (if not already done):
    ```bash
    npm install
    ```
4.  Start the development server:
    ```bash
    npm start
    ```

The frontend will start on **http://localhost:3000**.

## ✅ Testing the App
1.  **Register** a new user at `http://localhost:3000/register`.
2.  **Login** with your credentials.
3.  **Create a Ticket** via the dashboard.
4.  **View & Comment** on tickets.

### Default Roles
*   The first user created is `ROLE_USER`.
*   To test Admin/Agent features, you may need to manually update the user role in the database (`users` table) or use the Registration API with role parameters (if enabled).

API Documentation (Swagger) is not yet configured but all endpoints follow standard REST patterns.
