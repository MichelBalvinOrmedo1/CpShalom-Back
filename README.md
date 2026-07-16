# CpShalom — Sistema de Gestión de Consultorio Psicológico

Backend REST desarrollado en Spring Boot para la gestión integral de un consultorio psicológico: pacientes, citas, historias clínicas, atenciones, pagos y reportes.

## Tecnologías

| Capa | Tecnología |
|------|-----------|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.3.6 |
| Seguridad | Spring Security + JWT (jjwt 0.11.5) |
| Base de datos | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Email | Spring Mail (Gmail SMTP) |
| PDF | OpenPDF 1.3.30 |
| Build | Maven |

## Requisitos Previos

- Docker y Docker Compose
- Cuenta Gmail con contraseña de aplicación (para recordatorios)

## Configuración

### 1. Configurar variables de entorno

Crear el archivo `.env` en la raíz del proyecto:

```env
# Base de datos PostgreSQL
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/CpShalom
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

# JWT
JWT_SECRET=EKYiK8NqbjuWrrdLDVhEvEuG7zllT4B3IfYiqNy4IRxFje8EbFyB2d9AOIMDYeqM

# Correo (recordatorios automáticos)
SPRING_MAIL_HOST=smtp.gmail.com
SPRING_MAIL_PORT=587
SPRING_MAIL_USERNAME=tu_correo@gmail.com
SPRING_MAIL_PASSWORD=tu_app_password_de_gmail
```

> **Nota**: `SPRING_MAIL_PASSWORD` debe ser una *contraseña de aplicación* de Google. Generarla en: Cuenta Google → Seguridad → Verificación en dos pasos → Contraseñas de aplicaciones.

### 2. Ejecutar con Docker Compose

```bash
docker compose up --build
```

Esto levanta dos servicios:

| Servicio | Descripción |
|----------|-------------|
| `db` | PostgreSQL 16, expuesto en `localhost:5432` |
| `app` | Backend Spring Boot, expuesto en `localhost:8080` |

El servidor arranca en `http://localhost:8080`. Las tablas se crean automáticamente (`ddl-auto=update`). Los documentos clínicos subidos se persisten en `./documentos` (montado como volumen en `/app/documentos`).

Para detener los contenedores:

```bash
docker compose down
```

## Usuario por Defecto

Al iniciar la aplicación por primera vez, si no existe ningún usuario `admin`, se crea automáticamente:

| Campo | Valor |
|-------|-------|
| Username | `admin` |
| Password | `Admin123!` |
| Correo | `admin@consultorio.com` |
| Rol | `ADMIN` |

> Se recomienda cambiar la contraseña tras el primer login en producción.

## Autenticación

Todas las rutas (excepto `/usuarios/login`) requieren un token JWT en el header:

```
Authorization: Bearer <token>
```

### Login

```http
POST /usuarios/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password123"
}
```

**Respuesta:**
```json
{
  "success": true,
  "message": "Login exitoso",
  "data": {
    "token": "eyJhbGci...",
    "usuario": {
      "id": "...",
      "username": "admin",
      "role": "ADMIN"
    }
  }
}
```

## Roles

| Rol | Descripción |
|-----|-------------|
| `ADMIN` | Acceso total al sistema |
| `ADMINISTRATIVO` | Gestión de pacientes, citas y pagos |
| `PSICOLOGO` | Solo ve su propia agenda y registra sus propias atenciones |

## Módulos y Endpoints

### Usuarios — `/usuarios`
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/usuarios/login` | Login (público) |
| GET | `/usuarios` | Listar usuarios |
| GET | `/usuarios/{id}` | Obtener por ID |
| POST | `/usuarios` | Crear usuario |
| PUT | `/usuarios/{id}` | Actualizar rol/estado |
| DELETE | `/usuarios/{id}` | Desactivar usuario |

### Pacientes — `/pacientes`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/pacientes` | Listar activos |
| GET | `/pacientes/{id}` | Obtener por ID |
| GET | `/pacientes/buscar?termino=` | Buscar por nombre o DNI |
| POST | `/pacientes` | Registrar paciente |
| PUT | `/pacientes/{id}` | Actualizar datos |
| DELETE | `/pacientes/{id}` | Desactivar (soft delete) |

### Profesionales — `/profesionales`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/profesionales` | Listar activos |
| GET | `/profesionales/{id}` | Obtener por ID |
| GET | `/profesionales/buscar?termino=` | Buscar por nombre |
| GET | `/profesionales/{id}/agenda` | Ver agenda por rango de fechas |
| POST | `/profesionales` | Registrar profesional |
| PUT | `/profesionales/{id}` | Actualizar datos |
| DELETE | `/profesionales/{id}` | Desactivar (soft delete) |

