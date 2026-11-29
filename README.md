
# Veranum Core Usuario

Microservicio encargado de la gestión de usuarios, autenticación y autorización del sistema hotelero **Veranum Core**.

El proyecto está desarrollado con Spring Boot y utiliza una arquitectura por capas para separar las responsabilidades del sistema.

Inicialmente fue desarrollado para la Evaluación Parcial 2. Posteriormente, como preparación para la Evaluación Parcial 3, se incorporó Spring Security, autenticación mediante JWT, protección de contraseñas con BCrypt y autorización basada en roles (RBAC).

---

## 1. Tecnologías utilizadas

- Java 17
- Spring Boot 4.1.1
- Maven
- Spring Web MVC
- Spring Data JPA
- Hibernate
- Bean Validation
- MySQL 8.4.3
- Spring Security
- OAuth2 Resource Server
- JSON Web Token (JWT)
- Algoritmo HS256
- BCrypt
- Swagger / OpenAPI
- Springdoc OpenAPI 3.2.0
- JUnit 5
- Git y GitHub
- Postman
- Visual Studio Code
- Laragon
- HeidiSQL

---

## 2. Arquitectura del proyecto

El microservicio utiliza una arquitectura por capas:

```text
Cliente / Postman / Swagger
            |
            v
      Spring Security
            |
            v
        Controller
            |
            v
         Service
            |
            v
        Repository
            |
            v
      JPA / Hibernate
            |
            v
          MySQL
```

### Responsabilidades de las capas

| Capa | Responsabilidad |
|---|---|
| Controller | Recibir solicitudes HTTP y devolver respuestas REST. |
| Service | Implementar reglas de negocio y autenticación. |
| Repository | Acceder a la base de datos. |
| Model | Representar las entidades persistentes. |
| DTO | Transferir y validar datos. |
| Config | Configurar JWT, Spring Security y OpenAPI. |
| Exception | Centralizar el manejo de errores. |

---

## 3. Estructura del proyecto

```text
veranum_coreusuario
|
├── src
│   ├── main
│   │   ├── java/com/veranum/coreusuario
│   │   │   |
│   │   │   ├── config
│   │   │   │   ├── JwtConfig.java
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── OpenApiConfig.java
│   │   │   |
│   │   │   ├── controller
│   │   │   │   ├── UsuarioController.java
│   │   │   │   └── AuthController.java
│   │   │   |
│   │   │   ├── dto
│   │   │   │   ├── ApiResponse.java
│   │   │   │   ├── UsuarioRequest.java
│   │   │   │   ├── UsuarioResponse.java
│   │   │   │   ├── RolResponse.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   └── LoginResponse.java
│   │   │   |
│   │   │   ├── exception
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── CredencialesInvalidasException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   |
│   │   │   ├── model
│   │   │   │   ├── Usuario.java
│   │   │   │   └── Rol.java
│   │   │   |
│   │   │   ├── repository
│   │   │   │   ├── UsuarioRepository.java
│   │   │   │   └── RolRepository.java
│   │   │   |
│   │   │   ├── service
│   │   │   │   ├── UsuarioService.java
│   │   │   │   ├── AuthService.java
│   │   │   │   └── JwtService.java
│   │   │   |
│   │   │   └── VeranumCoreusuarioApplication.java
│   │   |
│   │   └── resources
│   │       ├── application.properties
│   │       └── data.sql
│   |
│   └── test/java/com/veranum/coreusuario
│       ├── config
│       │   └── JwtConfigTest.java
│       └── VeranumCoreusuarioApplicationTests.java
│
├── .mvn
├── .gitignore
├── .gitattributes
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## 4. Arquitectura general de Veranum Core

El sistema hotelero está compuesto por cuatro microservicios independientes.

| Microservicio | Puerto | Base de datos |
|---|---:|---|
| veranum_coreusuario | 8081 | veranum_usuario |
| veranum_corereserva | 8082 | veranum_reserva |
| veranum_corehabitacion | 8083 | veranum_habitacion |
| veranum_corepago | 8084 | veranum_pago |

El microservicio coreusuario es responsable de autenticar usuarios y generar tokens JWT.

La arquitectura de seguridad prevista para el sistema contempla que los otros microservicios validen los tokens emitidos por coreusuario.

```text
              Inicio de sesión
                     |
                     v
          coreusuario :8081
                     |
              Generación JWT
                     |
          +----------+----------+
          |          |          |
          v          v          v
       Reserva   Habitación    Pago
        :8082       :8083      :8084
```

La implementación y las pruebas de seguridad descritas en este README corresponden a coreusuario.

---

## 5. Base de datos

El microservicio utiliza una base de datos MySQL independiente.

Nombre:

```text
veranum_usuario
```

Antes de ejecutar el microservicio, se debe crear la base de datos:

```sql
CREATE DATABASE IF NOT EXISTS veranum_usuario
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Las tablas son administradas mediante JPA e Hibernate.

