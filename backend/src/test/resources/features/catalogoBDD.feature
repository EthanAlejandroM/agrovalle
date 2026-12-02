# language: es

@HU-20
Característica: Visualizar catálogo de productos
  Como usuario (comprador o agricultor)
  Quiero visualizar el catálogo general de productos agrícolas disponibles
  Para conocer la oferta activa en la plataforma

  Antecedentes:
    Dado que existe la categoría de producto "Hortalizas" con identificador 1
    Y que existe la categoría de producto "Frutas" con identificador 2
    Y que el agricultor "Finca El Paraíso" de "Dagua" publica "Tomate chonto" en la categoría 1 con precio 2500 y 500 unidades disponibles
    Y que el agricultor "Huerta La Esperanza" de "Cali" publica "Mango tommy" en la categoría 2 con precio 4000 y 80 unidades disponibles
    Y que existe un comprador que navega el catálogo

  # ------------------------------------------------------------------
  # Escenario principal de la HU
  # ------------------------------------------------------------------

  Escenario: El comprador ve el listado de productos con stock y sus datos
    Cuando el comprador consulta el catálogo
    Entonces la respuesta del catálogo es HTTP 200
    Y la respuesta del catálogo no se guarda en caché
    Y el catálogo muestra 2 productos
    Y el catálogo muestra "Tomate chonto" con estos datos:
      | categoria          | Hortalizas       |
      | precio             | 2500             |
      | unidadMedida       | KILOGRAMO        |
      | municipio          | Dagua            |
      | cantidadDisponible | 500              |
      | nombreAgricultor   | Finca El Paraíso |
    Y ningún producto del catálogo expone datos sensibles del agricultor
    Y el catálogo permite comprar

  Escenario: El agricultor ve el catálogo de todos los agricultores pero no puede comprar
    Cuando el agricultor "Finca El Paraíso" consulta el catálogo
    Entonces la respuesta del catálogo es HTTP 200
    Y el catálogo muestra 2 productos
    Y el catálogo muestra "Mango tommy" con estos datos:
      | nombreAgricultor | Huerta La Esperanza |
    Y el catálogo no permite comprar

  Escenario: El agricultor que intenta agregar un producto al carrito es rechazado
    Cuando el agricultor "Finca El Paraíso" intenta agregar "Mango tommy" al carrito
    Entonces la respuesta del catálogo es HTTP 403
    Y la respuesta del catálogo informa el error "ROL_COMPRADOR_INVALIDO"

  # ------------------------------------------------------------------
  # Frescura del stock (HU-13)
  # ------------------------------------------------------------------

  Escenario: El comprador ve la cantidad que el agricultor acaba de actualizar
    Dado que el agricultor "Finca El Paraíso" deja el lote de "Tomate chonto" en 120 unidades
    Cuando el comprador consulta el catálogo
    Entonces el catálogo muestra "Tomate chonto" con estos datos:
      | cantidadDisponible | 120 |

  Escenario: Un producto agotado desaparece del catálogo
    Dado que el agricultor "Finca El Paraíso" deja el lote de "Tomate chonto" en 0 unidades
    Cuando el comprador consulta el catálogo
    Entonces el catálogo muestra 1 producto
    Y el catálogo no muestra "Tomate chonto"

  Escenario: Un producto reabastecido vuelve a aparecer en el catálogo
    Dado que el agricultor "Finca El Paraíso" deja el lote de "Tomate chonto" en 0 unidades
    Y que el agricultor "Finca El Paraíso" deja el lote de "Tomate chonto" en 75 unidades
    Cuando el comprador consulta el catálogo
    Entonces el catálogo muestra "Tomate chonto" con estos datos:
      | cantidadDisponible | 75 |

  # ------------------------------------------------------------------
  # Filtros, orden y paginación
  # ------------------------------------------------------------------

  Esquema del escenario: Filtrar el catálogo
    Cuando el comprador consulta el catálogo con "<parametros>"
    Entonces la respuesta del catálogo es HTTP 200
    Y el catálogo muestra solo "<productos>"

    Ejemplos:
      | parametros       | productos     |
      | idCategoria=2    | Mango tommy   |
      | municipio=dagua  | Tomate chonto |
      | texto=TOMATE     | Tomate chonto |
      | texto=  mango    | Mango tommy   |
      | texto=tom        | Mango tommy, Tomate chonto |

  Escenario: Los comodines de búsqueda se toman como texto
    Cuando el comprador consulta el catálogo con "texto=%"
    Entonces la respuesta del catálogo es HTTP 200
    Y el catálogo muestra 0 productos

  Escenario: Si ningún producto coincide el catálogo llega vacío
    Cuando el comprador consulta el catálogo con "texto=aguacate"
    Entonces la respuesta del catálogo es HTTP 200
    Y el catálogo muestra 0 productos

  Escenario: Ordenar el catálogo por precio de mayor a menor
    Cuando el comprador consulta el catálogo con "orden=precio_desc"
    Entonces el catálogo muestra los productos en este orden: "Mango tommy, Tomate chonto"

  Escenario: Paginar el catálogo
    Cuando el comprador consulta el catálogo con "tamano=1&pagina=1"
    Entonces el catálogo muestra los productos en este orden: "Tomate chonto"
    Y el catálogo informa 2 productos en total repartidos en 2 páginas

  # ------------------------------------------------------------------
  # Rechazos
  # ------------------------------------------------------------------

  Esquema del escenario: Rechazar parámetros de consulta inválidos
    Cuando el comprador consulta el catálogo con "<parametros>"
    Entonces la respuesta del catálogo es HTTP 400
    Y la respuesta del catálogo informa el error "VALIDACION_FALLIDA"

    Ejemplos:
      | parametros         |
      | pagina=-1          |
      | tamano=0           |
      | tamano=51          |
      | orden=documento    |
      | pagina=uno         |

  Escenario: Rechazar el filtro por una categoría que no existe
    Cuando el comprador consulta el catálogo con "idCategoria=99"
    Entonces la respuesta del catálogo es HTTP 404
    Y la respuesta del catálogo informa el error "CATEGORIA_NO_ENCONTRADA"

  Escenario: Rechazar la consulta sin sesión iniciada
    Cuando un visitante sin sesión consulta el catálogo
    Entonces la respuesta del catálogo es HTTP 401

  Escenario: Rechazar la consulta con un token JWT inválido
    Cuando se consulta el catálogo con un token JWT inválido
    Entonces la respuesta del catálogo es HTTP 401

  # ------------------------------------------------------------------
  # Detalle de un producto (vista al hacer clic en una tarjeta)
  # ------------------------------------------------------------------

  Escenario: El comprador abre el detalle de un producto
    Cuando el comprador abre el detalle de "Tomate chonto"
    Entonces la respuesta del catálogo es HTTP 200
    Y la respuesta del catálogo no se guarda en caché
    Y el detalle muestra estos datos:
      | nombre             | Tomate chonto    |
      | tipoProducto       | Agrícola         |
      | categoria          | Hortalizas       |
      | precio             | 2500             |
      | unidadMedida       | KILOGRAMO        |
      | municipio          | Dagua            |
      | cantidadDisponible | 500              |
      | nombreAgricultor   | Finca El Paraíso |
      | puedeComprar       | true             |
    Y el detalle no expone datos sensibles del agricultor

  Escenario: El agricultor abre el detalle del producto de otro agricultor pero no puede comprar
    Cuando el agricultor "Finca El Paraíso" abre el detalle de "Mango tommy"
    Entonces la respuesta del catálogo es HTTP 200
    Y el detalle muestra estos datos:
      | nombreAgricultor | Huerta La Esperanza |
      | puedeComprar     | false               |

  Escenario: El detalle muestra la cantidad que el agricultor acaba de actualizar
    Dado que el agricultor "Finca El Paraíso" deja el lote de "Tomate chonto" en 120 unidades
    Cuando el comprador abre el detalle de "Tomate chonto"
    Entonces el detalle muestra estos datos:
      | cantidadDisponible | 120 |

  Escenario: El detalle de un producto agotado ya no está disponible
    Dado que el agricultor "Finca El Paraíso" deja el lote de "Tomate chonto" en 0 unidades
    Cuando el comprador abre el detalle de "Tomate chonto"
    Entonces la respuesta del catálogo es HTTP 404
    Y la respuesta del catálogo informa el error "PRODUCTO_NO_ENCONTRADO"

  Esquema del escenario: Rechazar el detalle de un producto inexistente o con id inválido
    Cuando el comprador abre el detalle del producto con id "<id>"
    Entonces la respuesta del catálogo es HTTP <codigo>
    Y la respuesta del catálogo informa el error "<error>"

    Ejemplos:
      | id     | codigo | error                  |
      | 999999 | 404    | PRODUCTO_NO_ENCONTRADO |
      | 0      | 404    | PRODUCTO_NO_ENCONTRADO |
      | abc    | 400    | PARAMETRO_INVALIDO     |

  Escenario: Rechazar el detalle sin sesión iniciada
    Cuando un visitante sin sesión abre el detalle de "Tomate chonto"
    Entonces la respuesta del catálogo es HTTP 401
