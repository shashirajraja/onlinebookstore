package com.bittercode.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.bittercode.model.Book;
import com.bittercode.model.Cart;

class CartCalculatorTest {

    @Test
    @DisplayName("Deve calcular corretamente o subtotal de uma linha do carrinho")
    void deveCalcularSubtotalDaLinha() {
        Book book = new Book("9780132350884", "Clean Code", "Robert C. Martin", 120.50, 10);
        Cart item = new Cart(book, 3);

        assertEquals(361.50, CartCalculator.calculateLineAmount(item), 0.001);
    }

    @Test
    @DisplayName("Deve calcular corretamente o valor total de múltiplos itens")
    void deveCalcularTotalDeMultiplosItens() {
        Book b1 = new Book("1", "Clean Code", "Robert C. Martin", 100.0, 5);
        Book b2 = new Book("2", "Refactoring", "Martin Fowler", 150.0, 5);

        double total = CartCalculator.calculateTotal(Arrays.asList(new Cart(b1, 2), new Cart(b2, 1)));

        assertEquals(350.0, total, 0.001);
    }

    @Test
    @DisplayName("Deve retornar zero para lista nula ou vazia")
    void deveRetornarZeroParaListaNulaOuVazia() {
        assertEquals(0.0, CartCalculator.calculateTotal(null), 0.001);
        assertEquals(0.0, CartCalculator.calculateTotal(Collections.emptyList()), 0.001);
    }
}