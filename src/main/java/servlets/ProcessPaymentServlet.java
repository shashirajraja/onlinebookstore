package servlets;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.bittercode.constant.BookStoreConstants;
import com.bittercode.model.Book;
import com.bittercode.model.Cart;
import com.bittercode.model.OrderReceipt;
import com.bittercode.model.ShoppingCart;
import com.bittercode.model.StoreException;
import com.bittercode.model.UserRole;
import com.bittercode.service.CartCalculator;
import com.bittercode.service.OrderService;
import com.bittercode.service.impl.OrderServiceImpl;
import com.bittercode.util.StoreUtil;

public class ProcessPaymentServlet extends HttpServlet {

    private final OrderService orderService;

    public ProcessPaymentServlet() {
        this(new OrderServiceImpl());
    }

    public ProcessPaymentServlet(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public void service(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        PrintWriter pw = res.getWriter();
        res.setContentType(BookStoreConstants.CONTENT_TYPE_TEXT_HTML);

        if (!StoreUtil.isLoggedIn(UserRole.CUSTOMER, req.getSession())) {
            RequestDispatcher rd = req.getRequestDispatcher("CustomerLogin.html");
            rd.include(req, res);
            pw.println("<table class=\"tab\"><tr><td>Please Login First to Continue!!</td></tr></table>");
            return;
        }

        try {
            RequestDispatcher rd = req.getRequestDispatcher("CustomerHome.html");
            rd.include(req, res);
            StoreUtil.setActiveTab(pw, "cart");
            pw.println("<div id='topmid' style='background-color:grey'>Your Orders</div>");

            HttpSession session = req.getSession();
            ShoppingCart shoppingCart = StoreUtil.getOrCreateCart(session);

            OrderReceipt receipt = orderService.placeOrder(shoppingCart);
            StoreUtil.clearCart(session);

            pw.println("<div class=\"container\">\r\n"
                    + "        <div class=\"card-columns\">");

            for (Cart item : receipt.getItems()) {
                pw.println(this.addBookToCard(item));
            }

            pw.println("</div>\r\n"
                    + "        <div class=\"alert alert-success text-center\" role=\"alert\">"
                    + "<strong>Total Paid: &#8377; " + receipt.getTotalAmount() + "</strong>"
                    + "</div>\r\n"
                    + "    </div>");
        } catch (StoreException e) {
            pw.println("<div class=\"container\"><div class=\"alert alert-danger\" role=\"alert\">"
                    + e.getErrorMessage()
                    + " <a href=\"cart\" class=\"alert-link\">Back to Cart</a>"
                    + "</div></div>");
        } catch (Exception e) {
            e.printStackTrace();
            pw.println("<div class=\"container\"><div class=\"alert alert-danger\" role=\"alert\">"
                    + "Unexpected error while processing your order."
                    + "</div></div>");
        }
    }

    public String addBookToCard(Cart item) {
        Book book = item.getBook();
        double lineAmount = CartCalculator.calculateLineAmount(item);
        String button = "<a href=\"#\" class=\"btn btn-info\">Order Placed</a>\r\n";

        return "<div class=\"card\">\r\n"
                + "                <div class=\"row card-body\">\r\n"
                + "                    <img class=\"col-sm-6\" src=\"logo.png\" alt=\"Card image cap\">\r\n"
                + "                    <div class=\"col-sm-6\">\r\n"
                + "                        <h5 class=\"card-title text-success\">" + book.getName() + "</h5>\r\n"
                + "                        <p class=\"card-text\">\r\n"
                + "                        Author: <span class=\"text-primary\" style=\"font-weight:bold;\"> "
                + book.getAuthor()
                + "</span><br>\r\n"
                + "                        Quantity: <span style=\"font-weight:bold;\">" + item.getQuantity() + "</span>\r\n"
                + "                        </p>\r\n"
                + "                    </div>\r\n"
                + "                </div>\r\n"
                + "                <div class=\"row card-body\">\r\n"
                + "                    <div class=\"col-sm-6\">\r\n"
                + "                        <p class=\"card-text\">\r\n"
                + "                        <span style='color:blue;'>Order Id: ORD" + book.getBarcode() + "TM </span>\r\n"
                + "                        <br><span class=\"text-danger\">Item Yet to be Delivered</span>\r\n"
                + "                        </p>\r\n"
                + "                    </div>\r\n"
                + "                    <div class=\"col-sm-6\">\r\n"
                + "                        <p class=\"card-text\">\r\n"
                + "                        Amount Paid: <span style=\"font-weight:bold; color:green\"> &#8377; "
                + lineAmount
                + " </span>\r\n"
                + "                        </p>\r\n"
                + button
                + "                    </div>\r\n"
                + "                </div>\r\n"
                + "            </div>";
    }
}