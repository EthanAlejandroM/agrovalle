package com.agrovalle.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.agrovalle.config.TestSecurityConfig;
import com.agrovalle.entity.Usuario;
import com.agrovalle.enums.TipoUsuario;
import com.agrovalle.repository.UsuarioRepository;

/**
 * Pruebas de integración de HU-11 (Registro de Compradores).
 * Recorre Controller -> Service -> Repository -> base de datos H2.
 *
 * Las verificaciones se hacen por documento para que los registros que
 * puedan existir por otros tests no alteren los resultados de esta clase.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc
@Transactional
@DisplayName("HU-11: Registro de Compradores (BDD de integración)")
class RegistroCompradorTDDTest {

  private static final String URL = "/api/v1/auth/register";

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private UsuarioRepository usuarioRepository;

  private static String solicitud(String nombre, String documento, String rol) {
    return """
        {
          "nombre": "%s",
          "ubicacionValle": "Cali",
          "tipoDocumento": "CC",
          "documento": "%s",
          "telefono": "3001234567",
          "correo": "usuario%s@agrovalle.test",
          "contrasena": "AgroValle123!",
          "rol": "%s"
        }
        """.formatted(nombre, documento, documento, rol);
  }

  /**
   * Devuelve únicamente los usuarios asociados al documento de este escenario.
   * Evita depender del total de registros que haya en la base de datos de pruebas.
   */
  private List<Usuario> usuariosConDocumento(String documento) {
    return usuarioRepository.findAll().stream()
        .filter(usuario -> documento.equals(usuario.getDocumento()))
        .toList();
  }

  @Test
  @DisplayName("Escenario 1: registro válido responde 201 y persiste el comprador")
  void registroValidoDebePersistirComprador() throws Exception {
    String documento = "5550001112";

    // Given: el documento no está registrado.
    assertFalse(usuarioRepository.existsByDocumento(documento));

    // When: envía los datos con rol COMPRADOR.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Restaurante El Trapiche", documento, "COMPRADOR")))
        // Then: responde 201 Created con el id y el rol.
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNumber())
        .andExpect(jsonPath("$.rol").value("COMPRADOR"));

    // And: se persiste exactamente el comprador de este escenario.
    List<Usuario> usuarios = usuariosConDocumento(documento);
    assertEquals(1, usuarios.size());

    Usuario guardado = usuarios.get(0);
    assertEquals("Restaurante El Trapiche", guardado.getNombre());
    assertEquals("Cali", guardado.getUbicacionValle());
    assertEquals(documento, guardado.getDocumento());
    assertEquals(TipoUsuario.COMPRADOR, guardado.getRol());
    assertEquals(LocalDate.now(), guardado.getFechaRegistro());
  }

  @Test
  @DisplayName("Escenario 2: documento duplicado responde 409 y no crea otro registro")
  void documentoDuplicadoNoDebeCrearSegundoRegistro() throws Exception {
    String documento = "5550002223";

    // Given: existe un comprador con ese documento.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Tienda La Esquina", documento, "COMPRADOR")))
        .andExpect(status().isCreated());

    // When: otra persona intenta usar el mismo documento.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Otra Persona", documento, "COMPRADOR")))
        // Then: responde 409 Conflict.
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.codigo").value("DOCUMENTO_DUPLICADO"));

    // And: continúa existiendo un único registro para ese documento.
    List<Usuario> usuarios = usuariosConDocumento(documento);
    assertEquals(1, usuarios.size());
    assertEquals("Tienda La Esquina", usuarios.get(0).getNombre());
  }

  @Test
  @DisplayName("Escenario 3: documento inválido responde 400 y no lo persiste")
  void documentoInvalidoNoDebePersistir() throws Exception {
    String documentoInvalido = "555-000";

    // When: envía un documento con formato inválido.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Nicolle", documentoInvalido, "COMPRADOR")))
        // Then: responde 400 e identifica el campo documento.
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"))
        .andExpect(jsonPath("$.errores[?(@.campo == 'documento')]").isNotEmpty());

    // And: verifica específicamente que el documento inválido no se guardó.
    assertFalse(usuarioRepository.existsByDocumento(documentoInvalido));
    assertTrue(usuariosConDocumento(documentoInvalido).isEmpty());
  }

  @Test
  @DisplayName("Escenario 4: ambos roles se registran desde el mismo endpoint")
  void ambosRolesSeRegistranDesdeElMismoEndpoint() throws Exception {
    String documentoAgricultor = "7770001";
    String documentoComprador = "7770002";

    // When: se registra un AGRICULTOR.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Finca Dagua", documentoAgricultor, "AGRICULTOR")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.rol").value("AGRICULTOR"));

    // And: se registra un COMPRADOR.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Restaurante Cali", documentoComprador, "COMPRADOR")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.rol").value("COMPRADOR"));

    // Then: ambos documentos tienen exactamente un usuario con el rol correcto.
    List<Usuario> agricultores = usuariosConDocumento(documentoAgricultor);
    List<Usuario> compradores = usuariosConDocumento(documentoComprador);

    assertEquals(1, agricultores.size());
    assertEquals(TipoUsuario.AGRICULTOR, agricultores.get(0).getRol());

    assertEquals(1, compradores.size());
    assertEquals(TipoUsuario.COMPRADOR, compradores.get(0).getRol());
  }

  @Test
  @DisplayName("Escenario 5: un documento de agricultor no puede registrarse como comprador")
  void documentoDeAgricultorNoPuedeRegistrarseComoComprador() throws Exception {
    String documento = "8880001";

    // Given: existe un agricultor con ese documento.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Finca Dagua", documento, "AGRICULTOR")))
        .andExpect(status().isCreated());

    // When: intenta registrarse con el mismo documento como COMPRADOR.
    mockMvc.perform(post(URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(solicitud("Finca Dagua", documento, "COMPRADOR")))
        // Then: responde 409 porque el documento ya pertenece a un usuario.
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.codigo").value("DOCUMENTO_DUPLICADO"));

    // And: el usuario original conserva su rol de AGRICULTOR.
    List<Usuario> usuarios = usuariosConDocumento(documento);
    assertEquals(1, usuarios.size());
    assertEquals(TipoUsuario.AGRICULTOR, usuarios.get(0).getRol());
  }
}
