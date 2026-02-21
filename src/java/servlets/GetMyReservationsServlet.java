package servlets;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class GetMyReservationsServlet extends HttpServlet {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smartparking";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "admin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String driverId = request.getParameter("driver_id");
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String sql = "SELECT r.driver_id, s.slot_code, s.block, r.status, r.reserved_at, r.expires_at " +
             "FROM reservations r " +
             "JOIN parking_slots s ON r.slot_id = s.id " +
             "WHERE r.driver_license=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, driverId); 
            ResultSet rs = ps.executeQuery();

            JSONArray arr = new JSONArray();
            while (rs.next()) {
                JSONObject obj = new JSONObject();
                obj.put("driver_id", rs.getInt("driver_id"));
                obj.put("slot_code", rs.getString("slot_code"));
                obj.put("block", rs.getString("block"));
                obj.put("status", rs.getString("status"));
                obj.put("reserved_at", rs.getString("reserved_at"));
                obj.put("expires_at", rs.getString("expires_at"));
//                obj.put("minutes_to_expiry", rs.getLong("minutes_to_expiry"));

                arr.put(obj);
            }
            out.print(arr.toString());
        } catch (Exception e) {
            e.printStackTrace(); 
            out.print("[]");
        }
    }
}