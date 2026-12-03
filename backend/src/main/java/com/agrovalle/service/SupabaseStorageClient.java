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
 * Sube archivos a un bucket público de Supabase Storage usando su API REST
 * (T-02.15), sin dependencias nuevas.
 *
 * <p>Las credenciales vienen de las variables de entorno {@code SUPABASE_URL},
 * {@code SUPABASE_SERVICE_KEY} y {@code SUPABASE_BUCKET} (solo en Render, nunca
 * en el repositorio). Si faltan, la aplicación arranca igual y solo la subida
 * responde {@code 503}: así este cambio no puede tumbar producción.
 */
@Component
public class SupabaseStorageClient {

  private static final Logger LOG = LoggerFactory.getLogger(SupabaseStorageClient.class);

  private static final Duration TIEMPO_CONEXION = Duration.ofSeconds(5);
  private static final Duration TIEMPO_RESPUESTA = Duration.ofSeconds(30);

  /** Las imágenes tienen nombre único (UUID): el navegador puede guardarlas un año. */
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

  /** Permite a las pruebas usar un {@link RestClient} simulado. */
  SupabaseStorageClient(RestClient restClient, String url, String claveServicio, String bucket) {
    this.restClient = restClient;
    this.url = normalizarUrl(limpiar(url));
    this.claveServicio = limpiar(claveServicio);
    this.bucket = limpiar(bucket);
    informarConfiguracion();
  }

  /** Indica si están las tres variables necesarias para subir archivos. */
  public boolean estaConfigurado() {
    return !url.isEmpty() && !claveServicio.isEmpty() && !bucket.isEmpty();
  }

  /**
   * Sube un archivo al bucket y devuelve su URL pública.
   *
   * @param rutaObjeto    ruta dentro del bucket (la genera el backend)
   * @param contenido     bytes del archivo
   * @param tipoContenido tipo MIME del archivo
   * @throws AlmacenamientoNoDisponibleException si falta configuración o
   *                                             Storage no acepta el archivo
   */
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
      // Se registra el código y el cuerpo de Storage, nunca la clave.
      LOG.error("Supabase Storage rechazó la imagen {}: {} {}",
          rutaObjeto, ex.getStatusCode().value(), ex.getResponseBodyAsString());
      throw new AlmacenamientoNoDisponibleException(MENSAJE_NO_DISPONIBLE, ex);
    } catch (RestClientException ex) {
      LOG.error("No fue posible conectar con Supabase Storage: {}", ex.getMessage());
      throw new AlmacenamientoNoDisponibleException(MENSAJE_NO_DISPONIBLE, ex);
    }

    return url + "/storage/v1/object/public/" + bucket + "/" + rutaObjeto;
  }

  /**
   * La clave va siempre en {@code apikey}. Las claves heredadas
   * ({@code service_role}) son un JWT y además van en {@code Authorization};
   * las claves secretas nuevas ({@code sb_secret_...}) no son un JWT y Supabase
   * las rechaza en ese encabezado.
   */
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

  /**
   * Deja en el log, al arrancar, si la subida de imágenes va a funcionar. Así
   * en Render se ve de inmediato qué variable falta, sin esperar a que alguien
   * suba una imagen. Nunca se escribe la clave.
   */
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

  /**
   * Deja solo {@code https://<ref>.supabase.co}. Si se pegó la URL de la API de
   * datos ({@code .../rest/v1/}) u otra ruta, se descarta, porque Storage
   * responde en la raíz del proyecto. Una URL sin {@code http(s)://} se toma
   * como no configurada.
   */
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
