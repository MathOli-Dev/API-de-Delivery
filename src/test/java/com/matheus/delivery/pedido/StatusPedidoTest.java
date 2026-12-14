package com.matheus.delivery.pedido;

import static com.matheus.delivery.pedido.StatusPedido.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class StatusPedidoTest {

    @Test
    void segueOFluxoSemPularEtapas() {
        assertTrue(RECEBIDO.podeAvancarPara(EM_PREPARO));
        assertTrue(EM_PREPARO.podeAvancarPara(SAIU_PARA_ENTREGA));
        assertTrue(SAIU_PARA_ENTREGA.podeAvancarPara(ENTREGUE));
        assertFalse(RECEBIDO.podeAvancarPara(ENTREGUE));
        assertFalse(CANCELADO.podeAvancarPara(EM_PREPARO));
    }

    @Test
    void regrasDeCancelamento() {
        assertTrue(RECEBIDO.podeCancelar(false));
        assertFalse(EM_PREPARO.podeCancelar(false));
        assertTrue(EM_PREPARO.podeCancelar(true));
        assertFalse(SAIU_PARA_ENTREGA.podeCancelar(true));
    }

    @Test
    void totalSomaOsSubtotais() {
        var pedido = new Pedido(1L, 1L, "Rua A, 1");
        pedido.adicionar(new ItemPedido(1L, "Pizza", new BigDecimal("39.90"), 2));
        pedido.adicionar(new ItemPedido(2L, "Suco", new BigDecimal("7.50"), 1));
        assertEquals(new BigDecimal("87.30"), pedido.getTotal());
    }
}