Tablas principales:

- roles
- usuarios

### Relación entre Usuario y Rol

```text
Rol 1 ---------------- N Usuario
```

La entidad Usuario utiliza una relación ManyToOne con Rol.

La entidad Rol utiliza la relación inversa OneToMany.

La clave foránea se encuentra en:

```text
usuarios.rol_id -> roles.id
```

---

## 6. Roles iniciales

Al iniciar el proyecto, el archivo data.sql carga los roles del sistema.

| ID | Rol |
|---:|---|
| 1 | CLIENTE |
| 2 | ADMIN |
| 3 | RECEPCIONISTA |

### CLIENTE

Usuario que puede realizar operaciones hoteleras según sus permisos y validar su propia habilitación para realizar reservas.

### ADMIN

Usuario responsable de administrar las cuentas, consultar roles, registrar usuarios, actualizar información, eliminar usuarios y bloquear o desbloquear cuentas.

### RECEPCIONISTA

Usuario que puede consultar información de usuarios y validar clientes para realizar reservas, sin disponer de permisos administrativos completos.

---

## 7. Configuración de MySQL

La configuración se encuentra en:

```text
src/main/resources/application.properties
```

Propiedades de conexión:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/veranum_usuario?useSSL=false&serverTimezone=America/Santiago
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

La configuración predeterminada permite trabajar con MySQL local mediante Laragon.

Si se utiliza otro usuario o contraseña, se deben configurar las variables de entorno:

```powershell
$env:DB_USER = "usuario_mysql"
$env:DB_PASSWORD = "contraseña_mysql"
```

Las credenciales reales no deben almacenarse directamente en GitHub.

El usuario root sin contraseña corresponde únicamente al entorno de desarrollo local.

---

## 8. Configuración JPA / Hibernate

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.defer-datasource-initialization=true
spring.sql.init.mode=always
```

La propiedad ddl-auto=update permite que Hibernate cree o actualice las tablas a partir de las entidades existentes.

Esta configuración es apropiada para el entorno académico de desarrollo. En producción se recomienda administrar las modificaciones del esquema mediante migraciones controladas.

---

## 9. Configuración del puerto

El microservicio se ejecuta en:

```properties
spring.application.name=veranum_coreusuario
server.port=8081
```

URL base:

```text
http://localhost:8081
```

---

## 10. Seguridad mediante Spring Security y JWT

El microservicio incorpora autenticación y autorización mediante Spring Security y JSON Web Token.

JWT permite transmitir información autenticada entre el cliente y los servicios mediante tokens firmados digitalmente.

### Características implementadas

- Autenticación mediante RUT y contraseña.
- Generación de JWT.
- Firma mediante HS256.
- Validación de la firma del token.
- Validación del emisor.
- Validación de expiración.
- Sesiones STATELESS.
- Autorización por roles.
- Control de acceso a recursos propios.
- Protección de endpoints REST.
- Respuestas de seguridad en formato JSON.
- Integración con Swagger.

### Configuración del JWT

| Propiedad | Valor |
|---|---|
| Algoritmo | HS256 |
| Emisor | veranum-coreusuario |
| Duración predeterminada | 3600 segundos |
| Tipo de token | Bearer |
| Clave secreta | JWT_SECRET |
| Gestión de sesiones | STATELESS |

### Estructura del JWT

```text
HEADER.PAYLOAD.SIGNATURE
```

El contenido del token incorpora los siguientes claims:

| Claim | Descripción |
|---|---|
| iss | Emisor del token. |
| sub | RUT del usuario autenticado. |
| rol | Rol del usuario. |
| iat | Fecha de emisión. |
| exp | Fecha de expiración. |

Ejemplo ilustrativo del payload:

```json
{
  "iss": "veranum-coreusuario",
  "sub": "12345678-9",
  "rol": "CLIENTE",
  "iat": 1795900000,
  "exp": 1795903600
}
```

La contraseña nunca se incluye dentro del JWT.

El contenido de un JWT firmado puede ser leído. La firma permite verificar su autenticidad e integridad, pero no cifra su contenido.

---

## 11. Configuración de variables de entorno JWT

La configuración JWT se encuentra en application.properties:

```properties
jwt.secret=${JWT_SECRET}
jwt.expiration-seconds=${JWT_EXPIRATION_SECONDS:3600}
```

La clave secreta no se encuentra escrita directamente en el código fuente.

### Generar la clave secreta por primera vez

En PowerShell, ejecutar:

```powershell
$bytes = New-Object byte[] 32

$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()

$rng.GetBytes($bytes)

$rng.Dispose()

$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

[Environment]::SetEnvironmentVariable(
    "JWT_SECRET",
    $env:JWT_SECRET,
    "User"
)

