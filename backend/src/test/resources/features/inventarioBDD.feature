# language: es

@HU-13
Característica: Inventario del agricultor
  Como agricultor
  Quiero ver todos los productos que he publicado, con su stock
  Para controlar mi inventario, incluidos los productos agotados

  Antecedentes:
    Dado que existe la categoría de producto "Hortalizas" con identificador 1
    Y que existe la categoría de producto "Frutas" con identificador 2
    Y que el agricultor "Finca El Paraíso" de "Dagua" publica "Tomate chonto" en la categoría 1 con precio 2500 y 500 unidades disponibles
    Y que el agricultor "Finca El Paraíso" de "Dagua" publica "Mango tommy" en la categoría 2 con precio 4000 y 80 unidades disponibles
    Y que el agricultor "Huerta La Esperanza" de "Cali" publica "Papa criolla" en la categoría 1 con precio 3000 y 40 unidades disponibles
    Y que existe un comprador que navega el catálogo

  Escenario: El agricultor ve solo los productos que publicó
    Cuando el agricultor "Finca El Paraíso" consulta su inventario
    Entonces la respuesta del inventario es HTTP 200
    Y la respuesta del inventario no se guarda en caché
    Y el inventario muestra solo "Mango tommy, Tomate chonto"
    Y el inventario muestra "Tomate chonto" con estos datos:
      | categoria          | Hortalizas |
      | precio             | 2500       |
      | unidadMedida       | KILOGRAMO  |
      | cantidadDisponible | 500        |

  Escenario: Un producto agotado sigue en el inventario con cantidad 0
    Dado que el agricultor "Finca El Paraíso" deja el lote de "Tomate chonto" en 0 unidades
    Cuando el agricultor "Finca El Paraíso" consulta su inventario
    Entonces el inventario muestra solo "Mango tommy, Tomate chonto"
    Y el inventario muestra "Tomate chonto" con estos datos:
      | cantidadDisponible | 0 |

  Esquema del escenario: Filtrar el inventario
    Cuando el agricultor "Finca El Paraíso" consulta su inventario con "<parametros>"
    Entonces la respuesta del inventario es HTTP 200
    Y el inventario muestra solo "<productos>"

    Ejemplos:
      | parametros    | productos     |
      | idCategoria=2 | Mango tommy   |
      | idCategoria=1 | Tomate chonto |
      | texto=TOMATE  | Tomate chonto |

  Escenario: Ordenar el inventario por precio de mayor a menor
    Cuando el agricultor "Finca El Paraíso" consulta su inventario con "orden=precio_desc"
    Entonces el inventario muestra los productos en este orden: "Mango tommy, Tomate chonto"

  Escenario: Rechazar el filtro por una categoría que no existe
    Cuando el agricultor "Finca El Paraíso" consulta su inventario con "idCategoria=99"
    Entonces la respuesta del inventario es HTTP 404
    Y la respuesta del inventario informa el error "CATEGORIA_NO_ENCONTRADA"

  Escenario: Rechazar parámetros de consulta inválidos
    Cuando el agricultor "Finca El Paraíso" consulta su inventario con "tamano=51"
    Entonces la respuesta del inventario es HTTP 400
    Y la respuesta del inventario informa el error "VALIDACION_FALLIDA"

  Escenario: Un comprador no tiene inventario
    Cuando el comprador intenta consultar un inventario
    Entonces la respuesta del inventario es HTTP 403
    Y la respuesta del inventario informa el error "ROL_AGRICULTOR_INVALIDO"

  Escenario: Rechazar la consulta sin sesión iniciada
    Cuando un visitante sin sesión consulta el inventario
    Entonces la respuesta del inventario es HTTP 401
