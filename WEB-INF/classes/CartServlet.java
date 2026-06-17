import java.io.*;
import java.sql.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

   @Override
   public void doGet(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();

      String action = request.getParameter("action");
      HttpSession session = request.getSession();

      Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");
      if (cart == null) {
         cart = new LinkedHashMap<>();
         session.setAttribute("cart", cart);
      }

      // Add to cart
      if ("add".equals(action)) {
         String id = request.getParameter("id");
         cart.put(id, cart.getOrDefault(id, 0) + 1);
         session.setAttribute("cart", cart);
         response.sendRedirect("home");
         return;
      }

      // Remove from cart
      if ("remove".equals(action)) {
         String id = request.getParameter("id");
         cart.remove(id);
         session.setAttribute("cart", cart);
         response.sendRedirect("cart");
         return;
      }

      // Clear cart
      if ("clear".equals(action)) {
         cart.clear();
         session.setAttribute("cart", cart);
         response.sendRedirect("cart");
         return;
      }

      // View cart
      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head>");
      out.println("<title>My Cart</title>");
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
      out.println("<h2 class='mb-4'><img src='images/Cart.png' style='height:40px;' /> My Cart</h2>");

      if (cart.isEmpty()) {
         out.println("<div class='alert alert-info'>Your cart is empty! <a href='home'>Continue Shopping</a></div>");
      } else {
         try (
            Connection conn = DriverManager.getConnection(
                  "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
                  "myuser", "xxxx");
            Statement stmt = conn.createStatement();
         ) {
            out.println("<div class='card shadow'>");
            out.println("<div class='card-body'>");
            out.println("<table class='table table-hover align-middle mb-0'>");
            out.println("<thead class='table-dark'>");
            out.println("<tr>");
            out.println("<th>Book</th>");
            out.println("<th>Author</th>");
            out.println("<th>Price</th>");
            out.println("<th>Qty</th>");
            out.println("<th>Subtotal</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");
            out.println("</thead>");
            out.println("<tbody>");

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
                  String image = rset.getString("image");
                  if (image == null) image = "default.jpg";

                  out.println("<tr>");
                  out.println("<td>");
                  out.println("<div class='d-flex align-items-center gap-3'>");
                  out.println("<img src='images/" + image + "' style='width:50px; height:70px; object-fit:cover; border-radius:4px;' />");
                  out.println("<strong>" + rset.getString("title") + "</strong>");
                  out.println("</div>");
                  out.println("</td>");
                  out.println("<td class='text-muted'>" + rset.getString("author") + "</td>");
                  out.println("<td class='text-danger fw-bold'>$" + price + "</td>");
                  out.println("<td><span class='badge bg-secondary fs-6'>" + qty + "</span></td>");
                  out.println("<td class='fw-bold'>$" + subtotal + "</td>");
                  out.println("<td><a href='cart?action=remove&id=" + bookId + "' class='btn btn-outline-danger btn-sm'>Remove</a></td>");
                  out.println("</tr>");
               }
            }

            out.println("</tbody>");
            out.println("<tfoot class='table-light'>");
            out.println("<tr>");
            out.println("<td colspan='4' class='text-end fw-bold'>Total:</td>");
            out.println("<td colspan='2' class='fw-bold text-danger fs-5'>$" + total + "</td>");
            out.println("</tr>");
            out.println("</tfoot>");
            out.println("</table>");
            out.println("</div>");
            out.println("</div>");

            out.println("<div class='d-flex gap-2 mt-3'>");
            out.println("<a href='home' class='btn btn-outline-dark'>Continue Shopping</a>");
            out.println("<a href='cart?action=clear' class='btn btn-outline-danger'>Clear Cart</a>");
            out.println("<a href='cartcheckout' class='btn btn-dark btn-lg ms-auto'><img src='images/Confirm.png' style='height:40px;' /> Checkout</a>");
            out.println("</div>");

         } catch(SQLException ex) {
            out.println("<p class='text-danger'>Error: " + ex.getMessage() + "</p>");
            ex.printStackTrace();
         }
      }

      out.println("</div>");
      out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
      out.println("</body></html>");
      out.close();
   }
}