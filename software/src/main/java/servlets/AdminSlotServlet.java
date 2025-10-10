package servlets;

import database.tables.EditParticipantsTable;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

public class AdminSlotServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Retrieve parameters from the admin's request
            int incidentId = Integer.parseInt(request.getParameter("incidentId"));
            String volunteerType = request.getParameter("volunteerType");
            int slotCount = Integer.parseInt(request.getParameter("slotCount"));

            if (slotCount <= 0) {
                response.setStatus(400); // Bad Request
                response.getWriter().write("{\"error\": \"Slot count must be greater than 0.\"}");
                return;
            }

            // Add slots to the participants table
            EditParticipantsTable participantsTable = new EditParticipantsTable();
            participantsTable.createSlots(incidentId, volunteerType, slotCount);

            response.setStatus(200);
            response.getWriter().write("{\"success\": true, \"message\": \"Slots created successfully.\"}");
        } catch (NumberFormatException e) {
            response.setStatus(400); // Bad Request
            response.getWriter().write("{\"error\": \"Invalid input data.\"}");
        } catch (SQLException | ClassNotFoundException e) {
            response.setStatus(500); // Internal Server Error
            response.getWriter().write("{\"error\": \"An error occurred while creating slots.\"}");
            e.printStackTrace();
        }
    }
}
