package servlets;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;

public class CheckInServlet extends HttpServlet {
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
                "UPDATE reservations SET status='checked_in', checked_in_at=NOW() WHERE driver_id=? AND status='reserved'");
            ps.setInt(1, Integer.parseInt(reservationId));
            int updated = ps.executeUpdate();
            ps.close();

            if (updated > 0) {
                out.print("{\"success\":true,\"message\":\"Checked in successfully.\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Check-in failed or already checked in/expired.\"}");
            }
        } catch (Exception e) {
            out.print("{\"success\":false,\"message\":\"Error: " + e.getMessage() + "\"}");
        }
    }
}