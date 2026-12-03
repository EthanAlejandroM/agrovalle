# AgroValle Connect

## Descripción
Aplicación web empresarial (desarrollada en Java 17 / Spring Boot) que busca transformar la cadena de suministro agroalimentaria regional al eliminar la intermediación innecesaria.

## 📌 Visión del Producto
**AgroValle Connect**. Su propósito es conectar de forma directa la oferta agrícola de las fincas del Valle del Cauca con la demanda comercial urbana de municipios como Cali o sus alrededores, garantizando un comercio más justo, eficiente y transparente para productores y compradores. Todo mediante una plataforma que es accesible y fácil de manejar para los usuarios, destacando las diferentes formas de ventas agrícolas tradicionales, compartiendo además calidad y experiencias tanto con clientes como vendedores.

---

##  Integrantes
- Ethan Alejandro Mezu Quizaboni
- Julián David Peña Chocue
- Bairon Palacios Urrutia
- Nicolle Mera Gomez

---

## Estrategia de Ramificación (Git Flow)

Git Flow es una estrategia muy sencilla, clara y ordenada para equipos que especialmente se encuentran en etapa de aprendizaje. Además, trabajar con el flujo de control de versiones estructurado facilita la gestión de funcionalidades nuevas, correcciones y versiones que se encuentren en producción. También ayuda a mantener una comunicación constante con el equipo sobre cada cambio que se vaya realizando, reduciendo así la probabilidad de errores en la rama `main`.

**Guía rápida de ramas:**

- `main`: Contiene únicamente código estable y listo para producción.
- `develop`: Rama principal de integración donde se consolidan todas las nuevas funcionalidades antes de su liberación.
- `feature/*`: Ramas derivadas de `develop` para desarrollar una Historia de Usuario o tarea específica. Se recomienda utilizar nombres descriptivos.
- `hotfix/*` / `bugfix/*`: Ramas dedicadas a la corrección rápida de errores en producción o en etapas de integración.

>[!IMPORTANT]
> - No trabajaremos directamente sobre `main` ni `develop`.
> - Para cada tarea o Historia de Usuario creamos una rama `feature/*`. Evitar crear ramas demasiado generales.
> - Los mensajes de commit se escribirán en inglés siguiendo Conventional Commits.
> - Los nombres de las ramas pueden utilizar español e inglés, siempre que sean descriptivos y consistentes.
> - Luego de trabajar en las ramas creadas, hacemos un Pull Request hacia `develop`.
> - Cualquier duda, contactarse con un integrante de equipo antes de hacer algún cambio.
---

### Diagrama del Flujo de Ramas (Mermaid)

```mermaid

gitGraph
    commit id: "Initial project"

    branch develop
    checkout develop
    commit id: "Initialize develop"

    %% Desarrollo de una Historia de Usuario
    branch feature/HU-01
    checkout feature/HU-01
    commit id: "Implement HU-01"
    commit id: "Add HU-01 tests"

    checkout develop
    merge feature/HU-01

    %% Corrección durante integración
    branch bugfix/HU-01
    checkout bugfix/HU-01
    commit id: "Fix HU-01 validation"

    checkout develop
    merge bugfix/HU-01

    %% Preparación de una versión
    branch release/v1.0.0
    checkout release/v1.0.0
    commit id: "Prepare release"

    %% Liberación a producción
    checkout main
    merge release/v1.0.0 tag: "v1.0.0"

    %% Sincronización de develop
    checkout develop
    merge release/v1.0.0

    %% Corrección urgente en producción
    checkout main
    branch hotfix/v1.0.1
    checkout hotfix/v1.0.1
    commit id: "Fix production issue"

    checkout main
    merge hotfix/v1.0.1 tag: "v1.0.1"

    checkout develop
    merge hotfix/v1.0.1
```

---
## Estructura del repositorio