### Citas — `/citas`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/citas` | Listar todas |
| GET | `/citas/{id}` | Obtener por ID |
| GET | `/citas/paciente/{idPaciente}` | Citas de un paciente |
| GET | `/citas/profesional/{idProfesional}` | Citas de un profesional |
| GET | `/citas/mi-agenda` | Agenda propia (solo PSICOLOGO) |
| POST | `/citas` | Programar cita |
| PUT | `/citas/{id}` | Actualizar cita |
| PUT | `/citas/{id}/reprogramar` | Reprogramar (nueva fecha/hora) |
| DELETE | `/citas/{id}/cancelar` | Cancelar cita |

### Historias Clínicas — `/historias`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/historias` | Listar todas |
| GET | `/historias/{id}` | Obtener por ID |
| GET | `/historias/paciente/{idPaciente}` | Historia de un paciente |
| POST | `/historias` | Crear historia (1 por paciente) |
| PUT | `/historias/{id}` | Actualizar |

### Documentos Clínicos — `/historias/{idHistoria}/documentos`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/historias/{id}/documentos` | Listar documentos |
| POST | `/historias/{id}/documentos` | Subir archivo (`multipart/form-data`, campo: `archivo`) |
| DELETE | `/historias/{id}/documentos/{idDoc}` | Eliminar documento |

### Atenciones Médicas — `/atenciones`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/atenciones` | Listar todas |
| GET | `/atenciones/{id}` | Obtener por ID |
| GET | `/atenciones/historia/{idHistoria}` | Atenciones de una historia |
| GET | `/atenciones/cita/{idCita}` | Atención de una cita |
| POST | `/atenciones` | Registrar atención (marca cita como COMPLETADA) |
| PUT | `/atenciones/{id}` | Actualizar |

### Pagos — `/pagos`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/pagos` | Listar todos |
| GET | `/pagos/{id}` | Obtener por ID |
| GET | `/pagos/atencion/{idAtencion}` | Pago de una atención |
| GET | `/pagos/estado?estadoPago=` | Filtrar por estado |
| POST | `/pagos` | Registrar pago |
| PUT | `/pagos/{id}` | Actualizar |

### Servicios — `/servicios`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/servicios` | Listar todos |
| GET | `/servicios/activos` | Solo activos |
| GET | `/servicios/{id}` | Obtener por ID |
| POST | `/servicios` | Crear servicio |
| PUT | `/servicios/{id}` | Actualizar |
| DELETE | `/servicios/{id}` | Desactivar |

### Reportes — `/reportes`
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/reportes/financiero?inicio=&fin=` | Resumen financiero (JSON) |
| GET | `/reportes/financiero/pdf?inicio=&fin=` | Reporte financiero (PDF descargable) |
| GET | `/reportes/citas?inicio=&fin=` | Resumen de citas por estado/tipo |

## Formato de Respuesta

Todas las respuestas siguen el mismo formato:

```json
{
  "success": true,
  "message": "Descripción",
  "data": { }
}
```

En caso de error:

```json
{
  "success": false,
  "message": "Mensaje de error detallado",
  "data": null
}
```

## Enums

| Enum | Valores |
|------|---------|
| Género | `MASCULINO`, `FEMENINO`, `OTRO` |
| Estado Cita | `PROGRAMADA`, `REPROGRAMADA`, `CANCELADA`, `COMPLETADA` |
| Tipo Cita | `PRIMERA_VEZ`, `SEGUIMIENTO`, `EVALUACION`, `EMERGENCIA` |
| Método Pago | `EFECTIVO`, `TARJETA`, `TRANSFERENCIA`, `YAPE`, `PLIN` |
| Estado Pago | `PENDIENTE`, `PAGADO`, `CANCELADO` |

## Funcionalidades Automáticas

- **Recordatorios por email**: Cada día a las 8:00 AM se envía un correo a los pacientes con citas programadas para el día siguiente.
- **Completar cita**: Al registrar una atención médica, la cita vinculada se marca automáticamente como `COMPLETADA`.

## Documentación Postman

Importar `docs/CpShalom-postman-collection.json` en Postman.

1. Ejecutar **"Login"** dentro de la carpeta Usuarios
2. El token se guarda automáticamente en la variable `{{token}}`
3. Usar las demás peticiones normalmente

## Estructura del Proyecto

```
src/
└── main/
    ├── java/com/CpShalom/CpShalom/
    │   ├── AtencionMedica/
    │   ├── Auth/
    │   ├── ApiResponse/
    │   ├── Cita/
    │   ├── config/
    │   ├── DocumentoClinico/
    │   ├── enums/
    │   ├── exception/
    │   ├── HistoriaClinica/
    │   ├── jwt/
    │   ├── Paciente/
    │   ├── Pago/
    │   ├── Profesional/
    │   ├── Recordatorio/
    │   ├── Reporte/
    │   ├── Servicio/
    │   └── Usuario/
    └── resources/
        ├── application.properties
        └── static/documentos/   ← archivos clínicos subidos
```

