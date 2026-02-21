package servlets;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;

public class CancelReservationServlet extends HttpServlet {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smartparking";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "admin";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String reservationId = request.getParameter("reservation_id");

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            PreparedStatement ps = conn.prepareStatement(
                "UPDATE reservations r JOIN parking_slots s ON r.slot_id = s.id " +
                "SET r.status='cancelled', s.status='free' " +
                "WHERE r.driver_id=? AND r.status='reserved'");
            ps.setString(1, reservationId);
            int updated = ps.executeUpdate();
            ps.close();

            if (updated > 0) {
                out.print("{\"success\":true,\"message\":\"Reservation cancelled.\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Cannot cancel within 5 minutes of expiry or already cancelled.\"}");
            }
        } catch (Exception e) {
            out.print("{\"success\":false,\"message\":\"Error: " + e.getMessage() + "\"}");
        }
    }
}