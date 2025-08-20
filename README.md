# ForoHub — API REST con Spring Boot 3 + MySQL + JWT

Implementación del challenge **ForoHub**: CRUD de tópicos con autenticación JWT, migraciones con Flyway y persistencia en MySQL.

## Requisitos (local)
- Java **17+**
- Maven **3.9/4+**
- MySQL **8+** (o usar `docker-compose` incluido)
- (Opcional) IntelliJ IDEA

## Levantar MySQL con Docker (opcional y recomendado)
```bash
docker compose up -d
# crea MySQL en localhost:3306 con DB 'forohub', usuario root/secret
```

> Si usas tu propia instalación de MySQL, ajusta `spring.datasource.username/password` en `src/main/resources/application.properties`.

## Ejecutar la app
```bash
# compilar
mvn clean package

# ejecutar
mvn spring-boot:run
```
La aplicación corre en `http://localhost:8080`.

## Autenticación (JWT)
1. Al iniciar, se crea un usuario por defecto:  
   **usuario:** `admin@forohub.com` — **password:** `123456`  
   (creado por `DataLoaderConfig` si no existe)
2. Solicita token:
```http
POST http://localhost:8080/login
Content-Type: application/json

{
  "username": "admin@forohub.com",
  "password": "123456"
}
```
3. Respuesta:
```json
{ "token": "<JWT>", "tokenType": "Bearer" }
```
4. Usa el token en cada request:
```
Authorization: Bearer <JWT>
```

## Endpoints
### Crear tópico
```
POST /topicos
Content-Type: application/json
Authorization: Bearer <JWT>

{
  "title": "Duda sobre JPA",
  "message": "¿Cómo defino relaciones @OneToMany?",
  "author": "Wilmer",
  "course": "Spring Boot"
}
```
- Reglas:
  - Todos los campos **obligatorios**
  - No permite duplicados (mismo `title` + `message`)

### Listar tópicos (paginado)
```
GET /topicos?course=Spring&year=2025&page=0&size=10&sort=createdAt,asc
Authorization: Bearer <JWT>
```
- Filtros opcionales:
  - `course` (contiene, ignore case)
  - `year` (YYYY)
- Si no envías filtros, lista todos (paginado).

### Detalle de tópico
```
GET /topicos/{id}
Authorization: Bearer <JWT>
```

### Actualizar tópico
```
PUT /topicos/{id}
Content-Type: application/json
Authorization: Bearer <JWT>

{
  "title": "Duda sobre JPA (actualizada)",
  "message": "¿Y con FetchType.LAZY?",
  "author": "Wilmer",
  "course": "Spring Boot",
  "status": "SOLVED"  // OPEN, SOLVED, CLOSED
}
```

### Eliminar tópico
```
DELETE /topicos/{id}
Authorization: Bearer <JWT>
```

## Base de datos
- Migraciones con **Flyway** en `src/main/resources/db/migration`.
- Tablas: `users`, `topics`.
- Índice único: `(title, message)` en `topics` para evitar duplicados.
- `created_at` se setea automáticamente al persistir.

## Pruebas con Postman/Insomnia
1. Haz login para obtener el token.
2. Invoca los endpoints del CRUD de `topicos` con el **header Authorization**.

## Estructura del proyecto
```
forohub/
  ├─ src/main/java/com/forohub/challenge
  │  ├─ config/         # SecurityConfig, DataLoader
  │  ├─ domain/topic/   # Entity, Repo, Enum Status
  │  ├─ domain/user/    # Entity User, Repo
  │  ├─ security/       # TokenService, JwtFilter
  │  └─ web/            # ApiController + DTOs
  ├─ src/main/resources/
  │  ├─ application.properties
  │  └─ db/migration/V1__create_tables.sql
  ├─ pom.xml
  ├─ .gitignore
  └─ docker-compose.yml
```

## Notas
- Seguridad: stateless JWT, `POST /login` público; resto autenticado.
- Validación con `jakarta.validation` (@Valid, @NotBlank).
- Transaccionalidad con `@Transactional` en create/update/delete.
- Manejo de errores de validación con `GlobalExceptionHandler`.

¡Listo para subir a GitHub! 🚀
