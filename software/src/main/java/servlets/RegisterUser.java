package servlets;

import database.tables.EditUsersTable;
import database.tables.EditVolunteersTable;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.logging.Logger;

public class RegisterUser extends HttpServlet {

    private static final Logger logger = Logger.getLogger(RegisterUser.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Step 1: Read the raw JSON string from the request body
            StringBuilder jsonBuffer = new StringBuilder();
            String line;
            try (BufferedReader reader = request.getReader()) {
                while ((line = reader.readLine()) != null) {
                    jsonBuffer.append(line);
                }
            }
            String jsonString = jsonBuffer.toString();

            // Log the received JSON
            logger.info("Received JSON: " + jsonString);

            // Step 2: Extract userType from the JSON string
            com.google.gson.JsonObject jsonObject = new com.google.gson.JsonParser().parse(jsonString).getAsJsonObject();
            String userType = jsonObject.get("userType").getAsString();
            //check if username or phone or email exists either in the volunteers or users table
            EditVolunteersTable evt = new EditVolunteersTable();
            EditUsersTable eut = new EditUsersTable();
            String username = jsonObject.get("username").getAsString();
            String email = jsonObject.get("email").getAsString();
            String phone = jsonObject.get("telephone").getAsString();
            boolean existsInUsers = eut.existsByUsernameEmailOrPhone(username, email, phone);
            boolean existsInVolunteers = evt.existsByUsernameEmailOrPhone(username, email, phone);

            if (existsInUsers || existsInVolunteers) {
                // Duplicate found, return an error response
                logger.warning("Duplicate entry detected for username, email, or phone.");
                response.setStatus(HttpServletResponse.SC_CONFLICT); // 409 Conflict
                response.getWriter().write("{\"success\": false, \"error\": \"Username, email, or phone already exists.\"}");
                return;
            }


            // Step 3: Insert data into the appropriate table
            if ("volunteer_firefighter".equals(userType)) {
                // If userType is volunteer_firefighter, add to Volunteers table
                evt.addVolunteerFromJSON(jsonString);
                logger.info("Volunteer successfully added to the database.");
            } else if ("standard".equals(userType)) {
                // If userType is standard, add to Users table
                eut.addUserFromJSON(jsonString);
                logger.info("Standard user successfully added to the database.");
            } else {
                // Invalid userType
                throw new IllegalArgumentException("Invalid userType: " + userType);
            }

            // Step 4: Respond with success
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"success\": true}");
        } catch (Exception e) {
            // Handle any exceptions and log the error
            logger.severe("Error processing user registration: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"error\": \"An error occurred while processing the request.\"}");
        }
    }
}
