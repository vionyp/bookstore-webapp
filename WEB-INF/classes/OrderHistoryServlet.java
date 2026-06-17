import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/orderhistory")
public class OrderHistoryServlet extends HttpServlet {

   @Override
   public void doGet(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();
      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head>");
      out.println("<title>Order History</title>");
      out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' />");
      out.println("</head>");
      out.println("<body class='bg-light'>");

      // Navbar
      out.println("<nav class='navbar navbar-dark bg-dark px-4 mb-4'>");
      out.println("<a class='navbar-brand' href='home'><img src='images/HelloBook.png' style='height:40px;' /></a>");
      out.println("<div>");
      out.println("<a class='btn btn-outline-light btn-sm me-2' href='home'><img src='images/Home.png' style='height:25px;' /> Home</a>");
      out.println("<a class='btn btn-outline-light btn-sm me-2' href='orderhistory'><img src='images/OrderHistory.png' style='height:25px;' /> Order History</a>");
      out.println("<a class='btn btn-warning btn-sm' href='cart'><img src='images/Cart.png' style='height:40px;' /> Cart</a>");
      out.println("</div>");
      out.println("</nav>");

      out.println("<div class='container'>");
      out.println("<h2 class='mb-4'>Order History</h2>");

      try (
         Connection conn = DriverManager.getConnection(
               "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
               "myuser", "xxxx");
         Statement stmt = conn.createStatement();
      ) {
         String sqlStr = "SELECT o.id, b.title, b.author, b.price, o.qty_ordered, "
               + "o.cust_name, o.cust_email, o.cust_phone "
               + "FROM order_records o JOIN books b ON o.id = b.id "
               + "ORDER BY o.id DESC";

         ResultSet rset = stmt.executeQuery(sqlStr);

         out.println("<div class='card shadow'>");
         out.println("<div class='card-body'>");
         out.println("<table class='table table-hover align-middle mb-0'>");
         out.println("<thead class='table-dark'>");
         out.println("<tr>");
         out.println("<th>Book Title</th>");
         out.println("<th>Author</th>");
         out.println("<th>Price</th>");
         out.println("<th>Qty</th>");
         out.println("<th>Customer</th>");
         out.println("<th>Email</th>");
         out.println("<th>Phone</th>");
         out.println("</tr>");
         out.println("</thead>");
         out.println("<tbody>");

         int count = 0;
         while(rset.next()) {
            String custName = rset.getString("cust_name");
            String custEmail = rset.getString("cust_email");
            String custPhone = rset.getString("cust_phone");

            out.println("<tr>");
            out.println("<td><strong>" + rset.getString("title") + "</strong></td>");
            out.println("<td class='text-muted'>" + rset.getString("author") + "</td>");
            out.println("<td class='text-danger fw-bold'>$" + rset.getDouble("price") + "</td>");
            out.println("<td><span class='badge bg-secondary'>" + rset.getInt("qty_ordered") + "</span></td>");
            out.println("<td>" + (custName != null && !custName.isEmpty() ? custName : "<span class='text-muted'>-</span>") + "</td>");
            out.println("<td>" + (custEmail != null && !custEmail.isEmpty() ? custEmail : "<span class='text-muted'>-</span>") + "</td>");
            out.println("<td>" + (custPhone != null && !custPhone.isEmpty() ? custPhone : "<span class='text-muted'>-</span>") + "</td>");
            out.println("</tr>");
            count++;
         }

         out.println("</tbody>");
         out.println("</table>");
         out.println("</div>");
         out.println("</div>");
         out.println("<p class='mt-3 text-muted'>Total orders: " + count + "</p>");

      } catch(SQLException ex) {
         out.println("<p class='text-danger'>Error: " + ex.getMessage() + "</p>");
         ex.printStackTrace();
      }

      out.println("</div>");
      out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
      out.println("</body></html>");
      out.close();
   }
}