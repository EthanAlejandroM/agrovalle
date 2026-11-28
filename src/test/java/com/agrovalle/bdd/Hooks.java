package com.agrovalle.bdd;

import com.agrovalle.repository.CarritoRepository;
import com.agrovalle.repository.CategoriaProductoRepository;
import com.agrovalle.repository.DetalleCompraRepository;
import com.agrovalle.repository.DetalleLoteRepository;
import com.agrovalle.repository.EnvioRepository;
import com.agrovalle.repository.EstadoTrazabilidadRepository;
import com.agrovalle.repository.LoteProduccionRepository;
import com.agrovalle.repository.OrdenCompraRepository;
import com.agrovalle.repository.PedidoAgricultorRepository;
import com.agrovalle.repository.ProductoRepository;
import com.agrovalle.repository.UsuarioRepository;
import io.cucumber.java.Before;
import org.springframework.beans.factory.annotation.Autowired;


public class Hooks {

  @Autowired
  private UsuarioRepository usuarioRepository;

  @Autowired
  private DetalleLoteRepository detalleLoteRepository;

  @Autowired
  private EnvioRepository envioRepository;

  @Autowired
  private PedidoAgricultorRepository pedidoAgricultorRepository;

  @Autowired
  private DetalleCompraRepository detalleCompraRepository;

  @Autowired
  private OrdenCompraRepository ordenCompraRepository;

  @Autowired
  private CarritoRepository carritoRepository;

  @Autowired
  private CategoriaProductoRepository categoriaProductoRepository;

  @Autowired
  private ProductoRepository productoRepository;

  @Autowired
  private LoteProduccionRepository loteProduccionRepository;

  @Autowired
  private EstadoTrazabilidadRepository estadoTrazabilidadRepository;

  @Before
  public void limpiarBaseDeDatos() {
  
    detalleLoteRepository.deleteAll();
    envioRepository.deleteAll();
    pedidoAgricultorRepository.deleteAll();
    detalleCompraRepository.deleteAll();
    ordenCompraRepository.deleteAll();
    carritoRepository.deleteAll();
    estadoTrazabilidadRepository.deleteAll();
    loteProduccionRepository.deleteAll();
    productoRepository.deleteAll();
    categoriaProductoRepository.deleteAll();
    usuarioRepository.deleteAll();
  }
}
