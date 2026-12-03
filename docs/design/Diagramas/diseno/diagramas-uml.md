# Diagramas AgroValle en Mermaid
## 1. Diagrama de despliegue

```mermaid
flowchart TB
    subgraph CLIENTES["Dispositivos cliente"]
        PC["PC / Laptop"]
        MOVIL["Dispositivo móvil"]
        WIN["Windows OS"]
        CHROME["Chrome / Edge"]
        ANDROID["Android / iOS"]
        BROWSER["Navegador web móvil"]
        PC --> WIN --> CHROME
        MOVIL --> ANDROID --> BROWSER
    end

    subgraph APP["Servidor de aplicaciones"]
        JVM["JVM - Java 17 LTS"]
        JAR["Agrovalle.jar<br/>Spring Boot + Tomcat embebido"]
        JVM --> JAR
    end

    subgraph DB["Servidor de Base de Datos"]
        PG["PostgreSQL 18"]
        DBART["agrovalle_bd"]
        PG --> DBART
    end

    subgraph EXTERNAL["Pasarela de pagos externa"]
        API["API de pagos"]
    end

    CHROME -->|"HTTPS / TCP 8080/433<br/>API REST"| JAR
    BROWSER -->|"HTTPS / TCP 8080/433<br/>API REST"| JAR
    JAR -->|"JDBC / TCP 5432"| DBART
    JAR -->|"API REST / HTTPS"| API
```

## 2. Diagrama entidad-relación (modelo lógico)

```mermaid
erDiagram
    categoria_producto {
        int Id_categoria PK
        varchar nombre
        varchar descripcion
    }
    detalle_compra {
        int Id_detalle_compra PK
        int Id_orden FK
        int Id_producto FK
        numeric cantidad
        numeric precio_unitario
        numeric total
        numeric iva
    }
    detalle_lote {
        int Id_detalle_lote PK
        int Id_detalle_compra FK
        int Id_lote FK
        numeric cantidad_asignada
        timetz fecha_asignacion
    }
    envio {
        int Id_envio PK
        int Id_pedido_agricultor FK
        varchar direccion_entrega
        numeric costo_envio
        varchar numero_guia
        date fecha_envio
    }
    estado_trazabilidad {
        int Id_estado_trazabilidad PK
        int Id_lote FK
        timetz fecha_hora
        varchar estado_lote
        varchar descripcion
    }
    historial_envio {
        int Id_historial_envio PK
        int Id_envio FK
        varchar estado_envio
        timestamptz fecha_hora
        varchar ubicacion
        varchar descripcion
    }
    lote_produccion {
        int Id_lote PK
        varchar codigo_lote
        int Id_producto FK
        date fecha_cosecha
        numeric cantidad_producida
        numeric cantidad_disponible
        varchar ubicacion_lote
    }
    orden_compra {
        int Id_orden PK
        int Id_usuario_comprador FK
        numeric total
        timetz fecha_orden
        numeric subtotal
        numeric iva
    }
    pago {
        int Id_pago PK
        int Id_orden FK,UK
        numeric monto
        varchar metodo_pago
        varchar estado_pago
        timetz fecha_pago
    }
    pedido_agricultor {
        int id_pedido_agricultor PK
        int id_orden FK
        int id_usuario_agricultor FK
        timestamp fecha_creacion
        varchar estado_pedido
        numeric subtotal_pedido
    }
    producto {
        int Id_producto PK
        int Id_categoria FK
        int Id_usuario_agricultor FK
        varchar nombre
        varchar tipo_producto
        varchar unidad_medida
        numeric precio
        varchar imagen
    }
    usuario {
        int Id_usuario PK
        varchar nombre
        varchar ubicacion_valle
        varchar tipo_documento
        varchar documento UK
        varchar telefono
        varchar rol
        varchar correo UK
        varchar contraseña_hash
        date fecha_registro
    }
    carrito {
        int Id_carrito PK
        int Id_usuario_comprador FK,UK
        timestamp fecha_creacion
        timestamp fecha_actualizacion
        bigint version
    }
    detalle_carrito {
        int Id_detalle_carrito PK
        int Id_carrito FK
        int Id_producto FK
        numeric cantidad
        bigint version
    }

    orden_compra ||--|{ detalle_compra : contiene
    producto ||--o{ detalle_compra : aparece_en
    detalle_compra ||--o{ detalle_lote : asigna
    lote_produccion ||--o{ detalle_lote : abastece
    pedido_agricultor ||--o| envio : genera
    lote_produccion ||--o{ estado_trazabilidad : registra
    envio ||--o{ historial_envio : tiene
    producto ||--o{ lote_produccion : produce
    usuario ||--o{ orden_compra : realiza
    orden_compra ||--o| pago : registra
    orden_compra ||--o{ pedido_agricultor : agrupa
    usuario ||--o{ pedido_agricultor : atiende
    categoria_producto ||--o{ producto : clasifica
    usuario ||--o{ producto : publica
    usuario ||--o| carrito : posee
    carrito ||--o{ detalle_carrito : contiene
    producto ||--o{ detalle_carrito : incluido_en
```

