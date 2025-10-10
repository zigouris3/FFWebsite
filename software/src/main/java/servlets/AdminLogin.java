package servlets;

import database.tables.EditUsersTable;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mainClasses.User;

import java.io.IOException;
import java.sql.SQLException;

public class AdminLogin extends HttpServlet {
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admiN12@*";
    EditUsersTable eut = new EditUsersTable();
    User admin;

    {
        try {
            admin = eut.databaseToUsers(ADMIN_USERNAME, ADMIN_PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("adminUsername");
        String password = request.getParameter("adminPassword");

        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            HttpSession session = request.getSession();
            session.setAttribute("isAdmin", true);
            session.setAttribute("loggedIn", username); // Add loggedIn attribute for consistency
            session.setAttribute("phone", admin.getTelephone());

            response.setStatus(200);
        } else {
            response.setStatus(403);
            response.getWriter().write("Invalid credentials.");
        }
    }

}
