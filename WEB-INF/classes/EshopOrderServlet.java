import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

@WebServlet("/eshoporder")
public class EshopOrderServlet extends HttpServlet {

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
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

        try (
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/ebookshop?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC",
                        "myuser", "xxxx");
                Statement stmt = conn.createStatement();
        ) {
            String[] ids = request.getParameterValues("id");
            if (ids != null) {
                String custName = request.getParameter("cust_name");
                String custEmail = request.getParameter("cust_email");
                String custPhone = request.getParameter("cust_phone");

                out.println("<p class='text-muted'>Thank you, <strong>" + custName + "</strong>! Your order has been placed.</p>");
                out.println("<hr/>");

                double total = 0;
                for (int i = 0; i < ids.length; ++i) {
                    // Update qty
                    String updateSql = "UPDATE books SET qty = qty - 1 WHERE id = " + ids[i];
                    stmt.executeUpdate(updateSql);

                    // Insert order record
                    String insertSql = "INSERT INTO order_records (id, qty_ordered, cust_name, cust_email, cust_phone) VALUES ("
                            + ids[i] + ", 1, '"
                            + custName + "', '"
                            + custEmail + "', '"
                            + custPhone + "')";
                    stmt.executeUpdate(insertSql);

                    // Get book details for display
                    ResultSet rset = stmt.executeQuery("SELECT title, price FROM books WHERE id = " + ids[i]);
                    if (rset.next()) {
                        double price = rset.getDouble("price");
                        total += price;
                        out.println("<div class='d-flex justify-content-between mb-2'>");
                        out.println("<span>" + rset.getString("title") + " x1</span>");
                        out.println("<span>$" + price + "</span>");
                        out.println("</div>");
                    }
                }

                out.println("<hr/>");
                out.println("<div class='d-flex justify-content-between'>");
                out.println("<strong>Total Paid</strong>");
                out.println("<strong class='text-danger'>$" + total + "</strong>");
                out.println("</div>");

            } else {
                out.println("<p class='text-danger'>No books selected. Please go back and select a book.</p>");
            }

        } catch(SQLException ex) {
            out.println("<p class='text-danger'>Error: " + ex.getMessage() + "</p>");
            ex.printStackTrace();
        }

        out.println("<a href='home' class='btn btn-dark mt-4 w-100'>Back to Store</a>");
        out.println("</div>");
        out.println("</div>");
        out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js'></script>");
        out.println("</body></html>");
        out.close();
    }
}