package servlets;


import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class SlotStatusServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        JSONArray slotArray = new JSONArray();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/smartparking", "root", "admin"
            );

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT slot_code, status FROM parking_slots");

            while(rs.next()){
                JSONObject obj = new JSONObject();
                obj.put("slots", rs.getString("slot_code"));
                obj.put("status", rs.getString("status")); 
                slotArray.put(obj);
            }

            rs.close();
            stmt.close();
            con.close();

        } catch(Exception e) {
            e.printStackTrace();
        }

        PrintWriter out = response.getWriter();
        out.print(slotArray.toString());
        out.flush();
    }
}
