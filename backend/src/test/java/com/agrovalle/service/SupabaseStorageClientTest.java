package com.agrovalle.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.agrovalle.exception.AlmacenamientoNoDisponibleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@DisplayName("SupabaseStorageClient - subida a Supabase Storage")
class SupabaseStorageClientTest {

  private static final String URL_SUPABASE = "https://proyecto.supabase.co";
  private static final String RUTA = "7/imagen.jpg";
  private static final String URL_SUBIDA =
      URL_SUPABASE + "/storage/v1/object/productos/" + RUTA;
  private static final byte[] CONTENIDO = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

  private RestClient.Builder builder;
  private MockRestServiceServer servidor;

  @BeforeEach
  void preparar() {
    builder = RestClient.builder();
    servidor = MockRestServiceServer.bindTo(builder).build();
  }

  private SupabaseStorageClient cliente(String url, String clave, String bucket) {
    return new SupabaseStorageClient(builder.build(), url, clave, bucket);
  }

  @Test
  @DisplayName("Clave secreta nueva: la envía en apikey, sin Authorization, y devuelve la URL pública")
  void subeConClaveSecreta() {
    servidor.expect(requestTo(URL_SUBIDA))
        .andExpect(method(HttpMethod.POST))
        .andExpect(header("apikey", "sb_secret_abc"))
        .andExpect(headerDoesNotExist(HttpHeaders.AUTHORIZATION))
        .andExpect(header("x-upsert", "false"))
        .andExpect(header(HttpHeaders.CONTENT_TYPE, "image/jpeg"))
        .andExpect(content().bytes(CONTENIDO))
        .andRespond(withSuccess("{\"Key\":\"productos/7/imagen.jpg\"}", MediaType.APPLICATION_JSON));

    // La barra final de la URL configurada no duplica la "/".
    String url = cliente(URL_SUPABASE + "/", "sb_secret_abc", "productos")
        .subir(RUTA, CONTENIDO, "image/jpeg");

    assertEquals(URL_SUPABASE + "/storage/v1/object/public/productos/" + RUTA, url);
    servidor.verify();
  }

  @Test
  @DisplayName("Clave heredada (JWT service_role): también va en Authorization Bearer")
  void subeConClaveHeredada() {
    servidor.expect(requestTo(URL_SUBIDA))
        .andExpect(header("apikey", "eyJclave"))
        .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer eyJclave"))
        .andRespond(withSuccess());

    cliente(URL_SUPABASE, "eyJclave", "productos").subir(RUTA, CONTENIDO, "image/jpeg");

    servidor.verify();
  }

  @Test
  @DisplayName("Storage responde con error: 503 ALMACENAMIENTO_NO_DISPONIBLE")
  void errorDeStorage() {
    servidor.expect(requestTo(URL_SUBIDA)).andRespond(withServerError());

    SupabaseStorageClient cliente = cliente(URL_SUPABASE, "sb_secret_abc", "productos");

    assertThrows(AlmacenamientoNoDisponibleException.class,
        () -> cliente.subir(RUTA, CONTENIDO, "image/jpeg"));
  }

  @Test
  @DisplayName("Bucket inexistente o clave sin permisos: 503 y no queda URL")
  void bucketInexistente() {
    servidor.expect(requestTo(URL_SUBIDA))
        .andRespond(withStatus(HttpStatus.BAD_REQUEST)
            .body("{\"error\":\"Bucket not found\"}")
            .contentType(MediaType.APPLICATION_JSON));

    SupabaseStorageClient cliente = cliente(URL_SUPABASE, "sb_secret_abc", "productos");

    assertThrows(AlmacenamientoNoDisponibleException.class,
        () -> cliente.subir(RUTA, CONTENIDO, "image/jpeg"));
  }

  @Test
  @DisplayName("Sin variables configuradas: no está configurado y no llama a Storage")
  void sinConfiguracion() {
    SupabaseStorageClient cliente = cliente("", null, "productos");

    assertFalse(cliente.estaConfigurado());
    assertThrows(AlmacenamientoNoDisponibleException.class,
        () -> cliente.subir(RUTA, CONTENIDO, "image/jpeg"));
    servidor.verify();
  }

  @Test
  @DisplayName("Con las tres variables está configurado")
  void configurado() {
    assertTrue(cliente(URL_SUPABASE, " sb_secret_abc ", "productos").estaConfigurado());
  }

  @Test
  @DisplayName("URL de la API de datos (/rest/v1/): se usa solo la raíz del proyecto")
  void urlConRestV1() {
    servidor.expect(requestTo(URL_SUBIDA)).andRespond(withSuccess());

    String url = cliente(URL_SUPABASE + "/rest/v1/", "sb_secret_abc", "productos")
        .subir(RUTA, CONTENIDO, "image/jpeg");

    assertEquals(URL_SUPABASE + "/storage/v1/object/public/productos/" + RUTA, url);
    servidor.verify();
  }

  @Test
  @DisplayName("URL sin https:// o mal escrita: se toma como no configurada")
  void urlInvalida() {
    assertFalse(cliente("proyecto.supabase.co", "sb_secret_abc", "productos").estaConfigurado());
    assertFalse(cliente("https://", "sb_secret_abc", "productos").estaConfigurado());
    assertFalse(cliente("https://pro yecto.supabase.co", "sb_secret_abc", "productos")
        .estaConfigurado());
  }

  @Test
  @ExtendWith(OutputCaptureExtension.class)
  @DisplayName("Al arrancar sin variables avisa en el log cuáles faltan, sin mostrar la clave")
  void avisoAlArrancar(CapturedOutput salida) {
    cliente("", "sb_secret_no_debe_verse", "productos");

    assertTrue(salida.getOut().contains("falta SUPABASE_URL"), salida.getOut());
    assertFalse(salida.getOut().contains("sb_secret_no_debe_verse"));
  }

  @Test
  @ExtendWith(OutputCaptureExtension.class)
  @DisplayName("Con la URL corregida avisa la ruta descartada y confirma la configuración")
  void avisoUrlCorregida(CapturedOutput salida) {
    cliente(URL_SUPABASE + "/rest/v1/", "sb_secret_no_debe_verse", "productos");

    assertTrue(salida.getOut().contains("incluye la ruta '/rest/v1/'"), salida.getOut());
    assertTrue(salida.getOut().contains("Supabase Storage configurado: " + URL_SUPABASE));
    assertFalse(salida.getOut().contains("sb_secret_no_debe_verse"));
  }
}
