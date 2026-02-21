package servlets;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class ParkingSlotServletttt extends HttpServlet {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smartparking";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "admin";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String location = request.getParameter("location");
        String area = request.getParameter("area");

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        JSONArray slotsArray = new JSONArray();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            String sql = "SELECT id, slot_code, block_name, status FROM parking_slots";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, location);
            ps.setString(2, area);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                JSONObject slot = new JSONObject();
                slot.put("id", rs.getInt("id"));
                slot.put("slot_code", rs.getString("slot_code"));
                slot.put("block_name", rs.getString("block_name"));
                slot.put("status", rs.getString("status"));
                slotsArray.put(slot);
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        out.print(slotsArray.toString());
        out.flush();
    }
}