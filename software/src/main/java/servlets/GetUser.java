package servlets;

import database.tables.EditUsersTable;
import database.tables.EditVolunteersTable;
import mainClasses.User;
import mainClasses.Volunteer;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GetUser extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        // Check session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedIn") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().println("{\"error\": \"User not logged in.\"}");
            return;
        }

        String username = (String) session.getAttribute("loggedIn");

        try (PrintWriter out = response.getWriter()) {
            EditUsersTable eut = new EditUsersTable();
            EditVolunteersTable evt = new EditVolunteersTable();

            // Try the Users table first
            User user = eut.databaseToUsers(username);
            if (user != null) {
                // Found a standard User
                String json = eut.userToJSON(user);
                out.println(json);
                response.setStatus(HttpServletResponse.SC_OK);
                return;
            }

            // Otherwise, try Volunteers
            Volunteer volunteer = evt.databaseToVolunteer(username);
            if (volunteer != null) {
                String json = evt.volunteerToJSON(volunteer);
                out.println(json);
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                // Not found in either table
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println("{\"error\": \"User not found.\"}");
            }

        } catch (SQLException | ClassNotFoundException ex) {
            Logger.getLogger(GetUser.class.getName()).log(Level.SEVERE, null, ex);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("{\"error\": \"An error occurred while processing your request.\"}");
        }
    }

    @Override
    public String getServletInfo() {
        return "Retrieves User or Volunteer details based on session username.";
    }
}
