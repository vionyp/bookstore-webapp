import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/bookdetail")
public class BookDetailServlet extends HttpServlet {

   @Override
   public void doGet(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();
      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head>");
      out.println("<title>Book Detail</title>");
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
      out.println("<a href='home' class='btn btn-outline-dark btn-sm mb-3'>Back to Store</a>");

      try (
         Connection conn = DriverManager.getConnection(
               "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
               "myuser", "xxxx");
         Statement stmt = conn.createStatement();
      ) {
         String id = request.getParameter("id");
         String sqlStr = "SELECT * FROM books WHERE id = " + id;
         ResultSet rset = stmt.executeQuery(sqlStr);

         if (rset.next()) {
            int qty = rset.getInt("qty");
            String stockBadge = qty > 5
                  ? "<span class='badge bg-success fs-6'>In Stock</span>"
                  : "<span class='badge bg-warning text-dark fs-6'>Low Stock (" + qty + " left)</span>";
            String image = rset.getString("image");
            if (image == null) image = "default.jpg";

            out.println("<div class='card shadow'>");
            out.println("<div class='row g-0'>");

            out.println("<div class='col-md-4'>");
            out.println("<img src='images/" + image + "' class='img-fluid rounded-start' style='height:100%; object-fit:cover;' alt='" + rset.getString("title") + "' />");
            out.println("</div>");

            out.println("<div class='col-md-8'>");
            out.println("<div class='card-body p-4'>");
            out.println("<h2 class='card-title'>" + rset.getString("title") + "</h2>");
            out.println("<p class='text-muted fs-5'>by " + rset.getString("author") + "</p>");
            out.println("<h3 class='text-danger'>$" + rset.getDouble("price") + "</h3>");
            out.println("<p>" + stockBadge + " &nbsp; <span class='text-muted'>(" + qty + " copies available)</span></p>");
            out.println("<hr/>");
            out.println("<p class='card-text'>" + rset.getString("synopsis") + "</p>");
            out.println("<hr/>");

            // Order form
            out.println("<form method='get' action='orderform'>");
            out.println("<input type='hidden' name='id' value='" + id + "' />");
            out.println("<input type='submit' value='Order Now' class='btn btn-dark btn-lg w-100' />");
            out.println("</form>");

            out.println("</div>");
            out.println("</div>");
            out.println("</div>");
            out.println("</div>");
         }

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