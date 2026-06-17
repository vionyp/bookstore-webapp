import java.io.*;
import java.sql.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/cartcheckout")
public class CartCheckoutServlet extends HttpServlet {

   @Override
   public void doGet(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();

      HttpSession session = request.getSession();
      Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");

      if (cart == null || cart.isEmpty()) {
         response.sendRedirect("cart");
         return;
      }

      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head>");
      out.println("<title>Checkout</title>");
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

      out.println("<div class='container' style='max-width:600px'>");
      out.println("<h2 class='mb-4'>Checkout</h2>");

      // Order summary
      out.println("<div class='card shadow mb-4'>");
      out.println("<div class='card-header bg-dark text-white'><strong>Order Summary</strong></div>");
      out.println("<div class='card-body'>");

      try (
         Connection conn = DriverManager.getConnection(
               "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
               "myuser", "xxxx");
         Statement stmt = conn.createStatement();
      ) {
         double total = 0;
         for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String bookId = entry.getKey();
            int qty = entry.getValue();
            String sqlStr = "SELECT * FROM books WHERE id = " + bookId;
            ResultSet rset = stmt.executeQuery(sqlStr);
            if (rset.next()) {
               double price = rset.getDouble("price");
               double subtotal = price * qty;
               total += subtotal;
               out.println("<div class='d-flex justify-content-between mb-2'>");
               out.println("<span>" + rset.getString("title") + " x" + qty + "</span>");
               out.println("<span class='fw-bold'>$" + subtotal + "</span>");
               out.println("</div>");
            }
         }
         out.println("<hr/>");
         out.println("<div class='d-flex justify-content-between'>");
         out.println("<strong>Total</strong>");
         out.println("<strong class='text-danger fs-5'>$" + total + "</strong>");
         out.println("</div>");
      } catch(SQLException ex) {
         out.println("<p class='text-danger'>Error: " + ex.getMessage() + "</p>");
      }

      out.println("</div>");
      out.println("</div>");

      // Customer form
      out.println("<div class='card shadow'>");
      out.println("<div class='card-header bg-dark text-white'><strong>Your Details</strong></div>");
      out.println("<div class='card-body'>");
      out.println("<form method='post' action='cartorder'>");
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
      out.println("<input type='submit' value='Place Order' class='btn btn-dark w-100 btn-lg' />");
      out.println("</form>");
      out.println("</div>");
      out.println("</div>");

      out.println("</div>");
      out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
      out.println("</body></html>");
      out.close();
   }
}