import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/orderform")
public class OrderFormServlet extends HttpServlet {

   @Override
   public void doGet(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();
      String id = request.getParameter("id");

      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head>");
      out.println("<title>Order Form</title>");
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

      out.println("<div class='container' style='max-width: 500px;'>");
      out.println("<div class='card shadow p-4'>");
      out.println("<h3 class='mb-4'>Complete Your Order</h3>");

      try (
         Connection conn = DriverManager.getConnection(
               "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
               "myuser", "xxxx");
         Statement stmt = conn.createStatement();
      ) {
         // The detail of that specific book
         String sqlStr = "SELECT * FROM books WHERE id = " + id;
         ResultSet rset = stmt.executeQuery(sqlStr);
         if (rset.next()) {
            out.println("<div class='alert alert-secondary mb-4'>");
            out.println("<strong>" + rset.getString("title") + "</strong><br/>");
            out.println("<small>by " + rset.getString("author") + "</small><br/>");
            out.println("<strong class='text-danger'>$" + rset.getDouble("price") + "</strong>");
            out.println("</div>");
         }
      } catch(SQLException ex) {
         out.println("<p class='text-danger'>Error: " + ex.getMessage() + "</p>");
      }

      // Form
      out.println("<form method='get' action='eshoporder'>");
      out.println("<input type='hidden' name='id' value='" + id + "' />");
      out.println("<div class='mb-3'>");
      out.println("<label class='form-label'>Your Name</label>");
      out.println("<input type='text' name='cust_name' class='form-control' placeholder='Enter your name' required />");
      out.println("</div>");
      out.println("<div class='mb-3'>");
      out.println("<label class='form-label'>Your Email</label>");
      out.println("<input type='text' name='cust_email' class='form-control' placeholder='Enter your email' required />");
      out.println("</div>");
      out.println("<div class='mb-3'>");
      out.println("<label class='form-label'>Your Phone</label>");
      out.println("<input type='text' name='cust_phone' class='form-control' placeholder='Enter your phone' required />");
      out.println("</div>");
      out.println("<input type='submit' value='Confirm Order' class='btn btn-dark w-100 btn-lg' />");
      out.println("</form>");

      out.println("</div>");
      out.println("</div>");
      out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
      out.println("</body></html>");
      out.close();
   }
}