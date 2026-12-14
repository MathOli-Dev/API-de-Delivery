package com.matheus.delivery.cardapio;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemCardapioRepository extends JpaRepository<ItemCardapio, Long> {
    List<ItemCardapio> findByRestauranteIdAndRemovidoFalseOrderById(Long restauranteId);
}
