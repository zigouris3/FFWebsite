package servlets;

import database.tables.EditIncidentsTable;
import database.tables.EditMessagesTable;
import database.tables.EditParticipantsTable;
import jakarta.servlet.http.HttpSession;
import mainClasses.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import com.google.gson.Gson;

public class MessageServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            HttpSession session = request.getSession(false);
            String sender = (String) session.getAttribute("loggedIn");
            if (sender == null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"success\": false, \"error\": \"User not logged in.\"}");
                return;
            }

            // Retrieve user roles from session
            Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
            Boolean isVolunteer = (Boolean) session.getAttribute("isVolunteer");

            String recipient = request.getParameter("recipient");   // e.g. "admin" / "public" / "volunteers"
            String content = request.getParameter("content");
            int incidentId = Integer.parseInt(request.getParameter("incidentId"));

            // Enforce recipient restrictions:
            //  1) Admin => no restriction
            //  2) Volunteer => can only send to "admin", "public", or "volunteers"
            //  3) Normal User => only "admin", "public"
            boolean allowed;
            if (Boolean.TRUE.equals(isAdmin)) {
                allowed = true;  // Admins can send to anyone
            } else if (Boolean.TRUE.equals(isVolunteer)) {
                allowed = recipient.equalsIgnoreCase("admin")
                        || recipient.equalsIgnoreCase("public")
                        || recipient.equalsIgnoreCase("volunteers");
            } else {
                // Normal user
                allowed = recipient.equalsIgnoreCase("admin")
                        || recipient.equalsIgnoreCase("public");
            }

            if (!allowed) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"success\": false, \"error\": \"You are not allowed to send messages to this recipient.\"}");
                return;
            }

            // If we got here, the recipient is valid. Create and save the message
            Message message = new Message();
            message.setSender(sender);
            message.setRecipient(recipient);
            message.setMessage(content);
            message.setIncident_id(incidentId);
            message.setDate_time();

            // Save message in DB
            EditMessagesTable messagesTable = new EditMessagesTable();
            messagesTable.createNewMessage(message);

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"success\": true, \"message\": \"Message sent successfully\"}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"error\": \"An error occurred while sending the message.\"}");
        }
    }



    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        String loggedInUser = (String) session.getAttribute("loggedIn");
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        Boolean isVolunteer = (Boolean) session.getAttribute("isVolunteer");
        // ^ You’d set this attribute at login if the user is a volunteer

        if (loggedInUser == null) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"success\": false, \"error\": \"User not logged in.\"}");
            return;
        }

        try {
            String incidentIdParam = request.getParameter("incidentId");
            Integer incidentId = (incidentIdParam != null) ? Integer.parseInt(incidentIdParam) : null;

            EditMessagesTable messagesTable = new EditMessagesTable();
            List<Message> messages;

            if (Boolean.TRUE.equals(isAdmin)) {
                // Admin: see all messages
                messages = messagesTable.databaseToMessage(incidentId);
            }
            else if (Boolean.TRUE.equals(isVolunteer)) {
                // If they're a volunteer, check if they're actually a participant in this incident
                EditParticipantsTable participantsTable = new EditParticipantsTable();
                boolean participant = participantsTable.isVolunteerInIncident(loggedInUser, incidentId);

                if (participant) {
                    // If the volunteer is a participant, let them see messages addressed to
                    // volunteers, themselves, or public (depending on your design)
                    messages = messagesTable.databaseToMessageForVolunteer(loggedInUser, incidentId);
                } else {
                    // If they are *not* a participant, just show them user‐level messages
                    messages = messagesTable.databaseToMessageForUser(loggedInUser, incidentId);
                }
            }
            else {
                // Normal user
                messages = messagesTable.databaseToMessageForUser(loggedInUser, incidentId);
            }

            String json = new Gson().toJson(messages);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(json);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"error\": \"An error occurred.\"}");
        }
    }






}
