package com.bittercode.util;

import java.io.PrintWriter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import com.bittercode.constant.SessionAttributes;
import com.bittercode.model.ShoppingCart;
import com.bittercode.model.UserRole;

/*
 * Store Util File To Store Commonly used methods
 */
public class StoreUtil {

    /**
     * Check if the User is logged in with the requested role
     */
    public static boolean isLoggedIn(UserRole role, HttpSession session) {
        return session != null && role != null && session.getAttribute(role.toString()) != null;
    }

    /**
     * Modify the active tab in the page menu bar
     */
    public static void setActiveTab(PrintWriter pw, String activeTab) {
        pw.println("<script>document.getElementById(activeTab).classList.remove(\"active\");activeTab=" + activeTab
                + "</script>");
        pw.println("<script>document.getElementById('" + activeTab + "').classList.add(\"active\");</script>");
    }

    /**
     * Retorna o ShoppingCart da sessão ou cria um novo se ainda não existir.
     */
    public static ShoppingCart getOrCreateCart(HttpSession session) {
        ShoppingCart cart = (ShoppingCart) session.getAttribute(SessionAttributes.SHOPPING_CART);
        if (cart == null) {
            cart = new ShoppingCart();
            session.setAttribute(SessionAttributes.SHOPPING_CART, cart);
        }
        return cart;
    }

    /**
     * Remove o carrinho da sessão após finalização do pedido.
     */
    public static void clearCart(HttpSession session) {
        if (session != null) {
            session.removeAttribute(SessionAttributes.SHOPPING_CART);
        }
    }

    /**
     * Add/Remove/Update Item in the cart using the ShoppingCart domain object.
     */
    public static void updateCartItems(HttpServletRequest req) {
        String selectedBookId = req.getParameter("selectedBookId");
        if (selectedBookId == null || selectedBookId.trim().isEmpty()) {
            return;
        }

        ShoppingCart cart = getOrCreateCart(req.getSession());
        String bookId = selectedBookId.trim();

        if (req.getParameter("addToCart") != null) {
            cart.addItem(bookId);
        } else if (req.getParameter("removeFromCart") != null) {
            cart.removeItem(bookId);
        }
    }

    /**
     * Retorna a quantidade atual de um livro no carrinho da sessão.
     */
    public static int getCartItemQuantity(HttpSession session, String bCode) {
        if (session == null || bCode == null || bCode.trim().isEmpty()) {
            return 0;
        }
        ShoppingCart cart = (ShoppingCart) session.getAttribute(SessionAttributes.SHOPPING_CART);
        return cart == null ? 0 : cart.getQuantity(bCode.trim());
    }
}