package servlets;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReservationServlet extends HttpServlet {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smartparking";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "admin";


    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        
        String slotCode = request.getParameter("slot");
        String driverName = request.getParameter("driver_name");
        String driverLicense = request.getParameter("driver_license");
        String phone = request.getParameter("driver_phone");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            conn.setAutoCommit(false);

            
            ps = conn.prepareStatement("SELECT id,status FROM parking_slots WHERE slot_code=? FOR UPDATE");
            ps.setString(1, slotCode);
            rs = ps.executeQuery();

            if (!rs.next()) {
                out.println("<h2>Invalid slot selected.</h2>");
                conn.rollback();
                return;
            }

            int slotId = rs.getInt("id");
            String status = rs.getString("status");
            rs.close();
            ps.close();

            if (!"free".equals(status)) {
                out.println("<h2>Slot " + slotCode + " is not available.</h2>");
                conn.rollback();
                return;
            }

            
            ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM reservations WHERE driver_license=? AND status IN ('reserved','checked_in')");
            ps.setString(1, driverLicense);
            rs = ps.executeQuery();
            rs.next();
            int activeCount = rs.getInt(1);
            rs.close();
            ps.close();

            if (activeCount >= 2) {
                out.println("<h2>Maximum 2 active reservations allowed.</h2>");
                conn.rollback();
                return;
            }

            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expires = now.plusMinutes(15);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            ps = conn.prepareStatement(
                "INSERT INTO reservations (slot_id, driver_name, driver_license, phone, status, reserved_at, expires_at) " +
                "VALUES (?, ?, ?, ?, 'reserved', ?, ?)");
            ps.setInt(1, slotId);
            ps.setString(2, driverName);
            ps.setString(3, driverLicense);
            ps.setString(4, phone);
            ps.setString(5, now.format(formatter));
            ps.setString(6, expires.format(formatter));
            ps.executeUpdate();
            ps.close();

            
            ps = conn.prepareStatement("UPDATE parking_slots SET status='occupied' WHERE id=?");
            ps.setInt(1, slotId);
            ps.executeUpdate();
            ps.close();

            conn.commit();
            
            out.println("<html><body>");
            out.println("<h2>Reservation Successful!</h2>");
            out.println("<p>Slot: " + slotCode + "</p>");
            out.println("<p>Driver: " + driverName + "</p>");
            out.println("<p>License: " + driverLicense + "</p>");
            out.println("<p>Phone: " + phone + "</p>");
            out.println("<p>Reservation valid until: " + expires.format(formatter) + "</p>");
            out.println("<a href='index1.html'>Back to Home</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            if (conn != null) try { conn.rollback(); } catch (Exception ex) {}
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (ps != null) ps.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
}