```text
agrovalle/
├── backend/            # API Spring Boot (Java 17)
│   ├── src/            # código (main) y pruebas (test)
│   ├── pom.xml
│   ├── checkstyle.xml
│   └── mvnw, mvnw.cmd  # Maven Wrapper: no hace falta instalar Maven
├── frontend/           # interfaz web
├── docs/               # backlog, sprints, diseño, pruebas y scripts SQL
├── .github/workflows/  # CI (ci.yml) y CD a staging (cd-staging.yml)
├── .husky/             # hooks de Git (commitlint y pruebas antes del commit)
├── Dockerfile          # imagen del backend; se queda en la raíz porque Render construye desde aquí
└── package.json        # solo Husky y commitlint (por eso node_modules está en la raíz)
```

### Ejecutar el backend

Todos los comandos de Maven se ejecutan **dentro de `backend/`**:

```powershell
cd backend
.\mvnw.cmd spring-boot:run     # PowerShell (o: mvn spring-boot:run)
.\mvnw.cmd verify              # pruebas + cobertura JaCoCo
.\mvnw.cmd checkstyle:check    # reglas de estilo
```

En Git Bash, macOS o Linux se usa `./mvnw` en lugar de `.\mvnw.cmd`. La primera vez el wrapper descarga la versión de Maven definida en `backend/.mvn/wrapper/maven-wrapper.properties`.

---
## Configuración de la base de datos

El proyecto utiliza PostgreSQL y requiere configurar las siguientes variables de entorno:

```bash
export DB_USERNAME=postgres
export DB_PASSWORD='TU_CONTRASEÑA_DE_POSTGRES'
```
**Nota:** No se debe subir la contraseña real al repositorio. Cada desarrollador debe configurar sus propias variables de entorno localmente.

## Variables de entorno para desarrollo local

Para ejecutar la aplicación en su computador, cada desarrollador debe definir estas variables:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/agrovalle'
export DB_USERNAME=postgres
export DB_PASSWORD='TU_CONTRASEÑA_DE_POSTGRES'
export JWT_SECRET="$(openssl rand -base64 32)"
```

`JWT_SECRET` debe ser un texto en Base64 de al menos 32 bytes. Genere uno propio y no reutilice el de staging.

### Imágenes de productos (Supabase Storage)

Las imágenes de los productos se suben con `POST /api/v1/productos/imagenes` (`multipart/form-data`, campo `imagen`, JPG, PNG o WEBP de máximo 5 MB) a un bucket **público** de Supabase Storage. La base de datos solo guarda la URL pública en `producto.imagen`.

| Variable | Descripción |
|---|---|
| `SUPABASE_URL` | URL del proyecto de Supabase, por ejemplo `https://xxxx.supabase.co` |
| `SUPABASE_SERVICE_KEY` | Clave secreta (`sb_secret_...`) o `service_role` del proyecto. **Nunca** en GitHub ni en el repositorio |
| `SUPABASE_BUCKET` | Nombre del bucket público (por defecto `productos`) |

Cada entorno usa su propio proyecto y bucket: staging y producción no comparten imágenes. Las variables se configuran en el servicio del backend en Render. Si faltan, el backend **arranca igual** y solo la subida de imágenes responde `503 ALMACENAMIENTO_NO_DISPONIBLE`. Para probar en local se pueden usar las del proyecto de staging.

---

## Despliegue continuo (CD)

Cada vez que se hace merge a `develop`, GitHub Actions ejecuta las pruebas y, si pasan, despliega la aplicación al entorno de staging. Con cada merge a `main` (o un tag `v*`) hace lo mismo en producción.

| Entorno | Rama | Aplicación | Base de datos |
|---|---|---|---|
| Pruebas (CI) | cualquier rama | no se despliega | H2 en memoria |
| **Staging** | `develop` | Render: https://agrovalle-staging.onrender.com | PostgreSQL en Supabase (proyecto de pruebas) |
| **Producción** | `main` | Render: backend https://agrovalle-pzz2.onrender.com y frontend https://frontend-k7yf.onrender.com | PostgreSQL en Supabase (proyecto de producción) |

