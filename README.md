# Casa Clara

Aplicacion web en Java con Spring Boot para gestionar finanzas personales por usuario.

## Lo que ya hace

- Registro e inicio de sesion
- Datos separados por usuario
- Registro de ingresos y gastos
- Resumen mensual con balance
- Gastos agrupados por categoria
- Historial reciente de movimientos
- Base de datos PostgreSQL

## Requisitos

- Java 21 o superior
- Maven 3.9 o superior
- PostgreSQL 14 o superior
- Git

## Ejecutar en local

Primero crea una base de datos PostgreSQL, por ejemplo `casaclara`.

Variables de entorno recomendadas:

```bash
PGHOST=localhost
PGPORT=5432
PGDATABASE=casaclara
PGUSER=postgres
PGPASSWORD=postgres
```

Luego ejecuta:

```bash
mvn spring-boot:run
```

Luego abre:

- `http://localhost:8080`

## Base de datos

La app usa estas variables de entorno:

- `PGHOST`
- `PGPORT`
- `PGDATABASE`
- `PGUSER`
- `PGPASSWORD`

Si no las defines en local, por defecto intentara conectarse a:

- host: `localhost`
- puerto: `5432`
- base: `casaclara`
- usuario: `postgres`
- password: `postgres`

## Deploy gratis recomendado

- App web: Render Free
- Base de datos: Neon Free

## Paso a paso: GitHub + Neon + Render

### 1. Inicializar Git localmente

```bash
git init
git add .
git commit -m "Primera version de Casa Clara"
```

Si Git te pide identidad:

```bash
git config --global user.name "Tu Nombre"
git config --global user.email "tu-correo@ejemplo.com"
```

### 2. Subir a GitHub

1. Crea un repositorio nuevo en GitHub, por ejemplo `casa-clara`.
2. No agregues README ni `.gitignore` desde GitHub, porque ya existen localmente.
3. Copia la URL del repo.
4. Ejecuta:

```bash
git remote add origin TU_URL_DE_GITHUB
git branch -M main
git push -u origin main
```

Ejemplo de URL:

```bash
https://github.com/tu-usuario/casa-clara.git
```

### 3. Crear PostgreSQL gratis en Neon

1. Entra a `https://neon.com/`.
2. Crea una cuenta.
3. Crea un proyecto nuevo.
4. Crea o usa la base de datos principal.
5. Copia estos datos del panel de Neon:
   - host
   - port
   - database
   - user
   - password

Neon suele mostrar una cadena completa tipo `postgresql://...`, pero para esta app necesitas separarla en esas 5 variables.

### 4. Crear el servicio en Render

1. Entra a `https://render.com/`.
2. Crea cuenta o inicia sesion.
3. Conecta tu cuenta de GitHub.
4. Elige `New` > `Blueprint`.
5. Selecciona tu repositorio `casa-clara`.
6. Render detectara el archivo `render.yaml`.
7. Crea el servicio.

### 5. Configurar variables de entorno en Render

En el servicio web de Render, agrega estas variables en `Environment`:

- `PGHOST`
- `PGPORT`
- `PGDATABASE`
- `PGUSER`
- `PGPASSWORD`

Pon exactamente los valores que te dio Neon.

### 6. Hacer el primer deploy

1. Guarda las variables.
2. Lanza el deploy si Render no lo hace solo.
3. Espera a que termine.
4. Abre la URL `onrender.com` que te da Render.
5. Crea tu usuario y empieza a usarla.

### 7. Actualizar la app despues

Cada vez que cambies algo:

```bash
git add .
git commit -m "Describe tu cambio"
git push
```

Render volvera a desplegar automaticamente.

## Archivos utiles para deploy

- `Dockerfile`: construccion de la app Java para Render
- `render.yaml`: configuracion del servicio en Render
- `.gitignore`: evita subir archivos locales innecesarios

## Estructura principal

- `src/main/java/com/finanzas/app/model`: entidades JPA
- `src/main/java/com/finanzas/app/repository`: acceso a datos
- `src/main/java/com/finanzas/app/service`: reglas del negocio
- `src/main/java/com/finanzas/app/web`: controladores web y sesion
- `src/main/resources/templates`: vistas Thymeleaf
- `src/main/resources/static/css`: estilos