Write-Host "Clave JWT configurada correctamente"
```

El comando genera 32 bytes aleatorios y los representa mediante una cadena Base64 de 44 caracteres.

La implementación actual utiliza los bytes UTF-8 de esa cadena como clave HMAC.

Para comprobar que la variable existe sin mostrar su contenido:

```powershell
$env:JWT_SECRET.Length
```

Resultado esperado:

```text
44
```

### Recuperar una clave existente

En una nueva terminal de PowerShell:

```powershell
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable(
    "JWT_SECRET",
    "User"
)

$env:JWT_EXPIRATION_SECONDS = "3600"
```

No es necesario generar nuevamente la clave cada vez que se inicia el proyecto.

Los microservicios que utilicen HS256 deberán compartir la misma clave para validar los tokens.

Cambiar la clave invalida los tokens firmados con la clave anterior.

### Consideraciones de seguridad

- No publicar JWT_SECRET en GitHub.
- No incorporar claves reales en application.properties.
- No compartir tokens JWT activos.
- No versionar archivos que contengan tokens.
- Utilizar claves diferentes para desarrollo y producción.
- Utilizar HTTPS en entornos productivos.

---

## 12. Protección de contraseñas mediante BCrypt

Las contraseñas se protegen mediante BCryptPasswordEncoder.

BCrypt genera un hash unidireccional que permite verificar las contraseñas sin almacenar su valor original.

### Registro y actualización

UsuarioService utiliza:

```java
passwordEncoder.encode(request.getPassword());
```

La contraseña se transforma antes de almacenarse en MySQL.

### Inicio de sesión

AuthService utiliza:

```java
passwordEncoder.matches(
    passwordIngresada,
    passwordGuardada
);
```

Este método compara la contraseña ingresada con el hash almacenado.

### Flujo de protección

```text
Contraseña ingresada
          |
          v
 BCryptPasswordEncoder
          |
          v
      Hash BCrypt
          |
          v
         MySQL
```

Ejemplo ilustrativo de un hash:

```text
$2a$10$...
```

### Compatibilidad con usuarios anteriores

Durante la transición desde la Parcial 2, AuthService conserva temporalmente la compatibilidad con las contraseñas antiguas almacenadas en texto plano.

Cuando un usuario antiguo inicia sesión correctamente, su contraseña se transforma automáticamente a BCrypt y se actualiza en la base de datos.

Una vez completada la migración de todas las cuentas, se recomienda eliminar esta compatibilidad.

Las respuestas de UsuarioResponse no incluyen la contraseña ni su hash.

---

## 13. Autenticación mediante JWT

La autenticación se realiza utilizando el siguiente endpoint público:

```http
POST /api/v1/auth/login
```

URL completa:

```text
http://localhost:8081/api/v1/auth/login
```

### Ejemplo de solicitud

```json
{
  "rut": "12345678-9",
  "password": "CONTRASEÑA_DEL_USUARIO"
}
```

El usuario debe existir previamente en la base de datos.

### Respuesta exitosa

```json
{
  "codigo": 200,
  "mensaje": "Autenticación exitosa",
  "error": false,
  "data": {
    "token": "JWT_GENERADO",
    "tipo": "Bearer",
    "expiraEn": 3600,
    "rut": "12345678-9",
    "rol": "CLIENTE"
  }
}
```

### Flujo de autenticación

```text
POST /api/v1/auth/login
            |
            v
      AuthController
            |
            v
        AuthService
            |
            v
     UsuarioRepository
            |
            v
  Validación de contraseña
        con BCrypt
            |
            v
        JwtService
            |
            v
      Generación JWT
            |
            v
         200 OK
