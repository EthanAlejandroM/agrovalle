# language: es

@HU-18
Característica: Gestión del carrito de compras
  Como comprador
  Quiero modificar las cantidades y quitar productos de mi carrito
  Para ver siempre el subtotal, el IVA y el total actualizados antes de realizar el pedido

  # Estado inicial de todos los escenarios:
  #   Tomate chonto: 2 x 2000 = 4000
  #   Cebolla larga: 3 x  500 = 1500
  #   Subtotal 5500, IVA 0, total 5500
  Antecedentes:
    Dado que existe la categoría de producto "Hortalizas"
    Y que existe un agricultor que publica productos
    Y que existe un comprador con sesión iniciada
    Y que el agricultor tiene publicado el producto "Tomate chonto" con precio 2000 por kilogramo y stock de 50
    Y que el agricultor tiene publicado el producto "Cebolla larga" con precio 500 por kilogramo y stock de 30
    Y que el comprador tiene en su carrito el producto "Tomate chonto" con cantidad 2
    Y que el comprador tiene en su carrito el producto "Cebolla larga" con cantidad 3

  # ------------------------------------------------------------------
  # Modificar la cantidad de un producto
  # ------------------------------------------------------------------

  Escenario: Aumentar la cantidad de un producto del carrito
    Cuando el cliente modifica la cantidad de "Tomate chonto" a 5
    Entonces la API del carrito responde con estado HTTP 200
    Y la línea de "Tomate chonto" queda con cantidad 5 y subtotal 10000
    Y el subtotal del carrito es 11500
    Y al consultar de nuevo el carrito, "Tomate chonto" tiene cantidad 5

  Escenario: Reducir la cantidad de un producto del carrito
    Cuando el cliente modifica la cantidad de "Cebolla larga" a 1
    Entonces la API del carrito responde con estado HTTP 200
    Y la línea de "Cebolla larga" queda con cantidad 1 y subtotal 500
    Y el subtotal del carrito es 4500
    Y al consultar de nuevo el carrito, "Cebolla larga" tiene cantidad 1

  Escenario: Modificar la cantidad hasta el máximo del stock disponible
    Cuando el cliente modifica la cantidad de "Tomate chonto" a 50
    Entonces la API del carrito responde con estado HTTP 200
    Y la línea de "Tomate chonto" queda con cantidad 50 y subtotal 100000
    Y el subtotal del carrito es 101500

  Escenario: Rechazar una cantidad mayor que el stock disponible
    Cuando el cliente modifica la cantidad de "Tomate chonto" a 51
    Entonces la API del carrito responde con estado HTTP 409
    Y la API del carrito informa el código de error "STOCK_INSUFICIENTE"
    Y el carrito del comprador queda sin cambios

  Esquema del escenario: Rechazar una cantidad cero o negativa
    Cuando el cliente modifica la cantidad de "Tomate chonto" a <cantidad>
    Entonces la API del carrito responde con estado HTTP 400
    Y la API del carrito informa el código de error "VALIDACION_FALLIDA"
    Y el carrito del comprador queda sin cambios

    Ejemplos:
      | cantidad |
      | 0        |
      | -1       |

  Escenario: Rechazar la modificación de un producto que no está en el carrito
    Dado que el agricultor tiene publicado el producto "Maíz dulce" con precio 389 por kilogramo y stock de 20
    Cuando el cliente modifica la cantidad de "Maíz dulce" a 3
    Entonces la API del carrito responde con estado HTTP 404
    Y la API del carrito informa el código de error "ITEM_CARRITO_NO_ENCONTRADO"
    Y el carrito del comprador queda sin cambios

  Escenario: Rechazar la modificación sin sesión iniciada
    Dado que el cliente envía las peticiones del carrito sin sesión iniciada
    Cuando el cliente modifica la cantidad de "Tomate chonto" a 5
    Entonces la API del carrito responde con estado HTTP 401
    Y el carrito del comprador queda sin cambios

  Escenario: Rechazar la modificación hecha por un agricultor
    Dado que el cliente envía las peticiones del carrito con la sesión del agricultor
    Cuando el cliente modifica la cantidad de "Tomate chonto" a 5
    Entonces la API del carrito responde con estado HTTP 403
    Y la API del carrito informa el código de error "ROL_COMPRADOR_INVALIDO"
    Y el carrito del comprador queda sin cambios

  # ------------------------------------------------------------------
  # Eliminar productos del carrito
  # ------------------------------------------------------------------

  Escenario: Eliminar un producto del carrito
    Cuando el cliente elimina "Tomate chonto" del carrito
    Entonces la API del carrito responde con estado HTTP 200
    Y el carrito ya no contiene "Tomate chonto"
    Y el carrito tiene 1 producto
    Y el subtotal del carrito es 1500
    Y el total del carrito es 1500
    Y al consultar de nuevo el carrito, "Cebolla larga" tiene cantidad 3
    Y el producto "Tomate chonto" sigue publicado en el catálogo

  Escenario: Eliminar uno por uno todos los productos deja el carrito en cero
    Cuando el cliente elimina "Tomate chonto" del carrito
    Y el cliente elimina "Cebolla larga" del carrito
    Entonces la API del carrito responde con estado HTTP 200
    Y el carrito tiene 0 productos
    Y el subtotal del carrito es 0
    Y el IVA del carrito es 0
    Y el total del carrito es 0

  Escenario: Rechazar la eliminación de un producto que no está en el carrito
    Dado que el agricultor tiene publicado el producto "Maíz dulce" con precio 389 por kilogramo y stock de 20
    Cuando el cliente elimina "Maíz dulce" del carrito
    Entonces la API del carrito responde con estado HTTP 404
    Y la API del carrito informa el código de error "ITEM_CARRITO_NO_ENCONTRADO"
    Y el carrito del comprador queda sin cambios

  Escenario: Eliminar dos veces el mismo producto
    Cuando el cliente elimina "Tomate chonto" del carrito
    Y el cliente elimina "Tomate chonto" del carrito
    Entonces la API del carrito responde con estado HTTP 404
    Y la API del carrito informa el código de error "ITEM_CARRITO_NO_ENCONTRADO"
    Y al consultar de nuevo el carrito, "Cebolla larga" tiene cantidad 3

  Escenario: Vaciar el carrito
    Cuando el cliente vacía el carrito
    Entonces la API del carrito responde con estado HTTP 200
    Y el carrito tiene 0 productos
    Y el subtotal del carrito es 0
    Y el total del carrito es 0

  Escenario: Rechazar la eliminación con un token JWT inválido
    Dado que el cliente envía las peticiones del carrito con un token JWT inválido
    Cuando el cliente elimina "Tomate chonto" del carrito
    Entonces la API del carrito responde con estado HTTP 401
    Y el carrito del comprador queda sin cambios

  # ------------------------------------------------------------------
  # Recalcular subtotal, IVA y total
  # ------------------------------------------------------------------

  Esquema del escenario: El subtotal se recalcula al modificar la cantidad
    Cuando el cliente modifica la cantidad de "<producto>" a <cantidad>
    Entonces la API del carrito responde con estado HTTP 200
    Y la línea de "<producto>" queda con cantidad <cantidad> y subtotal <subtotalLinea>
    Y el subtotal del carrito es <subtotalCarrito>
    Y el IVA del carrito es 0
    Y el total del carrito es <subtotalCarrito>

    Ejemplos:
      | producto      | cantidad | subtotalLinea | subtotalCarrito |
      | Tomate chonto | 1        | 2000          | 3500            |
      | Tomate chonto | 10       | 20000         | 21500           |
      | Cebolla larga | 6        | 3000          | 7000            |
      | Cebolla larga | 1        | 500           | 4500            |

  Escenario: El subtotal se recalcula al eliminar un producto
    Cuando el cliente elimina "Cebolla larga" del carrito
    Entonces la API del carrito responde con estado HTTP 200
    Y el subtotal del carrito es 4000
    Y el total del carrito es 4000

  Escenario: El IVA del 5 % se recalcula solo para los productos de la categoría 7
    Dado que existe la categoría de producto "Procesados" con identificador 7
    Y que el agricultor tiene publicado el producto "Panela" de la categoría 7 con precio 4000 por kilogramo y stock de 20
    Y que el comprador tiene en su carrito el producto "Panela" con cantidad 2
    Cuando el cliente modifica la cantidad de "Panela" a 3
    Entonces la API del carrito responde con estado HTTP 200
    Y la línea de "Panela" queda con cantidad 3 y subtotal 12000
    Y la línea de "Panela" tiene IVA 600
    Y la línea de "Tomate chonto" tiene IVA 0
    Y el subtotal del carrito es 17500
    Y el IVA del carrito es 600
    Y el total del carrito es 18100

  Escenario: Eliminar el producto con IVA quita el IVA del total
    Dado que existe la categoría de producto "Procesados" con identificador 7
    Y que el agricultor tiene publicado el producto "Panela" de la categoría 7 con precio 4000 por kilogramo y stock de 20
    Y que el comprador tiene en su carrito el producto "Panela" con cantidad 2
    Cuando el cliente elimina "Panela" del carrito
    Entonces la API del carrito responde con estado HTTP 200
    Y el carrito ya no contiene "Panela"
    Y el subtotal del carrito es 5500
    Y el IVA del carrito es 0
    Y el total del carrito es 5500
