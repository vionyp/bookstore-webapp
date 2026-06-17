import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/home")
public class EshopHomeServlet extends HttpServlet {

   @Override
   public void doGet(HttpServletRequest request, HttpServletResponse response)
               throws ServletException, IOException {
      response.setContentType("text/html");
      PrintWriter out = response.getWriter();
      out.println("<!DOCTYPE html>");
      out.println("<html>");
      out.println("<head>");
      out.println("<title>BookStore</title>");
      out.println("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css' />");
      out.println("<style>");
      out.println(".card-img-top { height: 250px; object-fit: cover; }");
      out.println(".card { transition: transform 0.2s; }");
      out.println(".card:hover { transform: scale(1.03); box-shadow: 0 4px 16px rgba(0,0,0,0.15); }");
      out.println("</style>");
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

      // Search bar
      out.println("<div class='container mb-4'>");
      out.println("<form method='get' action='home' class='row g-2'>");
      out.println("<div class='col-md-6'>");
      out.println("<input type='text' name='search' class='form-control' placeholder='Search by title or author...' value='"
            + (request.getParameter("search") != null ? request.getParameter("search") : "") + "' />");
      out.println("</div>");
      out.println("<div class='col-md-3'>");
      out.println("<select name='sort' class='form-select'>");
      out.println("<option value='title'>Sort by Title</option>");
      out.println("<option value='price_asc'>Price: Low to High</option>");
      out.println("<option value='price_desc'>Price: High to Low</option>");
      out.println("</select>");
      out.println("</div>");
      out.println("<div class='col-md-2'>");
      out.println("<input type='submit' value='Search' class='btn btn-dark w-100' />");
      out.println("</div>");
      out.println("</form>");
      out.println("</div>");

      try (
         Connection conn = DriverManager.getConnection(
               "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
               "myuser", "xxxx");
         Statement stmt = conn.createStatement();
      ) {
         String search = request.getParameter("search");
         String sort = request.getParameter("sort");

         String sqlStr = "SELECT * FROM books WHERE qty > 0";
         if (search != null && !search.isEmpty()) {
            sqlStr += " AND (title LIKE '%" + search + "%' OR author LIKE '%" + search + "%')";
         }
         if (sort != null && sort.equals("price_asc")) {
            sqlStr += " ORDER BY price ASC";
         } else if (sort != null && sort.equals("price_desc")) {
            sqlStr += " ORDER BY price DESC";
         } else {
            sqlStr += " ORDER BY title ASC";
         }

         ResultSet rset = stmt.executeQuery(sqlStr);

         out.println("<div class='container'>");
         out.println("<div class='row row-cols-1 row-cols-md-4 g-4'>");

         int count = 0;
         while(rset.next()) {
            int qty = rset.getInt("qty");
            String stockBadge = qty > 5
                  ? "<span class='badge bg-success'>In Stock</span>"
                  : "<span class='badge bg-warning text-dark'>Low Stock (" + qty + " left)</span>";
            String synopsis = rset.getString("synopsis");
            String shortSynopsis = synopsis != null && synopsis.length() > 80
                  ? synopsis.substring(0, 80) + "..." : synopsis;
            String image = rset.getString("image");
            if (image == null) image = "default.jpg";

            out.println("<div class='col'>");
            out.println("<div class='card h-100'>");
            out.println("<img src='images/" + image + "' class='card-img-top' alt='" + rset.getString("title") + "' />");
            out.println("<div class='card-body d-flex flex-column'>");
            out.println("<h5 class='card-title'>" + rset.getString("title") + "</h5>");
            out.println("<p class='card-text text-muted small'>" + rset.getString("author") + "</p>");
            out.println("<p class='card-text fw-bold text-danger'>$" + rset.getDouble("price") + "</p>");
            out.println("<p class='card-text'>" + stockBadge + "</p>");
            out.println("<p class='card-text small text-secondary flex-grow-1'>" + (shortSynopsis != null ? shortSynopsis : "") + "</p>");
            out.println("<div class='d-flex gap-2 mt-auto'>");
            out.println("<a href='bookdetail?id=" + rset.getString("id") + "' class='btn btn-outline-dark btn-sm flex-grow-1'>Details</a>");
            out.println("<a href='cart?action=add&id=" + rset.getString("id") + "' class='btn btn-dark btn-sm flex-grow-1'><img src='images/Cart.png' style='height:40px;' /> Add</a>");
            out.println("</div>");
            out.println("</div>");
            out.println("</div>");
            out.println("</div>");
            count++;
         }

         out.println("</div>");
         out.println("<p class='mt-3 text-muted'>" + count + " books found</p>");
         out.println("</div>");

      } catch(SQLException ex) {
         out.println("<p class='text-danger'>Error: " + ex.getMessage() + "</p>");
         ex.printStackTrace();
      }

      out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
      out.println("</body></html>");
      out.close();
   }
}