```

Si las credenciales son incorrectas, el usuario no existe o se encuentra bloqueado, el sistema devuelve HTTP 401.

```json
{
  "codigo": 401,
  "mensaje": "RUT o contraseña incorrectos",
  "error": true,
  "data": null
}
```

Se utiliza un mensaje común para no revelar directamente la existencia o el estado de una cuenta.

---

## 14. Utilización del Bearer Token

Después de iniciar sesión, el JWT debe enviarse en las solicitudes a los endpoints protegidos.

Encabezado HTTP:

```http
Authorization: Bearer JWT_GENERADO
```

Ejemplo:

```http
GET http://localhost:8081/api/v1/usuarios
Authorization: Bearer JWT_GENERADO
```

Spring Security verifica la firma, la vigencia y el emisor del token antes de aplicar las reglas de autorización.

---

## 15. Autorización por roles (RBAC)

RBAC significa Role-Based Access Control.

Permite determinar qué operaciones puede realizar un usuario según el rol que tiene asignado.

JwtAuthenticationConverter obtiene el claim rol y lo convierte en una autoridad de Spring Security.

```text
ADMIN         -> ROLE_ADMIN
CLIENTE       -> ROLE_CLIENTE
RECEPCIONISTA -> ROLE_RECEPCIONISTA
```

### Matriz de permisos

| Operación | ADMIN | RECEPCIONISTA | CLIENTE |
|---|:---:|:---:|:---:|
| Iniciar sesión | Sí | Sí | Sí |
| Listar usuarios | Sí | Sí | No |
| Consultar usuario por ID | Sí | Sí | No |
| Crear usuario | Sí | No | No |
| Actualizar usuario | Sí | No | No |
| Eliminar usuario | Sí | No | No |
| Bloquear usuario | Sí | No | No |
| Desbloquear usuario | Sí | No | No |
| Verificar existencia por RUT | Sí | No | No |
| Validar usuario para reserva | Sí | Sí | Solo propio |
| Listar roles | Sí | No | No |

### Diferencia entre autenticación y autorización

- Autenticación: comprueba la identidad del usuario.
- Autorización: comprueba si el usuario tiene permisos suficientes.

Un usuario sin autenticación recibe HTTP 401.

Un usuario autenticado, pero sin permisos suficientes, recibe HTTP 403.

---

## 16. Control de acceso a recursos propios

El endpoint:

```http
GET /api/v1/usuarios/validar-reserva/{rut}
```

incorpora un control de acceso basado en la identidad del usuario.

UsuarioController obtiene el RUT y el rol desde el JWT autenticado.

```java
String rutAutenticado = jwt.getSubject();
String rol = jwt.getClaimAsString("rol");
```

Si el usuario tiene rol CLIENTE, solamente puede validar su propio RUT.

ADMIN y RECEPCIONISTA pueden validar a otros clientes.

### Resultados comprobados

| Usuario autenticado | RUT consultado | Resultado |
|---|---|---|
| CLIENTE | RUT propio | 200 OK |
| CLIENTE | RUT ajeno | 403 Forbidden |
| ADMIN | RUT de otro cliente | 200 OK |

Esta implementación ayuda a prevenir accesos no autorizados a recursos ajenos, conocidos como IDOR.

---

## 17. Endpoints REST

URL base:

```text
http://localhost:8081
```

El microservicio dispone de 11 operaciones REST.

| Método | Endpoint | Permiso |
|---|---|---|
| POST | /api/v1/auth/login | Público |
| POST | /api/v1/usuarios | ADMIN |
| GET | /api/v1/usuarios | ADMIN, RECEPCIONISTA |
| GET | /api/v1/usuarios/{id} | ADMIN, RECEPCIONISTA |
| PUT | /api/v1/usuarios/{id} | ADMIN |
| DELETE | /api/v1/usuarios/{id} | ADMIN |
| PUT | /api/v1/usuarios/{id}/bloquear | ADMIN |
| PUT | /api/v1/usuarios/{id}/desbloquear | ADMIN |
| GET | /api/v1/usuarios/existe/{rut} | ADMIN |
| GET | /api/v1/usuarios/validar-reserva/{rut} | ADMIN, RECEPCIONISTA, CLIENTE propio |
| GET | /api/v1/usuarios/roles | ADMIN |

Todos los endpoints, excepto el login, requieren un JWT válido.

### Crear usuario

```http
POST /api/v1/usuarios
```

Autorización: ADMIN.

Ejemplo de solicitud:

```json
{
  "rut": "12345678-9",
  "nombre": "Usuario Prueba",
  "email": "usuario.prueba@veranum.cl",
  "password": "CONTRASEÑA_DE_PRUEBA",
  "rolId": 1
}
```

Respuesta esperada:

```text
201 Created
```

Ejemplo:

```json
{
  "codigo": 201,
  "mensaje": "Usuario creado con éxito",
  "error": false,
  "data": {
    "id": 1,
    "rut": "12345678-9",
    "nombre": "Usuario Prueba",
    "email": "usuario.prueba@veranum.cl",
    "rol": "CLIENTE",
    "bloqueado": false,
    "intentosFallidos": 0
  }
}
```

### Listar usuarios

```http
GET /api/v1/usuarios
```

Autorización: ADMIN o RECEPCIONISTA.

Respuesta esperada:

```text
200 OK
```

### Buscar usuario por ID

```http
GET /api/v1/usuarios/1
```

Autorización: ADMIN o RECEPCIONISTA.

Resultados posibles:

```text
200 OK
404 Not Found
```

Ejemplo de error:

```json
{
  "codigo": 404,
  "mensaje": "Usuario no encontrado con ID: 999",
  "error": true,
  "data": null
}
```

### Actualizar usuario

```http
PUT /api/v1/usuarios/1
```

Autorización: ADMIN.

Ejemplo:

```json
{
  "rut": "12345678-9",
  "nombre": "Usuario Prueba Actualizado",
  "email": "usuario.actualizado@veranum.cl",
  "password": "NUEVA_CONTRASEÑA",
  "rolId": 1
}
```

Respuesta esperada:

```text
200 OK
```

La contraseña enviada se transforma mediante BCrypt antes de actualizarse.

### Eliminar usuario

```http
DELETE /api/v1/usuarios/1
```

Autorización: ADMIN.

Respuesta:

```json
{
  "codigo": 200,
  "mensaje": "Usuario eliminado correctamente",
  "error": false,
  "data": null
}
```

### Bloquear usuario

```http
PUT /api/v1/usuarios/1/bloquear
```

Autorización: ADMIN.

El usuario queda con:

```json
{
  "bloqueado": true
}
```

El bloqueo impide nuevos inicios de sesión.

### Desbloquear usuario

```http
PUT /api/v1/usuarios/1/desbloquear
```

Autorización: ADMIN.

El usuario queda con:

```json
{
  "bloqueado": false
}
```

### Verificar existencia por RUT

```http
GET /api/v1/usuarios/existe/12345678-9
```

Autorización: ADMIN.

Respuesta:

```json
{
  "codigo": 200,
  "mensaje": "Validación de existencia realizada",
  "error": false,
  "data": true
}
```

### Validar usuario para reserva

```http
GET /api/v1/usuarios/validar-reserva/12345678-9
```

Para realizar una reserva, el usuario debe:

- Existir en la base de datos.
- No encontrarse bloqueado.
- Tener rol CLIENTE.

Respuesta exitosa:

```json
{
  "codigo": 200,
  "mensaje": "Usuario habilitado para realizar reservas",
  "error": false,
  "data": true
}
```

Respuesta para un usuario bloqueado:

```json
{
  "codigo": 400,
  "mensaje": "El usuario está bloqueado y no puede realizar reservas",
  "error": true,
  "data": null
}
```

Respuesta cuando un cliente intenta validar un RUT ajeno:

```json
{
  "codigo": 403,
  "mensaje": "No tienes permisos para validar a otro usuario",
  "error": true,
  "data": null
}
```

### Listar roles

```http
GET /api/v1/usuarios/roles
```

Autorización: ADMIN.

Ejemplo de respuesta:

```json
{
  "codigo": 200,
  "mensaje": "Lista de roles obtenida correctamente",
  "error": false,
  "data": [
    {
      "id": 1,
      "nombre": "CLIENTE"
    },
    {
      "id": 2,
      "nombre": "ADMIN"
    },
    {
      "id": 3,
      "nombre": "RECEPCIONISTA"
    }
  ]
}
```

---

## 18. Validaciones y reglas de negocio

Los DTO utilizan Bean Validation para validar los datos antes de procesarlos.

Validaciones implementadas:

- RUT obligatorio.
- Formato de RUT válido según la expresión regular configurada.
- Nombre obligatorio.
- Nombre entre 3 y 100 caracteres.
- Email obligatorio.
- Formato de correo válido.
- Contraseña de mínimo 6 caracteres para creación y actualización.
- Rol obligatorio.
- RUT no duplicado.
- Email no duplicado.
- Rol existente.
- Usuario habilitado para realizar reservas.
- Credenciales válidas para iniciar sesión.

Ejemplo de respuesta:

```json
{
  "codigo": 400,
  "mensaje": "Errores de validación en los datos enviados",
  "error": true,
  "data": {
    "rolId": "Debe asignar el ID de un rol",
    "password": "La contraseña debe tener mínimo 6 caracteres",
    "nombre": "El nombre debe tener entre 3 y 100 caracteres",
    "email": "Formato de correo inválido"
  }
}
```

---

## 19. Manejo global de excepciones

El proyecto utiliza GlobalExceptionHandler para centralizar los errores de la aplicación.

Excepciones y errores controlados:

- BusinessException.
- ResourceNotFoundException.
- CredencialesInvalidasException.
- MethodArgumentNotValidException.
- HttpMessageNotReadableException.
- DataIntegrityViolationException.
- Exception.

Los errores de los filtros de Spring Security se gestionan adicionalmente mediante:

- AuthenticationEntryPoint.
- AccessDeniedHandler.

### Códigos HTTP utilizados

| Código | Descripción |
|---|---|
| 200 OK | Operación realizada correctamente. |
| 201 Created | Recurso creado correctamente. |
| 400 Bad Request | Datos inválidos o regla de negocio incumplida. |
| 401 Unauthorized | Credenciales incorrectas o autenticación inválida. |
| 403 Forbidden | Permisos insuficientes. |
| 404 Not Found | Recurso solicitado no encontrado. |
| 409 Conflict | Conflicto de integridad de datos. |
| 500 Internal Server Error | Error interno del servidor. |

### Error de autenticación JWT

```json
{
  "codigo": 401,
  "mensaje": "Token ausente, invalido o expirado",
  "error": true,
  "data": null
}
```

### Error de autorización

```json
{
  "codigo": 403,
  "mensaje": "No tienes permisos para realizar esta operacion",
  "error": true,
  "data": null
}
```

Las respuestas mantienen el formato estándar ApiResponse.

---

## 20. Estructura estándar de respuestas

El microservicio utiliza el DTO ApiResponse.

Ejemplo exitoso:

```json
{
  "codigo": 200,
  "mensaje": "Operación realizada correctamente",
  "error": false,
  "data": {}
}
```

Ejemplo de error:

```json
{
  "codigo": 404,
  "mensaje": "Recurso no encontrado",
  "error": true,
  "data": null
}
```

Esta estructura facilita el manejo de las respuestas desde el frontend y otros microservicios.

---

## 21. Persistencia

El proyecto utiliza Spring Data JPA, Hibernate y MySQL.

Repositorios principales:

- UsuarioRepository.
- RolRepository.

Operaciones proporcionadas por Spring Data JPA:

```text
save()
findAll()
findById()
delete()
```

Consultas derivadas utilizadas en el proyecto:

```text
findByRut()
findByEmail()
existsByRut()
existsByEmail()
findByNombreIgnoreCase()
```

Las contraseñas nuevas y actualizadas se almacenan mediante BCrypt.

---

## 22. Swagger / OpenAPI

El microservicio incorpora Swagger para documentar y probar los endpoints REST.

### Dependencia Maven

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.2.0</version>
</dependency>
```

