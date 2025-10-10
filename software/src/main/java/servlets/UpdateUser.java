package servlets;

import database.tables.EditUsersTable;
import database.tables.EditVolunteersTable;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public class UpdateUser extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedIn") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().println("{\"error\": \"User not logged in.\"}");
            return;
        }

        String username = (String) session.getAttribute("loggedIn");
        String key = request.getParameter("key");
        String value = request.getParameter("value");

        // Restrict certain fields from being changed
        List<String> restrictedFields = Arrays.asList("username", "telephone", "afm");
        // Add "volunteer_type" if you DON'T want it changed:
        // restrictedFields = Arrays.asList("username", "telephone", "afm", "volunteer_type");

        if (restrictedFields.contains(key)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().println("{\"error\": \"Field " + key + " cannot be updated.\"}");
            return;
        }

        boolean updated = false;

        try {
            EditUsersTable eut = new EditUsersTable();
            EditVolunteersTable evt = new EditVolunteersTable();

            // Check if user is in the 'users' table
            if (eut.existsByUsername(username)) {
                eut.updateUser(username, key, value);
                updated = true;
            }
            // Otherwise, check the volunteers table
            else if (evt.databaseToVolunteer(username) != null) {
                evt.updateVolunteer(username, key, value);
                updated = true;
            }

            if (updated) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().println("{\"success\": \"Field updated successfully.\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().println("{\"error\": \"User or Volunteer not found.\"}");
            }
        } catch (SQLException | ClassNotFoundException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("{\"error\": \"An error occurred while updating.\"}");
            e.printStackTrace();
        }
    }
}
