package mainClasses;

import static spark.Spark.*;
import com.google.gson.Gson;
import database.tables.EditIncidentsTable;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class IncidentAPI {
    public static void main(String[] args) {
        // Initialize the Spark API
        post("/incident/", (req, res) -> {
            res.type("application/json");

            // Get JSON from the request body
            String json = req.body();
            JSONObject jsonObject = new JSONObject(json);

            // Validate data
            if (!validateIncidentData(jsonObject)) {
                res.status(406); // Not Acceptable
                return "{\"error\": \"Invalid data\"}";
            }

            // Convert the JSON to an Incident object
            Incident incident = new Incident();
            incident.setIncident_type(jsonObject.getString("incident_type"));
            incident.setDescription(jsonObject.getString("description"));
            incident.setUser_phone(jsonObject.getString("user_phone"));
            incident.setUser_type(jsonObject.getString("user_type"));
            incident.setAddress(jsonObject.getString("address"));
            incident.setMunicipality(jsonObject.getString("municipality"));
            incident.setPrefecture(jsonObject.getString("prefecture"));
            incident.setLat(jsonObject.optDouble("lat", 0.0));
            incident.setLon(jsonObject.optDouble("lon", 0.0));
            incident.setDanger(jsonObject.optString("danger", "low"));
            incident.setStatus("submitted");
            incident.setStart_datetime();
            // Save incident to the database
            EditIncidentsTable incidentTable = new EditIncidentsTable();
            incidentTable.addIncidentFromJSON(json);

            // Return success message
            res.status(200);
            return "{\"message\": \"Incident submitted successfully\"}";
        });

        get("/incidents/:type/:status", (req, res) -> {
            res.type("application/json");

            String type = req.params(":type");
            String status = req.params(":status");
            String municipality = req.queryParams("municipality");

            // Retrieve incidents from the database
            EditIncidentsTable incidentTable = new EditIncidentsTable();
            ArrayList<Incident> incidents = incidentTable.databaseToIncidentsSearch(type, status, municipality);

            // Return incidents as a JSON array
            return new Gson().toJson(incidents);
        });

        put("/incidentStatus/:incident_id/:status", (req, res) -> {
            res.type("application/json");

            int incidentId = Integer.parseInt(req.params(":incident_id"));
            String newStatus = req.params(":status");

            HashMap<String, String> updates = new HashMap<>();

            EditIncidentsTable incidentTable = new EditIncidentsTable();
            ArrayList<Incident> incidents = incidentTable.databaseToIncidents();
            Incident incident = null;
            for (Incident i : incidents) {
                if (i.getIncident_id() == incidentId) {
                    incident = i;
                    break;
                }
            }

            if (incident == null) {
                res.status(404); // Not Found
                return "{\"error\": \"Incident not found\"}";
            }

            String currentStatus = incident.getStatus();

            if (currentStatus.equals("submitted")) {
                if (newStatus.equals("running") || newStatus.equals("fake")) {
                    updates.put("status", newStatus);
                } else {
                    res.status(406); // Not Acceptable
                    return "{\"error\": \"Invalid status transition from submitted\"}";
                }
            } else if (currentStatus.equals("running")) {
                if (newStatus.equals("finished")) {
                    updates.put("status", newStatus);
                    updates.put("end_datetime", java.time.LocalDateTime.now().toString());
                } else {
                    res.status(406); // Not Acceptable
                    return "{\"error\": \"Invalid status transition from running\"}";
                }
            } else {
                res.status(406); // Not Acceptable
                return "{\"error\": \"Status transition not allowed\"}";
            }

            incidentTable.updateIncident(String.valueOf(incidentId), updates);

            res.status(200);
            return "{\"message\": \"Incident status updated successfully\"}";
        });


        delete("/incidentDeletion/:incident_id", (req, res) -> {
            res.type("application/json");

            int incidentId = Integer.parseInt(req.params(":incident_id"));

            // Delete the incident
            EditIncidentsTable incidentTable = new EditIncidentsTable();
            incidentTable.deleteIncident(String.valueOf(incidentId));

            // Return success message
            res.status(200);
            return "{\"message\": \"Incident deleted successfully\"}";
        });
    }

    private static boolean validateIncidentData(JSONObject data) {
        String phone = data.getString("user_phone");
        String incidentType = data.getString("incident_type");
        String user_type = data.getString("user_type");
        String prefecture = data.getString("prefecture");

        return  (phone.length() >= 10 && phone.length() <= 14 ) &&
                (user_type.equals("guest") || user_type.equals("admin") || user_type.equals("user")) &&
                (incidentType.equals("fire") || incidentType.equals("accident")) &&
                (prefecture.equals("heraklion") || prefecture.equals("chania") || prefecture.equals("rethymno") || prefecture.equals("lasithi"));
    }
}
