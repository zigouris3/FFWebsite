package servlets;

import database.tables.EditIncidentsTable;
import database.tables.EditUsersTable;
import database.tables.EditVolunteersTable;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

public class StatisticsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Create instances of database access classes
            EditIncidentsTable incidentsTable = new EditIncidentsTable();
            EditVolunteersTable volunteersTable = new EditVolunteersTable();
            EditUsersTable usersTable = new EditUsersTable();

            JSONObject stats = new JSONObject();

            // Fetch incidents by type
            JSONArray incidentTypes = incidentsTable.getIncidentStatistics(); // You can implement this in EditIncidentsTable
            stats.put("incidentTypes", incidentTypes);

            // Fetch number of users and volunteers
            JSONArray userStats = new JSONArray();
            JSONObject users = new JSONObject();
            users.put("type", "Users");
            users.put("count", usersTable.getTotalUsers()); // Example method to be implemented
            userStats.put(users);

            JSONObject volunteers = new JSONObject();
            volunteers.put("type", "Volunteers");
            volunteers.put("count", volunteersTable.getTotalVolunteers()); // Example method to be implemented
            userStats.put(volunteers);
            stats.put("userStats", userStats);

            // Fetch number of vehicles and firemen
            JSONObject vehiclesFiremen = new JSONObject();
            vehiclesFiremen.put("totalVehicles", incidentsTable.getTotalVehicles()); // Implement this in EditIncidentsTable
            vehiclesFiremen.put("totalFiremen", incidentsTable.getTotalFiremen()); // Implement this in EditIncidentsTable
            stats.put("vehiclesFiremen", vehiclesFiremen);

            response.getWriter().write(stats.toString());
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500); // Internal Server Error
            response.getWriter().write("{\"error\":\"Failed to fetch statistics.\"}");
        }
    }
}