### Configuración

```properties
springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.persistAuthorization=false
```

### Swagger UI

```text
http://localhost:8081/swagger-ui.html
```

### Documentación OpenAPI JSON

```text
http://localhost:8081/v3/api-docs
```

### Autenticación desde Swagger

1. Ejecutar el endpoint POST /api/v1/auth/login.
2. Copiar el JWT generado.
3. Presionar el botón Authorize.
4. Pegar el JWT en el esquema bearerAuth.
5. Confirmar la autorización.
6. Ejecutar un endpoint protegido.

No es necesario incluir manualmente la palabra Bearer.

### Anotaciones utilizadas

- @Tag
- @Operation
- @ApiResponses
- @ApiResponse
- @SecurityRequirement

Estas anotaciones documentan las operaciones, los códigos HTTP y los requisitos de seguridad.

La seguridad efectiva es responsabilidad de Spring Security.

### Pruebas realizadas en Swagger

| Prueba | Resultado |
|---|---|
| Acceso con JWT ADMIN | 200 OK |
| Acceso con JWT CLIENTE a listado de usuarios | 403 Forbidden |
| Acceso sin JWT | 401 Unauthorized |
| Documentación OpenAPI | Disponible |
| Botón Authorize | Funcional |

---

## 23. Requisitos de ejecución

