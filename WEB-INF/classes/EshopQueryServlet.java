import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/eshopquery")
public class EshopQueryServlet extends HttpServlet {

   @Override
   public void doGet(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();
      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head><title>Query Response</title></head>");
      out.println("<body>");

      try (
         Connection conn = DriverManager.getConnection(
               "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
               "myuser", "xxxx");
         Statement stmt = conn.createStatement();
      ) {
         String[] authors = request.getParameterValues("author");
         if (authors == null) {
            out.println("<h2>No author selected. Please go back!</h2>");
            out.println("</body></html>");
            return;
         }

         String sqlStr = "SELECT * FROM books WHERE author IN (";
         for (int i = 0; i < authors.length; ++i) {
            if (i < authors.length - 1) {
               sqlStr += "'" + authors[i] + "', ";
            } else {
               sqlStr += "'" + authors[i] + "'";
            }
         }
         sqlStr += ") AND qty > 0 ORDER BY author ASC, title ASC";

         ResultSet rset = stmt.executeQuery(sqlStr);

         out.println("<form method='get' action='eshoporder'>");
         out.println("<table border='1'>");
         out.println("<tr><th>Select</th><th>Author</th><th>Title</th><th>Price</th></tr>");
         while(rset.next()) {
            out.println("<tr>");
            out.println("<td><input type='checkbox' name='id' value='"
                  + rset.getString("id") + "' /></td>");
            out.println("<td>" + rset.getString("author") + "</td>");
            out.println("<td>" + rset.getString("title") + "</td>");
            out.println("<td>$" + rset.getDouble("price") + "</td>");
            out.println("</tr>");
         }
         out.println("</table>");
         out.println("<br/>");
         out.println("<p>Enter your Name: <input type='text' name='cust_name' /></p>");
         out.println("<p>Enter your Email: <input type='text' name='cust_email' /></p>");
         out.println("<p>Enter your Phone Number: <input type='text' name='cust_phone' /></p>");
         out.println("<br/><input type='submit' value='ORDER' />");
         out.println("</form>");

      } catch(SQLException ex) {
         out.println("<p>Error: " + ex.getMessage() + "</p>");
         ex.printStackTrace();
      }
      out.println("</body></html>");
      out.close();
   }
}