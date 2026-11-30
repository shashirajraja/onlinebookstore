package com.bittercode.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bittercode.constant.ResponseCode;
import com.bittercode.model.Book;
import com.bittercode.model.OrderReceipt;
import com.bittercode.model.ShoppingCart;
import com.bittercode.model.StoreException;
import com.bittercode.service.BookService;
import com.bittercode.service.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private BookService bookService;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        CartServiceImpl cartService = new CartServiceImpl(bookService);
        orderService = new OrderServiceImpl(bookService, cartService);
    }

    @Test
    @DisplayName("Deve finalizar pedido, dar baixa no estoque e calcular total correto")
    void deveFinalizarPedidoEDarBaixaNoEstoque() throws Exception {
        Book book = new Book("ISBN-1", "Clean Code", "Robert C. Martin", 100.0, 5);
        when(bookService.getBookById("ISBN-1")).thenReturn(book);
        when(bookService.updateBookQtyById("ISBN-1", 3)).thenReturn(ResponseCode.SUCCESS.name());

        ShoppingCart cart = new ShoppingCart();
        cart.addItem("ISBN-1");
        cart.addItem("ISBN-1");

        OrderReceipt receipt = orderService.placeOrder(cart);

        assertNotNull(receipt);
        assertEquals(1, receipt.getItems().size());
        assertEquals(200.0, receipt.getTotalAmount(), 0.001);
        verify(bookService).updateBookQtyById("ISBN-1", 3);
    }

    @Test
    @DisplayName("Deve bloquear compra quando o carrinho estiver vazio")
    void deveBloquearCompraComCarrinhoVazio() throws Exception {
        ShoppingCart cart = new ShoppingCart();

        StoreException ex = assertThrows(StoreException.class, () -> orderService.placeOrder(cart));

        assertEquals(OrderService.ERROR_EMPTY_CART, ex.getErrorCode());
        verify(bookService, never()).updateBookQtyById(anyString(), anyInt());
    }

    @Test
    @DisplayName("Deve bloquear compra quando qualquer item não tiver estoque suficiente (tudo ou nada)")
    void deveBloquearCompraSemEstoqueSuficiente() throws Exception {
        Book bookOk = new Book("ISBN-1", "Clean Code", "Robert C. Martin", 100.0, 10);
        Book bookSemEstoque = new Book("ISBN-2", "Refactoring", "Martin Fowler", 150.0, 1);

        when(bookService.getBookById("ISBN-1")).thenReturn(bookOk);
        when(bookService.getBookById("ISBN-2")).thenReturn(bookSemEstoque);

        ShoppingCart cart = new ShoppingCart();
        cart.addItem("ISBN-1");
        cart.addItem("ISBN-2");
        cart.addItem("ISBN-2"); // pede 2, mas só há 1 em estoque

        StoreException ex = assertThrows(StoreException.class, () -> orderService.placeOrder(cart));

        assertEquals(OrderService.ERROR_OUT_OF_STOCK, ex.getErrorCode());
        verify(bookService, never()).updateBookQtyById(anyString(), anyInt());
    }

    @Test
    @DisplayName("Deve fazer rollback do estoque dos itens já atualizados se um item falhar")
    void deveFazerRollbackQuandoAtualizacaoDeUmItemFalhar() throws Exception {
        Book book1 = new Book("ISBN-1", "Clean Code", "Robert C. Martin", 100.0, 10);
        Book book2 = new Book("ISBN-2", "Refactoring", "Martin Fowler", 150.0, 5);

        when(bookService.getBookById("ISBN-1")).thenReturn(book1);
        when(bookService.getBookById("ISBN-2")).thenReturn(book2);
        when(bookService.updateBookQtyById("ISBN-1", 9)).thenReturn(ResponseCode.SUCCESS.name());
        when(bookService.updateBookQtyById("ISBN-2", 4)).thenReturn(ResponseCode.FAILURE.name());
        when(bookService.updateBookQtyById("ISBN-1", 10)).thenReturn(ResponseCode.SUCCESS.name());

        ShoppingCart cart = new ShoppingCart();
        cart.addItem("ISBN-1");
        cart.addItem("ISBN-2");

        StoreException ex = assertThrows(StoreException.class, () -> orderService.placeOrder(cart));

        assertEquals(OrderService.ERROR_STOCK_UPDATE_FAILED, ex.getErrorCode());
        verify(bookService).updateBookQtyById("ISBN-1", 9);  // deu baixa
        verify(bookService).updateBookQtyById("ISBN-1", 10); // rollback para quantidade original
    }
}