package com.matheus.delivery.pedido;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findTop50ByClienteIdOrderByIdDesc(Long clienteId);
    List<Pedido> findTop50ByRestauranteIdOrderByIdDesc(Long restauranteId);

    @Query("select p.status from Pedido p where p.id = :id")
    StatusPedido findStatus(@Param("id") Long id);
}
