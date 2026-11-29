package com.agrovalle.service;

import com.agrovalle.dto.response.PaginaRespuesta;
import com.agrovalle.dto.response.PedidoRecibidoRespuesta;
import com.agrovalle.entity.DetalleCompra;
import com.agrovalle.entity.DetalleLote;
import com.agrovalle.entity.Envio;
import com.agrovalle.entity.LoteProduccion;
import com.agrovalle.entity.PedidoAgricultor;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.exception.AgricultorNoEncontradoException;
import com.agrovalle.exception.RolAgricultorInvalidoException;
import com.agrovalle.repository.DetalleLoteRepository;
import com.agrovalle.repository.EnvioRepository;
import com.agrovalle.repository.PedidoAgricultorRepository;
import com.agrovalle.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-19 (T-19.14): "Mis pedidos" del agricultor.
 *
 * El agricultor se identifica por el correo del token, nunca por un parámetro:
 * solo ve los pedidos propios y, dentro de cada uno, únicamente sus productos y
 * los lotes asignados a ellos. Para no hacer una consulta por pedido, los
 * envíos y las asignaciones de lote de toda la página se traen en bloque.
 */
@Service
public class PedidoConsultaService {

  private final UsuarioRepository usuarioRepository;
  private final PedidoAgricultorRepository pedidoAgricultorRepository;
  private final EnvioRepository envioRepository;
  private final DetalleLoteRepository detalleLoteRepository;

  public PedidoConsultaService(
      UsuarioRepository usuarioRepository,
      PedidoAgricultorRepository pedidoAgricultorRepository,
      EnvioRepository envioRepository,
      DetalleLoteRepository detalleLoteRepository) {

    this.usuarioRepository = usuarioRepository;
    this.pedidoAgricultorRepository = pedidoAgricultorRepository;
    this.envioRepository = envioRepository;
    this.detalleLoteRepository = detalleLoteRepository;
  }

  /**
   * @param correoAgricultor correo (subject del token) del agricultor autenticado
   * @param pageable página pedida; el orden (más recientes primero) lo fija el controlador
   */
  @Transactional(readOnly = true)
  public PaginaRespuesta<PedidoRecibidoRespuesta> recibidos(
      String correoAgricultor, Pageable pageable) {

    Usuario agricultor = usuarioRepository.findByCorreo(correoAgricultor)
        .orElseThrow(() -> new AgricultorNoEncontradoException(
            "El usuario autenticado no existe."));

    // El rol se lee de la base de datos, igual que al realizar el pedido.
    if (agricultor.getRol() != TipoUsuario.AGRICULTOR) {
      throw new RolAgricultorInvalidoException(
          "Solo el agricultor puede consultar los pedidos recibidos.");
    }

    Page<PedidoAgricultor> pagina =
        pedidoAgricultorRepository.findByAgricultorId(agricultor.getId(), pageable);

    if (pagina.isEmpty()) {
      return PaginaRespuesta.de(pagina, List.of());
    }

    List<Integer> idsPedido = pagina.getContent().stream()
        .map(PedidoAgricultor::getId)
        .toList();
    Set<Integer> idsOrden = pagina.getContent().stream()
        .map(p -> p.getOrden().getId())
        .collect(Collectors.toSet());

    Map<Integer, String> direcciones = new HashMap<>();
    for (Envio envio : envioRepository.buscarPorPedidos(idsPedido)) {
      direcciones.put(envio.getPedido().getId(), envio.getDireccionEntrega());
    }

    // idOrden -> (idDetalleCompra -> asignaciones), conservando el orden de la consulta
    Map<Integer, Map<Integer, List<DetalleLote>>> asignacionesPorOrden = new HashMap<>();
    for (DetalleLote asignacion : detalleLoteRepository.buscarDeAgricultorEnOrdenes(
        agricultor.getId(), idsOrden)) {
      DetalleCompra detalle = asignacion.getDetalleCompra();
      asignacionesPorOrden
          .computeIfAbsent(detalle.getOrden().getId(), k -> new LinkedHashMap<>())
          .computeIfAbsent(detalle.getId(), k -> new ArrayList<>())
          .add(asignacion);
    }

    List<PedidoRecibidoRespuesta> contenido = pagina.getContent().stream()
        .map(pedido -> aRespuesta(
            pedido,
            direcciones.get(pedido.getId()),
            asignacionesPorOrden.getOrDefault(pedido.getOrden().getId(), Map.of())))
        .toList();

    return PaginaRespuesta.de(pagina, contenido);
  }

  private PedidoRecibidoRespuesta aRespuesta(
      PedidoAgricultor pedido,
      String direccion,
      Map<Integer, List<DetalleLote>> asignacionesPorDetalle) {

    List<PedidoRecibidoRespuesta.Item> items = new ArrayList<>();

    for (List<DetalleLote> asignaciones : asignacionesPorDetalle.values()) {
      DetalleCompra detalle = asignaciones.get(0).getDetalleCompra();

      List<PedidoRecibidoRespuesta.LoteAsignado> lotes = asignaciones.stream()
          .map(a -> {
            LoteProduccion lote = a.getLote();
            return new PedidoRecibidoRespuesta.LoteAsignado(
                lote.getIdLote(),
                lote.getCodigoLote(),
                lote.getUbicacionLote(),
                a.getCantidadAsignada());
          })
          .toList();

      items.add(new PedidoRecibidoRespuesta.Item(
          detalle.getProducto().getIdProducto(),
          detalle.getProducto().getNombre(),
          detalle.getCantidad(),
          detalle.getPrecioUnitario(),
          detalle.getTotal(),
          lotes));
    }

    return new PedidoRecibidoRespuesta(
        pedido.getId(),
        pedido.getOrden().getId(),
        pedido.getFechaCreacion(),
        pedido.getEstadoPedido().name(),
        pedido.getSubtotalPedido(),
        direccion,
        items);
  }
}
