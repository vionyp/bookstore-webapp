import java.io.*;
import java.sql.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/cartorder")
public class CartOrderServlet extends HttpServlet {

   @Override
   public void doPost(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();

      HttpSession session = request.getSession();
      Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");

      if (cart == null || cart.isEmpty()) {
         response.sendRedirect("cart");
         return;
      }

      String custName = request.getParameter("cust_name");
      String custEmail = request.getParameter("cust_email");
      String custPhone = request.getParameter("cust_phone");

      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head>");
      out.println("<title>Order Confirmed</title>");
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
      out.println("<div class='card shadow p-4 text-center'>");
      out.println("<h2 class='mb-3'>Order Confirmed!</h2>");
      out.println("<p class='text-muted'>Thank you, <strong>" + custName + "</strong>! Your order has been placed.</p>");
      out.println("<hr/>");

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

            // Update stock
            String updateSql = "UPDATE books SET qty = qty - " + qty + " WHERE id = " + bookId;
            stmt.executeUpdate(updateSql);

            // Insert order record
            String insertSql = "INSERT INTO order_records (id, qty_ordered, cust_name, cust_email, cust_phone) VALUES ("
                  + bookId + ", " + qty + ", '"
                  + custName + "', '"
                  + custEmail + "', '"
                  + custPhone + "')";
            stmt.executeUpdate(insertSql);

            // Get price for total
            ResultSet rset = stmt.executeQuery("SELECT title, price FROM books WHERE id = " + bookId);
            if (rset.next()) {
               double subtotal = rset.getDouble("price") * qty;
               total += subtotal;
               out.println("<div class='d-flex justify-content-between mb-2'>");
               out.println("<span>" + rset.getString("title") + " x" + qty + "</span>");
               out.println("<span>$" + subtotal + "</span>");
               out.println("</div>");
            }
         }
         out.println("<hr/>");
         out.println("<div class='d-flex justify-content-between'>");
         out.println("<strong>Total Paid</strong>");
         out.println("<strong class='text-danger'>$" + total + "</strong>");
         out.println("</div>");

      } catch(SQLException ex) {
         out.println("<p class='text-danger'>Error: " + ex.getMessage() + "</p>");
         ex.printStackTrace();
      }

      // Clear cart after order
      cart.clear();
      session.setAttribute("cart", cart);

      out.println("<a href='home' class='btn btn-dark mt-4 w-100'> Back to Store</a>");
      out.println("</div>");
      out.println("</div>");
      out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
      out.println("</body></html>");
      out.close();
   }
}