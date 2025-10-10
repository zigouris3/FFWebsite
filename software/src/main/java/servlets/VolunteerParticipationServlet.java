package servlets;

import com.google.gson.Gson;
import database.tables.EditParticipantsTable;
import database.tables.EditVolunteersTable;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mainClasses.Participant;
import mainClasses.Volunteer;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class VolunteerParticipationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        String loggedInUser = (session != null) ? (String) session.getAttribute("loggedIn") : null;

        if (loggedInUser == null) {
            response.setStatus(401); // Unauthorized
            response.getWriter().write("{\"error\": \"User is not logged in.\"}");
            return;
        }

        try {
            EditVolunteersTable volunteersTable = new EditVolunteersTable();
            Volunteer volunteer = volunteersTable.databaseToVolunteer(loggedInUser);

            EditParticipantsTable participantsTable = new EditParticipantsTable();
            List<Participant> slots = participantsTable.getOpenSlots(volunteer.getVolunteer_type());

            Gson gson = new Gson();
            response.getWriter().write(gson.toJson(slots));
        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"Failed to fetch open slots.\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        String loggedInUser = (session != null) ? (String) session.getAttribute("loggedIn") : null;

        if (loggedInUser == null) {
            response.setStatus(401);
            response.getWriter().write("{\"error\": \"User is not logged in.\"}");
            return;
        }

        try {
            int participantId = Integer.parseInt(request.getParameter("participantId"));

            EditParticipantsTable participantsTable = new EditParticipantsTable();
            participantsTable.acceptSlot(participantId, loggedInUser);

            response.getWriter().write("{\"success\": true, \"message\": \"Slot accepted successfully.\"}");
        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"Failed to accept slot.\"}");
        }
    }
}