### Producción

El workflow `.github/workflows/cd.yml` corre las pruebas y Checkstyle, llama a los Deploy Hooks de Render del backend (Docker) y del frontend (sitio estático) y hace una prueba de humo: el frontend debe responder 200 y `POST /api/v1/auth/login` con un usuario inexistente debe responder 401. Las credenciales de la base de datos y el `JWT_SECRET` de producción están **solo** en las variables de entorno del servicio de Render, no en GitHub.

| Secreto (GitHub) | Descripción |
|---|---|
| `RENDER_PROD_DEPLOY_HOOK` | Deploy Hook del backend de producción |
| `RENDER_FRONTEND_DEPLOY_HOOK` | Deploy Hook del frontend de producción |
| `PROD_API_URL` | URL del backend de producción |
| `PROD_FRONTEND_URL` | URL del frontend de producción |

### Staging

### Flujo

1. Se hace merge de un Pull Request a `develop`.
2. El workflow `.github/workflows/cd-staging.yml` corre las pruebas y Checkstyle.
3. Empaqueta la app y la arranca contra la base de datos de staging (prueba de humo: `POST /api/v1/auth/login` con un usuario inexistente debe responder 401).
4. Si todo pasó, llama al Deploy Hook de Render, que construye la imagen con el `Dockerfile` y publica la nueva versión.

El Auto-Deploy de Render está **desactivado** a propósito: solo se despliega cuando el pipeline lo ordena.

### Secretos de GitHub Actions

Están configurados en **Settings → Secrets and variables → Actions**. Los colaboradores **no** necesitan crearlos y no pueden ver sus valores.

| Secreto | Descripción |
|---|---|
| `STAGING_DB_URL` | URL JDBC del Session pooler de Supabase |
| `STAGING_DB_USERNAME` | Usuario de la base de datos de staging |
| `STAGING_DB_PASSWORD` | Contraseña de la base de datos de staging |
| `STAGING_JWT_SECRET` | Clave Base64 para firmar los tokens JWT |
| `RENDER_STAGING_DEPLOY_HOOK` | URL que ordena el despliegue en Render |

> [!IMPORTANT]
> - Nunca suban contraseñas, URLs con credenciales ni claves al repositorio.
> - Si un secreto debe cambiar, avisen al administrador del repositorio.
> - No compartan las credenciales de Supabase ni de Render por chat.

### Base de datos de staging

El esquema se gestiona con **Flyway**. Las migraciones están en `backend/src/main/resources/db/migration/`:

| Migración | Contenido |
| :--- | :--- |
| `V1__esquema_inicial.sql` | Las 14 tablas (antes `schema.sql`) |
| `V2__categorias_iniciales.sql` | Las 7 categorías de producto, con los ids que usa el frontend |

El backend aplica las migraciones pendientes al arrancar, así que cada despliegue deja la base de datos al día. Una base vacía (producción) ejecuta todas. Una base que ya tenía las tablas sin historial de Flyway (local y staging) se marca como versión 1 la primera vez (`spring.flyway.baseline-on-migrate`) y solo recibe las siguientes.

> [!IMPORTANT]
> Para cambiar el esquema se crea un archivo nuevo (`V3__descripcion.sql`, `V4__...`). Nunca se edita una migración que ya se aplicó: Flyway detecta el cambio y el backend no arranca. Las pruebas usan H2 con el esquema de Hibernate y no ejecutan las migraciones.

### Notas

- **Staging usa el plan gratuito de Render:** tras 15 minutos sin tráfico el servicio se duerme y la primera petición puede tardar cerca de un minuto.
- **Supabase pausa los proyectos gratuitos** tras una semana sin actividad. Si el despliegue falla por conexión rechazada, hay que reactivarlo desde el panel.
- Para ejecutar el workflow a mano: **Actions → CD Staging → Run workflow**.