## 3. Diagrama de secuencia — Agricultor

```mermaid
sequenceDiagram
    autonumber
    actor Agricultor
    participant UI as Interfaz Agricultor
    participant Auth as Gestión de Autenticación
    participant DB as Base de Datos
    participant Prod as Gestión de Productos

    rect rgb(245,245,245)
        Note over Agricultor,DB: Autenticación
        Agricultor->>UI: Iniciar sesión (usuario, contraseña)
        UI->>Auth: Validar credenciales(usuario, contraseña)
        Auth->>DB: Consultar usuario(usuario, contraseña)
        DB-->>Auth: Resultado de la consulta
        alt Usuario registrado
            Auth-->>UI: Acceso permitido
        else Usuario no registrado
            Auth-->>UI: Acceso denegado
            UI-->>Agricultor: Mostrar mensaje: Usuario no registrado
        end
    end

    rect rgb(245,245,245)
        Note over Agricultor,DB: Publicar producto
        Agricultor->>UI: Ingresar datos del producto(datosProducto)
        UI->>Prod: Registrar producto(datosProducto)
        Prod->>DB: Guardar producto(datosProducto)
        DB-->>Prod: Datos guardados
        Prod-->>UI: Producto guardado exitosamente
        UI-->>Agricultor: Producto publicado exitosamente
    end
```

## 4. Diagrama de secuencia — Comprador

```mermaid
sequenceDiagram
    autonumber
    actor Comprador
    participant UI as Interfaz Comprador
    participant Auth as Gestión de Autenticación
    participant DB as Base de Datos
    participant Prod as Gestión de Productos
    participant Compra as Gestión de compras/pedidos

    rect rgb(245,245,245)
        Note over Comprador,DB: Autenticación
        Comprador->>UI: Iniciar sesión (usuario, contraseña)
        UI->>Auth: Validar credenciales(usuario, contraseña)
        Auth->>DB: Consultar usuario(usuario, contraseña)
        DB-->>Auth: Resultado de la consulta
        alt Usuario registrado
            Auth-->>UI: Acceso permitido
        else Usuario no registrado
            Auth-->>UI: Acceso denegado
            UI-->>Comprador: Mostrar mensaje: Usuario no registrado
        end
    end

    rect rgb(245,245,245)
        Note over Comprador,Compra: Comprar producto
        Comprador->>UI: Agregar al carrito(producto, cantidad)
        UI->>Compra: Registrar compra(producto, cantidad)
        Compra->>DB: Guardar pedido(producto, cantidad)
        DB-->>Compra: Pedido guardado
        Compra-->>UI: Compra registrada exitosamente
        UI-->>Comprador: Compra realizada exitosamente
    end
```

## 5. Diagrama de componentes

```mermaid
flowchart TB
    subgraph SISTEMA["AgroValle"]
        direction TB
        AUTH["Componente: Autenticación y usuarios"]
        PROD["Componente: Productos y catálogo"]
        PED["Componente: Pedidos"]
        PAG["Componente: Pagos"]
        DB[("Base de datos AgroValle<br/>PostgreSQL")]
        LOGIN["Interfaz del Login"]
        NAV["Interfaz de navegación"]
    end

    API["API externa de pagos"]

    PAG --> API
    PAG --> DB
    PED --> PROD
    PED --> DB
    AUTH --> DB
    PROD --> DB
    LOGIN -.->|"Requiere interfaz"| AUTH
    AUTH -.->|"Proporciona interfaz"| LOGIN
    PROD --> NAV
    NAV --> PROD
    PED -->|"Interacción con pedidos"| NAV
```

