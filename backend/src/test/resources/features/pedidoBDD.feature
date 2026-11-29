# language: es

@HU-19
Característica: Realizar pedido desde el carrito
  Como comprador
  Quiero confirmar mi pedido desde el carrito de compras
  Para seleccionar la dirección y finalizar la solicitud con el agricultor

  Antecedentes:
    Dado que existe la categoría de producto "Hortalizas"
    Y que existe el agricultor "Finca El Paraíso" con el producto "Tomate chonto" a 2500 pesos y 100 unidades disponibles
    Y que existe el comprador "Comprador Uno" con sesión iniciada

  # ------------------------------------------------------------------
  # Pedido exitoso
  # ------------------------------------------------------------------

  Escenario: Realizar un pedido registra la orden, reserva el stock y vacía el carrito
    Dado que "Comprador Uno" tiene en su carrito 30 unidades de "Tomate chonto"
    Cuando "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Entonces la respuesta del pedido es HTTP 201
    Y la orden tiene un pedido en estado "PENDIENTE" para el agricultor "Finca El Paraíso"
    Y el total de la orden es 75000 pesos
    Y el stock del producto "Tomate chonto" es de 70 unidades
    Y el producto "Tomate chonto" tiene 30 unidades reservadas en lotes
    Y el envío del pedido guarda la dirección "Calle 5 # 10-20, Cali"
    Y el carrito de "Comprador Uno" queda vacío

  Escenario: Comprar todo el stock agota el lote y deja trazabilidad
    Dado que "Comprador Uno" tiene en su carrito 100 unidades de "Tomate chonto"
    Cuando "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Entonces la respuesta del pedido es HTTP 201
    Y el stock del producto "Tomate chonto" es de 0 unidades
    Y el estado de trazabilidad del producto "Tomate chonto" es "AGOTADO"

  Escenario: Un pedido con productos de dos agricultores genera un pedido por agricultor
    Dado que existe el agricultor "Finca La Esperanza" con el producto "Cebolla larga" a 1800 pesos y 50 unidades disponibles
    Y que "Comprador Uno" tiene en su carrito 10 unidades de "Tomate chonto"
    Y que "Comprador Uno" tiene en su carrito 5 unidades de "Cebolla larga"
    Cuando "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Entonces la respuesta del pedido es HTTP 201
    Y la orden tiene un pedido en estado "PENDIENTE" para el agricultor "Finca El Paraíso"
    Y la orden tiene un pedido en estado "PENDIENTE" para el agricultor "Finca La Esperanza"
    Y el total de la orden es 34000 pesos

  # ------------------------------------------------------------------
  # Rechazos
  # ------------------------------------------------------------------

  Escenario: Rechazar el pedido si el comprador no tiene carrito
    Cuando "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Entonces la respuesta del pedido es HTTP 400
    Y la respuesta del pedido informa el error "CARRITO_VACIO"
    Y el total de órdenes registradas es 0

  Escenario: Un doble clic genera un solo pedido y la segunda confirmación ve el carrito vacío
    Dado que "Comprador Uno" tiene en su carrito 30 unidades de "Tomate chonto"
    Cuando "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Y "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Entonces la respuesta del pedido es HTTP 400
    Y la respuesta del pedido informa el error "CARRITO_VACIO"
    Y el total de órdenes registradas es 1
    Y el stock del producto "Tomate chonto" es de 70 unidades

  Escenario: Rechazar el pedido cuando otro comprador se llevó el stock
    Dado que existe el comprador "Comprador Dos" con sesión iniciada
    Y que "Comprador Uno" tiene en su carrito 60 unidades de "Tomate chonto"
    Y que "Comprador Dos" tiene en su carrito 60 unidades de "Tomate chonto"
    Cuando "Comprador Uno" realiza el pedido con la dirección "Calle 1 # 1-1, Cali"
    Y "Comprador Dos" realiza el pedido con la dirección "Calle 2 # 2-2, Cali"
    Entonces la respuesta del pedido es HTTP 409
    Y la respuesta del pedido informa el error "STOCK_INSUFICIENTE"
    Y el stock del producto "Tomate chonto" es de 40 unidades
    Y el carrito de "Comprador Dos" conserva 60 unidades de "Tomate chonto"
    Y el total de órdenes registradas es 1

  Escenario: Rechazar el pedido con la dirección en blanco
    Dado que "Comprador Uno" tiene en su carrito 30 unidades de "Tomate chonto"
    Cuando "Comprador Uno" realiza el pedido con la dirección "   "
    Entonces la respuesta del pedido es HTTP 400
    Y la respuesta del pedido informa el error "VALIDACION_FALLIDA"
    Y el carrito de "Comprador Uno" conserva 30 unidades de "Tomate chonto"
    Y el stock del producto "Tomate chonto" es de 100 unidades

  Escenario: Un agricultor no puede realizar pedidos
    Cuando el agricultor "Finca El Paraíso" intenta realizar un pedido con la dirección "Calle 5 # 10-20, Cali"
    Entonces la respuesta del pedido es HTTP 403
    Y la respuesta del pedido informa el error "ROL_COMPRADOR_INVALIDO"
    Y el total de órdenes registradas es 0

  Escenario: Rechazar el pedido sin sesión iniciada
    Cuando un visitante sin sesión intenta realizar un pedido con la dirección "Calle 5 # 10-20, Cali"
    Entonces la respuesta del pedido es HTTP 401

  # ------------------------------------------------------------------
  # Del pedido PENDIENTE al pago (HU-07 llama a confirmarPago / liberarReserva)
  # ------------------------------------------------------------------

  Escenario: Confirmar el pago pasa el pedido a PAGADO y deja el descuento de stock definitivo
    Dado que "Comprador Uno" tiene en su carrito 30 unidades de "Tomate chonto"
    Y que "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Cuando se aprueba el pago de la orden por su monto total
    Entonces la orden tiene un pedido en estado "PAGADO" para el agricultor "Finca El Paraíso"
    Y el stock del producto "Tomate chonto" es de 70 unidades

  Escenario: Un pago rechazado cancela el pedido y devuelve el stock a los lotes
    Dado que "Comprador Uno" tiene en su carrito 30 unidades de "Tomate chonto"
    Y que "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Cuando se rechaza el pago de la orden
    Entonces la orden tiene un pedido en estado "CANCELADO" para el agricultor "Finca El Paraíso"
    Y el stock del producto "Tomate chonto" es de 100 unidades

  Escenario: Cancelar una orden que agotó el lote vuelve el lote a DISPONIBLE
    Dado que "Comprador Uno" tiene en su carrito 100 unidades de "Tomate chonto"
    Y que "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Cuando se rechaza el pago de la orden
    Entonces el stock del producto "Tomate chonto" es de 100 unidades
    Y el estado de trazabilidad del producto "Tomate chonto" es "DISPONIBLE"

  # ------------------------------------------------------------------
  # "Mis pedidos" del agricultor
  # ------------------------------------------------------------------

  Escenario: El agricultor ve su pedido con el lote del que sale la mercancía
    Dado que "Comprador Uno" tiene en su carrito 30 unidades de "Tomate chonto"
    Y que "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Cuando "Finca El Paraíso" consulta sus pedidos recibidos
    Entonces la respuesta del pedido es HTTP 200
    Y la lista de pedidos recibidos tiene 1 pedido
    Y el pedido recibido está en estado "PENDIENTE"
    Y el pedido recibido muestra 30 unidades de "Tomate chonto" asignadas a un lote con código y ubicación

  Escenario: Cada agricultor ve únicamente sus propios productos
    Dado que existe el agricultor "Finca La Esperanza" con el producto "Cebolla larga" a 1800 pesos y 50 unidades disponibles
    Y que "Comprador Uno" tiene en su carrito 10 unidades de "Tomate chonto"
    Y que "Comprador Uno" tiene en su carrito 5 unidades de "Cebolla larga"
    Y que "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Cuando "Finca La Esperanza" consulta sus pedidos recibidos
    Entonces la respuesta del pedido es HTTP 200
    Y la lista de pedidos recibidos tiene 1 pedido
    Y el pedido recibido incluye 1 producto
    Y el pedido recibido muestra 5 unidades de "Cebolla larga" asignadas a un lote con código y ubicación

  Escenario: Un agricultor sin pedidos ve la lista vacía
    Dado que existe el agricultor "Finca La Esperanza" con el producto "Cebolla larga" a 1800 pesos y 50 unidades disponibles
    Y que "Comprador Uno" tiene en su carrito 10 unidades de "Tomate chonto"
    Y que "Comprador Uno" realiza el pedido con la dirección "Calle 5 # 10-20, Cali"
    Cuando "Finca La Esperanza" consulta sus pedidos recibidos
    Entonces la respuesta del pedido es HTTP 200
    Y la lista de pedidos recibidos tiene 0 pedidos

  Escenario: Un comprador no puede consultar los pedidos recibidos
    Cuando "Comprador Uno" consulta sus pedidos recibidos
    Entonces la respuesta del pedido es HTTP 403
    Y la respuesta del pedido informa el error "ROL_AGRICULTOR_INVALIDO"
