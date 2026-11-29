package com.agrovalle.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Un pedido tal como lo ve el agricultor en "Mis pedidos": solo sus productos,
 * con los lotes de los que sale la mercancía para que pueda alistarla.
 * {@code subtotal} es el subtotal del pedido (sin IVA ni envío).
 */
public record PedidoRecibidoRespuesta(
    Integer idPedido,
    Integer idOrden,
    LocalDateTime fechaCreacion,
    String estado,
    BigDecimal subtotal,
    String direccionEntrega,
    List<Item> items) {

  public record Item(
      Integer idProducto,
      String nombreProducto,
      BigDecimal cantidad,
      BigDecimal precioUnitario,
      BigDecimal total,
      List<LoteAsignado> lotes) {

  }

  public record LoteAsignado(
      Integer idLote,
      String codigoLote,
      String ubicacionLote,
      BigDecimal cantidad) {

  }
}