## 6. Modelo entidad-relación conceptual

```mermaid
erDiagram
    USUARIO {
        int id_usuario PK
        string nombre
        string documento
        string tipo_documento
        string rol
        string telefono
        string correo
        string contraseña_hash
        string ubicacion_valle
        date fecha_registro
    }
    ORDEN_COMPRA {
        int id_orden PK
        int id_usuario_comprador FK
        datetime fecha_orden
        decimal subtotal
        decimal iva
        decimal total
    }
    DETALLE_COMPRA {
        int id_detalle_compra PK
        int id_orden FK
        int id_producto FK
        decimal cantidad
        decimal precio_unitario
        decimal total
    }
    PRODUCTO {
        int id_producto PK
        int id_categoria FK
        int id_usuario_agricultor FK
        string nombre
        string tipo_producto
        string unidad_medida
        decimal precio
        string imagen
    }
    CATEGORIA_PRODUCTO {
        int id_categoria PK
        string nombre
        string descripcion
    }
    PAGO {
        int id_pago PK
        int id_orden FK
        decimal monto
        string metodo_pago
        string estado_pago
        datetime fecha_pago
    }
    PEDIDO_AGRICULTOR {
        int id_pedido_agricultor PK
        int id_orden FK
        int id_usuario_agricultor FK
        datetime fecha_creacion
        string estado_pedido
        decimal subtotal_pedido
    }
    ENVIO {
        int id_envio PK
        int id_pedido_agricultor FK
        string direccion_entrega
        decimal costo_envio
        string numero_guia
        date fecha_envio
    }
    LOTE_PRODUCCION {
        int id_lote PK
        string codigo_lote
        int id_producto FK
        date fecha_cosecha
        decimal cantidad_producida
        decimal cantidad_disponible
        string ubicacion_lote
    }
    ESTADO_TRAZABILIDAD {
        int id_estado_trazabilidad PK
        int id_lote FK
        datetime fecha_hora
        string estado_lote
        string descripcion
    }
    HISTORIAL_ENVIO {
        int id_historial_envio PK
        int id_envio FK
        string estado_envio
        datetime fecha_hora
        string ubicacion
        string descripcion
    }
    DETALLE_LOTE {
        int id_detalle_lote PK
        int id_detalle_compra FK
        int id_lote FK
        decimal cantidad_asignada
        datetime fecha_asignacion
    }
    CARRITO {
        int id_carrito PK
        int id_usuario_comprador FK
        datetime fecha_creacion
        datetime fecha_actualizacion
        int version
    }
    DETALLE_CARRITO {
        int id_detalle_carrito PK
        int id_carrito FK
        int id_producto FK
        decimal cantidad
        int version
    }

    USUARIO ||--o{ ORDEN_COMPRA : realiza
    ORDEN_COMPRA ||--|{ DETALLE_COMPRA : contiene
    PRODUCTO ||--o{ DETALLE_COMPRA : corresponde_a
    USUARIO ||--o{ PRODUCTO : publica
    CATEGORIA_PRODUCTO ||--o{ PRODUCTO : clasifica
    ORDEN_COMPRA ||--o| PAGO : tiene
    ORDEN_COMPRA ||--o{ PEDIDO_AGRICULTOR : agrupa
    USUARIO ||--o{ PEDIDO_AGRICULTOR : atiende
    PEDIDO_AGRICULTOR ||--o| ENVIO : genera
    PRODUCTO ||--o{ LOTE_PRODUCCION : produce
    LOTE_PRODUCCION ||--o{ ESTADO_TRAZABILIDAD : registra
    ENVIO ||--o{ HISTORIAL_ENVIO : registra
    DETALLE_COMPRA ||--o{ DETALLE_LOTE : asigna
    LOTE_PRODUCCION ||--o{ DETALLE_LOTE : abastece
    USUARIO ||--o| CARRITO : posee
    CARRITO ||--o{ DETALLE_CARRITO : contiene
    PRODUCTO ||--o{ DETALLE_CARRITO : incluido
```

