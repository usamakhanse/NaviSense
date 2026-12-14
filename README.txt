NAVISENSE - ANDROID + MYSQL BACKEND
===================================

This project is based on the uploaded NaviSense Android Studio source. The existing XML screen layouts and visual resources have been kept; login is connected to the included Node.js REST API and MySQL database.

PROJECT CONTENTS
- app/: Android Java source and original XML UI screens.
- backend/: Node.js + Express API, JWT authentication, MySQL connection.
- database/navisense.sql: complete schema and starter data for MySQL Workbench.

REQUIREMENTS
- Android Studio with Android SDK Platform 35 and JDK 17.
- Node.js 18 or newer.
- MySQL Server 8.0 or newer (MySQL Workbench is the database client).

1) DATABASE SETUP
- Start your local MySQL Server.
- Open MySQL Workbench and connect to your local server.
- Open database/navisense.sql and execute the full script.
- It creates navisense_db, users, floors, destinations, recent_routes, search_history and help_contacts tables, with starter records.

2) BACKEND SETUP
- Open a terminal in the backend folder.
- Run: npm install
- Copy .env.example to .env.
- Edit .env and set DB_PASSWORD to your own MySQL root/user password (do not share the .env file).
- Set JWT_SECRET to a long random private value.
- Run: npm start
- Check http://localhost:3000/api/health in your PC browser. It should return success true.

3) ANDROID STUDIO
- Open the NaviSense folder (the folder containing settings.gradle) in Android Studio.
- Allow Gradle Sync to complete; the wrapper uses Gradle 8.7 and Android Gradle Plugin 8.6.1.
- Run the app on an Android emulator.
- The emulator API address is configured as http://10.0.2.2:3000/api in ApiClient.java.
- For a physical Android phone, change 10.0.2.2 to your PC's LAN IPv4 address and ensure both devices are on the same network and Windows Firewall allows port 3000.

LOGIN BEHAVIOR
- On first valid email/password (minimum 6 characters), the API creates the account in MySQL.
- Later, the same email/password logs in. An incorrect password for an existing email is rejected.
- The app stores the returned session token locally. Logout clears it.
- Choosing a floor/destination saves a recent route and search history record in MySQL.

IMPORTANT LIMITATIONS
- The supplied project describes indoor map and route guidance as a visual demonstration. It does not contain real building floor-plan coordinates, indoor positioning hardware integration, QR scanning, or production turn-by-turn navigation. Those cannot be made real without the actual venue map/location data and devices.
- This is a local development configuration using HTTP. Do not expose it publicly as-is. Use HTTPS, secure secrets, proper production deployment and account recovery before release.
- MySQL Workbench is a client; the MySQL Server service must also be installed and running.
