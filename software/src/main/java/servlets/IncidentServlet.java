package servlets;

import com.google.gson.Gson;
import database.tables.EditIncidentsTable;
import database.tables.EditParticipantsTable;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mainClasses.Incident;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class IncidentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        String loggedInUser = (session != null) ? (String) session.getAttribute("loggedIn") : null;
        String userPhone;

        if (loggedInUser == null) {
            userPhone = request.getParameter("telephone");
        } else {
            userPhone = (String) session.getAttribute("phone");
        }

        // Validate if the user is actually an admin
        boolean isAdmin = (session != null && Boolean.TRUE.equals(session.getAttribute("isAdmin")));

        // Validate the phone number for guest users
        if (userPhone == null || userPhone.isEmpty()) {
            response.setStatus(400); // Bad request
            response.getWriter().write("{\"success\": false, \"error\": \"Phone number is required for guest submissions.\"}");
            return;
        }

        try {
            // Retrieve parameters from the request
            String type = request.getParameter("type");
            String location = request.getParameter("address");
            String description = request.getParameter("description");
            String latitude = request.getParameter("latitude");
            String longitude = request.getParameter("longitude");
            String municipality = request.getParameter("municipality");
            String prefecture = request.getParameter("prefecture");

            // Validate mandatory fields
            if (type == null || type.isEmpty() || location == null || location.isEmpty() || description == null || description.isEmpty()) {
                response.setStatus(400); // Bad request
                response.getWriter().write("{\"success\": false, \"error\": \"Missing mandatory fields (type, address, description).\"}");
                return;
            }

            // Parse optional latitude and longitude
            Double lat = (latitude != null && !latitude.isEmpty()) ? Double.parseDouble(latitude) : null;
            Double lon = (longitude != null && !longitude.isEmpty()) ? Double.parseDouble(longitude) : null;

            // Save the incident to the database
            EditIncidentsTable incidentsTable = new EditIncidentsTable();
            Incident incident = new Incident();
            incident.setIncident_type(type);
            incident.setDescription(description);
            incident.setAddress(location);
            incident.setLat(lat);
            incident.setLon(lon);
            incident.setMunicipality(municipality);
            incident.setPrefecture(prefecture);
            String danger = "unknown";
            // Assign user type
            if (isAdmin) {
                incident.setUser_type("admin");
                danger = request.getParameter("danger");
            } else if (loggedInUser != null) {
                incident.setUser_type("user");
            } else {
                incident.setUser_type("guest");
            }
            incident.setDanger(danger);
            // Assign status
            String status = isAdmin ? "running" : "submitted";
            incident.setStatus(status);

            // Set the phone number from either session or request
            incident.setUser_phone(userPhone);

            // Set the start date/time
            incident.setStart_datetime();

            // Save incident to the database
            incidentsTable.createNewIncident(incident);

            // Respond with success
            response.setStatus(200);
            response.getWriter().write("{\"success\": true, \"message\": \"Incident reported successfully.\"}");
        } catch (NumberFormatException e) {
            response.setStatus(400); // Bad request
            response.getWriter().write("{\"success\": false, \"error\": \"Invalid latitude or longitude.\"}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500); // Internal server error
            response.getWriter().write("{\"success\": false, \"error\": \"An error occurred while reporting the incident.\"}");
        }
    }


    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            EditIncidentsTable incidentsTable = new EditIncidentsTable();
            if ("getRunning".equals(action)) {
                List<Incident> runningIncidents = incidentsTable.getRunningIncidents();
                String json = new Gson().toJson(runningIncidents);
                response.getWriter().write(json); // Send the JSON response
            } else if ("getAll".equals(action)) {
                List<Incident> allIncidents = incidentsTable.getAllIncidents();
                String json = new Gson().toJson(allIncidents);
                response.getWriter().write(json); // Send the JSON response
            } else {
                response.setStatus(400); // Bad request
                response.getWriter().write("{\"error\":\"Invalid action.\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500); // Internal server error
            response.getWriter().write("{\"error\":\"Failed to fetch incidents.\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        try {
            String incidentIdParam = request.getParameter("incidentId");
            String field = request.getParameter("field");
            String value = request.getParameter("value");
            String participantComment = request.getParameter("participantComment"); // New parameter
            String danger = request.getParameter("danger"); // New danger parameter

            if (incidentIdParam == null || field == null || value == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.write("{\"success\":false, \"error\":\"Missing parameters: incidentId, field, value.\"}");
                return;
            }

            int incidentId = Integer.parseInt(incidentIdParam);

            // Build the updates map
            HashMap<String, String> updates = new HashMap<>();
            updates.put(field, value);

            // If admin sets status=finished, set end_datetime automatically
            if (field.equalsIgnoreCase("status") &&
                    (value.equalsIgnoreCase("finished") || value.equalsIgnoreCase("fake"))) {
                updates.put("end_datetime", new java.sql.Timestamp(System.currentTimeMillis()).toString());
            }

            // Update the incident
            EditIncidentsTable incidentsTable = new EditIncidentsTable();
            incidentsTable.updateIncident(String.valueOf(incidentId), updates);

            // Update participant with custom comment if provided
            if (field.equalsIgnoreCase("status") && value.equalsIgnoreCase("finished") && participantComment != null) {
                EditParticipantsTable participantsTable = new EditParticipantsTable();
                participantsTable.setParticipantComment(incidentId, participantComment);
            }

            out.write("{\"success\":true, \"message\":\"Incident updated successfully.\"}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"success\":false, \"error\":\"Failed to update the incident.\"}");
        }
    }


}