Antes de ejecutar el proyecto, se debe contar con:

- JDK 17.
- MySQL 8 o compatible.
- Git.
- Maven Wrapper incluido en el proyecto.
- Variable de entorno JWT_SECRET.
- Base de datos veranum_usuario.
- Puerto 8081 disponible.
- Conexión a Internet para la primera descarga de dependencias.

### Verificar Java

```powershell
java -version
```

### Configurar JAVA_HOME

La variable JAVA_HOME debe apuntar a una instalación válida de JDK 17.

Ejemplo:

```powershell
$env:JAVA_HOME = "RUTA_DE_INSTALACION_JDK_17"

$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
```

---

## 24. Clonar el repositorio

```powershell
git clone https://github.com/ViktorD30/veranum_coreusuario.git
```

Ingresar al proyecto:

```powershell
cd veranum_coreusuario
```

Antes de ejecutar el proyecto:

1. Iniciar MySQL.
2. Crear la base de datos veranum_usuario.
3. Configurar JWT_SECRET.
4. Configurar las credenciales de MySQL si corresponde.
5. Comprobar que el puerto 8081 esté disponible.

### Consideración sobre el administrador inicial

El archivo data.sql carga los roles del sistema, pero no necesariamente las cuentas de usuario.

En una base de datos nueva, un operador autorizado debe aprovisionar una cuenta ADMIN con una contraseña almacenada mediante BCrypt.

El endpoint de creación de usuarios requiere un JWT ADMIN, por lo que no permite el registro público de administradores.

Las cuentas y contraseñas utilizadas durante el desarrollo son datos locales de prueba y no forman parte de los archivos versionados.

---

## 25. Compilar el proyecto

Ejecutar:

```powershell
.\mvnw.cmd clean compile
```

Resultado esperado:

```text
BUILD SUCCESS
```

---

## 26. Ejecutar el microservicio

Iniciar MySQL y recuperar la variable JWT_SECRET.

```powershell
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable(
    "JWT_SECRET",
    "User"
)

$env:JWT_EXPIRATION_SECONDS = "3600"
```

Ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

