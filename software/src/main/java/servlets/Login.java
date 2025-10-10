package servlets;

import database.tables.EditUsersTable;
import database.tables.EditVolunteersTable;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mainClasses.User;
import mainClasses.Volunteer;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Login extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        HttpSession session = request.getSession(true);

        try (PrintWriter out = response.getWriter()) {
            EditUsersTable eut = new EditUsersTable();
            EditVolunteersTable evt = new EditVolunteersTable();

            // First, check if the user is in the Users table
            User user = eut.databaseToUsers(username, password);

            if (user != null) {
                // Standard user login
                session.setAttribute("loggedIn", username);
                session.setAttribute("phone", user.getTelephone());
                session.setAttribute("isAdmin", false);
                session.setAttribute("isVolunteer", false);
                String json = "{\"userType\": \"standard\", \"data\": " + eut.userToJSON(user) + "}";
                out.println(json);
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                // If not found in Users, check in Volunteers table
                Volunteer volunteer = evt.databaseToVolunteer(username, password);

                if (volunteer != null) {
                    // Volunteer login
                    session.setAttribute("loggedIn", username);
                    session.setAttribute("phone", volunteer.getTelephone());
                    session.setAttribute("isAdmin", false);
                    session.setAttribute("isVolunteer", true);
                    String json = "{\"userType\": \"volunteer\", \"data\": " + evt.volunteerToJSON(volunteer) + "}";
                    out.println(json);
                    response.setStatus(HttpServletResponse.SC_OK);
                } else {
                    // If not found in either table, return 403
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    out.println("{\"error\": \"Invalid username or password.\"}");
                }
            }
        } catch (SQLException | ClassNotFoundException ex) {
            Logger.getLogger(Login.class.getName()).log(Level.SEVERE, null, ex);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("{\"error\": \"Internal server error.\"}");
        }
    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("loggedIn") != null) {
            response.setStatus(HttpServletResponse.SC_OK);
            try (PrintWriter out = response.getWriter()) {
                out.println(session.getAttribute("loggedIn"));
            }
        } else {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
