package com.agrovalle.service;

import com.agrovalle.exception.AlmacenamientoNoDisponibleException;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Sube archivos a un bucket público de Supabase Storage por su API REST. Sin las variables
 * SUPABASE_* la aplicación arranca igual y solo la subida responde 503.
 */
@Component
public class SupabaseStorageClient {

  private static final Logger LOG = LoggerFactory.getLogger(SupabaseStorageClient.class);

  private static final Duration TIEMPO_CONEXION = Duration.ofSeconds(5);
  private static final Duration TIEMPO_RESPUESTA = Duration.ofSeconds(30);

  /** Nombres únicos (UUID): el navegador puede guardar la imagen un año. */
  private static final String CACHE_IMAGENES = "max-age=31536000";

  private static final String MENSAJE_NO_DISPONIBLE =
      "El almacenamiento de imágenes no está disponible. Intente de nuevo más tarde.";

  private final RestClient restClient;
  private final String url;
  private final String claveServicio;
  private final String bucket;

  @Autowired
  public SupabaseStorageClient(
      @Value("${agrovalle.almacenamiento.url:}") String url,
      @Value("${agrovalle.almacenamiento.clave-servicio:}") String claveServicio,
      @Value("${agrovalle.almacenamiento.bucket:productos}") String bucket) {
    this(RestClient.builder().requestFactory(fabricaConTiempos()).build(),
        url, claveServicio, bucket);
  }

  SupabaseStorageClient(RestClient restClient, String url, String claveServicio, String bucket) {
    this.restClient = restClient;
    this.url = normalizarUrl(limpiar(url));
    this.claveServicio = limpiar(claveServicio);
    this.bucket = limpiar(bucket);
    informarConfiguracion();
  }

  public boolean estaConfigurado() {
    return !url.isEmpty() && !claveServicio.isEmpty() && !bucket.isEmpty();
  }

  /** Sube el archivo y devuelve su URL pública. */
  public String subir(String rutaObjeto, byte[] contenido, String tipoContenido) {
    if (!estaConfigurado()) {
      throw new AlmacenamientoNoDisponibleException(MENSAJE_NO_DISPONIBLE);
    }

    try {
      restClient.post()
          .uri(URI.create(url + "/storage/v1/object/" + bucket + "/" + rutaObjeto))
          .headers(this::agregarCredenciales)
          .header("x-upsert", "false")
          .header(HttpHeaders.CACHE_CONTROL, CACHE_IMAGENES)
          .contentType(MediaType.parseMediaType(tipoContenido))
          .body(contenido)
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientResponseException ex) {
      // Nunca se registra la clave.
      LOG.error("Supabase Storage rechazó la imagen {}: {} {}",
          rutaObjeto, ex.getStatusCode().value(), ex.getResponseBodyAsString());
      throw new AlmacenamientoNoDisponibleException(MENSAJE_NO_DISPONIBLE, ex);
    } catch (RestClientException ex) {
      LOG.error("No fue posible conectar con Supabase Storage: {}", ex.getMessage());
      throw new AlmacenamientoNoDisponibleException(MENSAJE_NO_DISPONIBLE, ex);
    }

    return url + "/storage/v1/object/public/" + bucket + "/" + rutaObjeto;
  }

  /** Las claves secretas nuevas (sb_secret_) no son JWT y Supabase las rechaza en Authorization. */
  private void agregarCredenciales(HttpHeaders encabezados) {
    encabezados.set("apikey", claveServicio);
    if (claveServicio.startsWith("eyJ")) {
      encabezados.setBearerAuth(claveServicio);
    }
  }

  private static SimpleClientHttpRequestFactory fabricaConTiempos() {
    SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
    fabrica.setConnectTimeout(TIEMPO_CONEXION);
    fabrica.setReadTimeout(TIEMPO_RESPUESTA);
    return fabrica;
  }

  /** Indica en el log, al arrancar, si Storage quedó configurado o qué variable falta. */
  private void informarConfiguracion() {
    if (estaConfigurado()) {
      LOG.info("Supabase Storage configurado: {} (bucket '{}').", url, bucket);
      return;
    }
    List<String> faltantes = new ArrayList<>();
    if (url.isEmpty()) {
      faltantes.add("SUPABASE_URL");
    }
    if (claveServicio.isEmpty()) {
      faltantes.add("SUPABASE_SERVICE_KEY");
    }
    if (bucket.isEmpty()) {
      faltantes.add("SUPABASE_BUCKET");
    }
    LOG.warn("Supabase Storage no está configurado (falta {}): la subida de imágenes "
        + "responderá 503 ALMACENAMIENTO_NO_DISPONIBLE.", String.join(", ", faltantes));
  }

  /** Deja solo la raíz del proyecto (por ejemplo, sin /rest/v1/); sin http(s) se ignora. */
  private static String normalizarUrl(String valor) {
    if (valor.isEmpty()) {
      return valor;
    }
    URI uri;
    try {
      uri = URI.create(valor);
    } catch (IllegalArgumentException ex) {
      LOG.warn("SUPABASE_URL no es una URL válida; se ignora.");
      return "";
    }
    String esquema = uri.getScheme();
    boolean esHttp = "https".equalsIgnoreCase(esquema) || "http".equalsIgnoreCase(esquema);
    if (!esHttp || uri.getHost() == null) {
      LOG.warn("SUPABASE_URL debe tener la forma https://<ref>.supabase.co; se ignora.");
      return "";
    }

    String raiz = esquema.toLowerCase() + "://" + uri.getHost()
        + (uri.getPort() == -1 ? "" : ":" + uri.getPort());
    String ruta = uri.getRawPath();
    if (ruta != null && !ruta.isEmpty() && !"/".equals(ruta)) {
      LOG.warn("SUPABASE_URL incluye la ruta '{}'; se usa solo {}.", ruta, raiz);
    }
    return raiz;
  }

  private static String limpiar(String valor) {
    return valor == null ? "" : valor.trim();
  }
}