El microservicio estará disponible en:

```text
http://localhost:8081
```

---

## 27. Generar el archivo JAR

Ejecutar:

```powershell
.\mvnw.cmd package
```

Archivo generado:

```text
target/veranum_coreusuario-0.0.1-SNAPSHOT.jar
```

Spring Boot incorpora las dependencias necesarias dentro del JAR ejecutable.

---

## 28. Instalar el proyecto con Maven

```powershell
.\mvnw.cmd install
```

Este comando compila, ejecuta las pruebas, genera el artefacto y lo instala en el repositorio local de Maven.

---

## 29. Ejecutar el archivo JAR

Comprobar que MySQL esté iniciado y JWT_SECRET esté disponible.

```powershell
java -jar .\target\veranum_coreusuario-0.0.1-SNAPSHOT.jar
```

Resultado esperado:

```text
HikariPool-1 - Start completed.
Tomcat started on port 8081
Started VeranumCoreusuarioApplication
```

La ejecución independiente del archivo JAR fue comprobada correctamente.

---

## 30. Pruebas funcionales realizadas con Postman

### Pruebas CRUD

Durante el desarrollo de la Parcial 2 se comprobaron las siguientes operaciones:

- Crear usuario.
- Listar usuarios.
- Buscar usuario por ID.
- Actualizar usuario.
- Eliminar usuario.
- Buscar usuario inexistente.
- Crear usuario con rol inexistente.
- Validar datos incorrectos.
- Validar RUT duplicado.
- Validar email duplicado.
- Bloquear usuario.
- Desbloquear usuario.
- Validar usuario bloqueado para reserva.
- Validar usuario habilitado para reserva.
- Consultar existencia por RUT.
- Listar roles.

### Pruebas de autenticación y seguridad

| Prueba | Resultado comprobado |
|---|---|
| Login con credenciales válidas | 200 OK |
| Login con contraseña incorrecta | 401 Unauthorized |
| Login con RUT inexistente | 401 Unauthorized |
| Generación de JWT | Correcta |
| Acceso sin token | 401 Unauthorized |
| Acceso con token inválido | 401 Unauthorized |
| Acceso con token válido y permisos suficientes | 200 OK |
| Token temporal rechazado después de su expiración | 401 Unauthorized |
| ADMIN lista usuarios | 200 OK |
| CLIENTE lista usuarios | 403 Forbidden |
| RECEPCIONISTA lista usuarios | 200 OK |
| ADMIN crea usuario | 201 Created |
| RECEPCIONISTA intenta crear usuario | 403 Forbidden |
| CLIENTE valida su propio RUT | 200 OK |
| CLIENTE valida un RUT ajeno | 403 Forbidden |
| ADMIN valida otro cliente | 200 OK |
| Registro de usuario con BCrypt | Correcto |
| Actualización de contraseña | 200 OK |
| Login con contraseña actualizada | 200 OK |
| Rechazo de contraseña anterior | Correcto |
| Respuestas JSON 401 y 403 | Correctas |

---

## 31. Pruebas automatizadas con JUnit

El proyecto incorpora pruebas para verificar el funcionamiento de JWT y la carga del contexto de Spring Boot.

### JwtConfigTest.java

Pruebas implementadas:

```text
debeAceptarTokenValido()
debeRechazarEmisorIncorrecto()
debeRechazarTokenExpirado()
```

Estas pruebas utilizan una clave aleatoria exclusiva para pruebas, independiente de la clave real del sistema.

### VeranumCoreusuarioApplicationTests.java

Prueba encargada de verificar que el contexto de Spring Boot se inicialice correctamente.

### Ejecutar todas las pruebas

Con MySQL iniciado y JWT_SECRET configurado:

```powershell
.\mvnw.cmd test
```

### Ejecutar solamente las pruebas JWT

```powershell
.\mvnw.cmd "-Dtest=JwtConfigTest" test
```

### Resultados comprobados

| Clase | Pruebas aprobadas |
|---|---:|
| JwtConfigTest | 3 |
| VeranumCoreusuarioApplicationTests | 1 |
| Total | 4 |

