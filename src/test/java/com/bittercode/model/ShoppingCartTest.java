package com.bittercode.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ShoppingCartTest {

    @Test
    @DisplayName("Deve adicionar itens e incrementar quantidade corretamente")
    void deveAdicionarEIncrementarQuantidade() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("ISBN-01");
        cart.addItem("ISBN-01");
        cart.addItem("ISBN-02");

        assertEquals(2, cart.getQuantity("ISBN-01"));
        assertEquals(1, cart.getQuantity("ISBN-02"));
        assertEquals(2, cart.size());
        assertFalse(cart.isEmpty());
    }

    @Test
    @DisplayName("Deve decrementar quantidade e remover o item quando chegar a zero")
    void deveDecrementarERemoverQuandoChegarAZero() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("ISBN-01");
        cart.addItem("ISBN-01");

        cart.removeItem("ISBN-01");
        assertEquals(1, cart.getQuantity("ISBN-01"));

        cart.removeItem("ISBN-01");
        assertEquals(0, cart.getQuantity("ISBN-01"));
        assertTrue(cart.isEmpty());
    }

    @Test
    @DisplayName("Não deve confundir IDs que são substring de outros IDs")
    void naoDeveConfundirIdsParciais() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("10");
        cart.addItem("1");

        cart.removeItem("1");

        assertEquals(0, cart.getQuantity("1"));
        assertEquals(1, cart.getQuantity("10"));
        assertTrue(cart.getBookIds().contains("10"));
    }

    @Test
    @DisplayName("Deve rejeitar bookId nulo ou em branco")
    void deveRejeitarBookIdInvalido() {
        ShoppingCart cart = new ShoppingCart();

        assertThrows(IllegalArgumentException.class, () -> cart.addItem(null));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem("   "));
        assertThrows(IllegalArgumentException.class, () -> cart.removeItem(""));
    }

    @Test
    @DisplayName("Deve esvaziar o carrinho ao chamar clear")
    void deveEsvaziarCarrinho() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("ISBN-01");
        cart.addItem("ISBN-02");

        cart.clear();

        assertTrue(cart.isEmpty());
        assertEquals(0, cart.size());
    }
}