Revive Pro | Full-Stack Hospital Locator & Admin Portal

Revive Pro is a secure, decoupled full-stack web application designed to solve a critical problem: connecting users to the nearest available hospital in real-time. It provides a public-facing map for users to find help and a secure admin portal for hospitals to manage their real-time ambulance availability.

This project was built from scratch, demonstrating a complete understanding of both backend and frontend development, REST API design, and third-party API integration.

(Optional: Add a screenshot of your project here!)

🚀 Key Features

👤 Public User (Client-Facing)

Find Nearest Hospitals: Automatically detects the user's location and fetches a list of nearby hospitals from the database.

Real-Time Sorting: Uses the Google Maps Distance Matrix API to sort the hospital list by the shortest real-time driving duration, not just physical distance.

Interactive Map: Displays all hospitals on a Google Map, with custom markers for the user (green circle) and hospitals (red pins).

Route Plotting: Clicking a hospital (in the list or on the map) uses the Google Maps Directions API to draw the optimal driving route on the map.

Detailed Info Box: A popup modal shows the selected hospital's address, phone number, available ambulance count, and estimated distance/travel time.

🏥 Hospital Admin (Admin Portal)

Secure Authentication: Admins have a separate ROLE_HOSPITAL_ADMIN role, protected by Spring Security.

Hospital List Management: The admin dashboard displays a list of all hospitals currently in the system.

Add New Hospitals: A user-friendly "Add Hospital" workflow.

Google Places Search: The admin can search for a real-world hospital using the Google Maps Places Autocomplete API.

1-Click Data Entry: Selecting a hospital from the search results auto-fills the name, address, latitude, and longitude, minimizing manual data entry.

🛠️ Tech Stack

Category

Technology

Backend

Java, Spring Boot, Spring Security (RBAC), Spring Data JPA

Frontend

HTML5, Tailwind CSS, Vanilla JavaScript (ES6+), Fetch API

Database

PostgreSQL

APIs & Tools

Google Maps Platform (Directions, Distance Matrix, Places), Git

⚡ How to Run

Clone the repository:

git clone [https://github.com/Tanishk16/Revive-Pro.git](https://github.com/Tanishk16/Revive-Pro.git)
cd Revive-Pro


Database Setup:

Ensure you have PostgreSQL running.

Create a new database named revivepro.

Configuration:

In src/main/resources, rename application.properties.example to application.properties.

Open this new file and fill in your local PostgreSQL username, password, and your personal Google Maps API Key.

Run the Backend:

Open the project in your IDE (like IntelliJ) and run the ReviveProApplication.java class.

The server will start on http://localhost:8080.

Run the Frontend:

Navigate to the src/main/resources/static folder.

Open the index.html file (your login page) in any web browser.