```text
Tests run: 4
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

El 100% de las pruebas ejecutadas fue aprobado. Esto no representa un porcentaje de cobertura del código.

---

## 32. Comandos Maven comprobados

```powershell
.\mvnw.cmd clean
```

```powershell
.\mvnw.cmd compile
```

```powershell
.\mvnw.cmd clean compile
```

```powershell
.\mvnw.cmd test
```

```powershell
.\mvnw.cmd package
```

```powershell
.\mvnw.cmd install
```

También se comprobó la ejecución directa:

```powershell
java -jar .\target\veranum_coreusuario-0.0.1-SNAPSHOT.jar
```

Todos los procesos Maven finalizaron correctamente con:

```text
BUILD SUCCESS
```

El archivo JAR inició correctamente en el puerto 8081 y estableció conexión con MySQL.

---

## 33. Solución de problemas frecuentes

### Puerto 8081 ocupado

Ejecutar:

```powershell
netstat -ano | findstr :8081
```

Identificar el PID del proceso y comprobar a qué aplicación corresponde antes de detenerlo.

### MySQL no disponible

Comprobar que MySQL de Laragon esté iniciado.

```powershell
netstat -ano | findstr :3306
```

### Variable JWT_SECRET no disponible

Recuperar la variable de entorno:

```powershell
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable(
    "JWT_SECRET",
    "User"
)
```

### HTTP 401 Unauthorized

Posibles causas:

- Token ausente.
- Token inválido.
- Token expirado.
- Firma incorrecta.
- Emisor incorrecto.
- Credenciales incorrectas durante el login.

### HTTP 403 Forbidden

Posibles causas:

- Rol sin permisos suficientes.
- Cliente intentando acceder a información de otro usuario.

---

## 34. Estrategia Git y GitHub

El proyecto utiliza la siguiente estrategia de ramas:

```text
main
develop
feature/*
```

Flujo de desarrollo:

```text
feature
   |
   v
Pull Request
   |
   v
develop
   |
   v
main
```

La rama utilizada para incorporar la seguridad JWT es:

```text
feature/jwt-security
```

Las nuevas funcionalidades se desarrollan en ramas feature.

Después de comprobar su funcionamiento, se integran a develop y posteriormente a main.

La rama main se mantiene para versiones estables del proyecto.

Repositorio:

```text
https://github.com/ViktorD30/veranum_coreusuario
```

---

## 35. Consideraciones de seguridad

- No almacenar contraseñas nuevas en texto plano.
- No almacenar JWT_SECRET directamente en el código fuente.
- No publicar credenciales reales en GitHub.
- No compartir tokens JWT activos.
- No versionar archivos con tokens.
- No versionar la carpeta target.
- No versionar configuraciones locales innecesarias de .vscode.
- Mantener protegidos los endpoints administrativos.
- Utilizar variables de entorno para información sensible.
- Verificar la vigencia y firma de los JWT.
- Utilizar HTTPS en entornos productivos.

### Limitaciones y mejoras futuras

La implementación actual utiliza JWT con firma simétrica HS256, apropiada para el alcance académico del proyecto.

Como mejoras futuras se consideran:

- Implementar JWT con firma asimétrica RS256.
- Incorporar mecanismos de revocación de tokens.
- Incorporar refresh tokens.
- Registrar y controlar intentos fallidos de autenticación.
- Aplicar límites de solicitudes al endpoint de login.
- Eliminar la compatibilidad con contraseñas antiguas en texto plano.
- Mejorar la gestión de secretos en producción.
- Implementar pruebas adicionales de integración entre microservicios.

Actualmente, bloquear un usuario o modificar su contraseña no revoca automáticamente todos sus JWT emitidos anteriormente. Estos pueden continuar siendo válidos hasta su expiración, salvo que una operación compruebe adicionalmente el estado de la cuenta.

---

## 36. Estado del microservicio

| Funcionalidad | Estado |
|---|---|
| Arquitectura por capas | Implementada |
| CRUD de usuarios | Implementado |
| Persistencia MySQL | Implementada |
| JPA / Hibernate | Implementado |
| Relación Usuario - Rol | Implementada |
| Validaciones | Implementadas |
| Manejo global de excepciones | Implementado |
| Spring Security | Implementado |
| Autenticación JWT | Implementada |
| Protección BCrypt | Implementada |
| Autorización RBAC | Implementada |
| Control de acceso a recursos propios | Implementado en validar-reserva |
| Validación del emisor JWT | Comprobada |
| Validación de expiración JWT | Comprobada |
| Swagger / OpenAPI | Implementado |
| Swagger con Bearer Token | Comprobado |
| Pruebas funcionales Postman | Aprobadas |
| Pruebas automatizadas JUnit | 4 de 4 aprobadas |
| Maven Clean | BUILD SUCCESS |
| Maven Compile | BUILD SUCCESS |
| Maven Test | BUILD SUCCESS |
| Maven Package | BUILD SUCCESS |
| Maven Install | BUILD SUCCESS |
| Ejecución independiente del JAR | Comprobada |

---

## 37. Proyecto académico

Proyecto desarrollado para la Evaluación Parcial 2 y ampliado con funcionalidades de seguridad como preparación para la Evaluación Parcial 3.

Sistema hotelero: **Veranum Core**.

Microservicio: **veranum_coreusuario**.

El microservicio tiene como finalidad gestionar los usuarios del sistema, proteger sus credenciales, autenticar mediante JWT y controlar el acceso a las operaciones según los roles establecidos.
