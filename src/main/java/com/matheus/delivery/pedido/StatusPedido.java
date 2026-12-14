package com.matheus.delivery.pedido;

public enum StatusPedido {
    RECEBIDO, EM_PREPARO, SAIU_PARA_ENTREGA, ENTREGUE, CANCELADO;

    /** Próximo passo normal do fluxo (cancelamento é tratado à parte). */
    public boolean podeAvancarPara(StatusPedido novo) {
        return switch (this) {
            case RECEBIDO -> novo == EM_PREPARO;
            case EM_PREPARO -> novo == SAIU_PARA_ENTREGA;
            case SAIU_PARA_ENTREGA -> novo == ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
    }

    public boolean podeCancelar(boolean peloRestaurante) {
        return this == RECEBIDO || (peloRestaurante && this == EM_PREPARO);
    }

    public boolean finalizado() { return this == ENTREGUE || this == CANCELADO; }
}
