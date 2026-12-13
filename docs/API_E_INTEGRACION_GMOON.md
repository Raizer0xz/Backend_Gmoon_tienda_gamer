# API e integración - Gmoon

## 1. Base URL y documentación OpenAPI

Base local del frontend: `http://localhost:5050`. Las rutas de dominio se
consumen a través del Gateway. Swagger UI individual y OpenAPI:

| Servicio | Swagger UI | OpenAPI JSON |
|---|---|---|
| Seguridad | `http://localhost:8082/swagger-ui.html` | `http://localhost:8082/v3/api-docs` |
| Usuarios | `http://localhost:8084/swagger-ui.html` | `http://localhost:8084/v3/api-docs` |
| Productos | `http://localhost:8085/swagger-ui.html` | `http://localhost:8085/v3/api-docs` |
| Pedidos | `http://localhost:8088/swagger-ui.html` | `http://localhost:8088/v3/api-docs` |

El Gateway expone documentos JSON en `/docs/seguridad/v3/api-docs`,
`/docs/usuarios/v3/api-docs`, `/docs/productos/v3/api-docs` y
`/docs/pedidos/v3/api-docs`. No hay una Swagger UI centralizada configurada.

## 2. Autenticación

| Método | Ruta | Uso |
|---|---|---|
| POST | `/auth/login` | Recibe email/contraseña; devuelve JWT y cookie HttpOnly |
| POST | `/auth/refresh` | Envía la cookie automáticamente; rota refresh y devuelve JWT nuevo |
| POST | `/auth/logout` | Revoca refresh y elimina la cookie |
| POST | `/auth/validar` | Verifica Bearer token para consumidores internos |
| GET | `/auth/health` | Estado del servicio |
| POST | `/auth/registrar` | Crea credenciales CLIENTE para un perfil existente |
| POST | `/auth/registrar-cliente` | ADMIN crea cuenta cliente sin sustituir su sesión |
| POST | `/auth/registrar-privilegiado` | ADMIN crea cuenta VENDEDOR/ADMIN permitida |

Ejemplo login:

```http
POST /auth/login
Content-Type: application/json

{"email":"cliente@ejemplo.com","password":"<contraseña>"}
```

Respuesta autenticada incluye `token`, `email`, `rol`, `usuarioId` y
opcionalmente `mensaje`. El refresh token se transporta en cookie `HttpOnly`,
no en JSON ni en una URL. En solicitudes protegidas se usa
`Authorization: Bearer <token>`.

## 3. Perfiles de usuario

Base: `/api/v1/usuarios`.

| Método | Ruta | Acceso general |
|---|---|---|
| POST | `/api/v1/usuarios` | Registro de perfil CLIENTE |
| GET | `/api/v1/usuarios` | ADMIN |
| GET | `/api/v1/usuarios/{id}` | ADMIN |
| GET | `/api/v1/usuarios/email/{email}` | ADMIN/flujo interno |
| GET | `/api/v1/usuarios/rol/{rol}` | ADMIN |
| PUT | `/api/v1/usuarios/{id}` | ADMIN |
| DELETE | `/api/v1/usuarios/{id}` | ADMIN |
| GET | `/api/v1/usuarios/health` | Salud |

Perfil de creación: `nombre`, `email`, `telefono` opcional y `rol` sujeto a
reglas de autorización. Un usuario público no puede asignarse un rol privilegiado.

## 4. Catálogo

El Gateway publica `/api/v1/productos` y `/api/v1/categorias`, reescribiéndolas
a los contratos internos `/api/v2/productos` y `/api/v2/categorias`.
GET del catálogo es público; las modificaciones requieren ADMIN.

| Recurso | Operaciones |
|---|---|
| `/api/v1/productos` | GET lista, POST crea |
| `/api/v1/productos/{id}` | GET detalle, PUT actualiza, DELETE desactiva |
| `/api/v1/productos/categoria/{categoriaId}` | GET por categoría |
| `/api/v1/productos/buscar?nombre=...` | GET búsqueda |
| `/api/v1/categorias` | GET lista, POST crea |
| `/api/v1/categorias/{id}` | GET detalle, PUT actualiza, DELETE desactiva |

Producto usa campos como `categoria: {"id": 1}`, `nombre`, `descripcion`,
`imagenUrl`, `imagenInicio`, `precio`, `stock`, `descuento` y `activo`.
Confirmar campos obligatorios y restricciones en OpenAPI, fuente contractual vigente.

## 5. Boletas

Rutas recomendadas bajo `/api/v1/boletas`; `/api/v1/pedidos` se mantiene como
alias legado.

| Método | Ruta | Acceso general |
|---|---|---|
| POST | `/api/v1/boletas` | CLIENTE; el ID se deriva del JWT |
| GET | `/api/v1/boletas` | VENDEDOR/ADMIN |
| GET | `/api/v1/boletas/usuario/{usuarioId}` | CLIENTE solo su ID; VENDEDOR/ADMIN según política |
| GET | `/api/v1/boletas/sucursal/{sucursalId}?estado=PENDIENTE` | Según autorización |
| PUT | `/api/v1/boletas/{id}/estado?nuevoEstado=...` | ADMIN |
| DELETE | `/api/v1/boletas/{id}` | ADMIN |

Ejemplo de creación:

```http
POST /api/v1/boletas
Authorization: Bearer <token>
Content-Type: application/json

{
  "clienteNombre": "Cliente Gmoon",
  "email": "cliente@ejemplo.com",
  "tipoComprobante": "BOLETA",
  "items": [
    {
      "id": "42",
      "nombre": "Producto existente",
      "cantidad": 1,
      "precioUnitario": 1000
    }
  ]
}
```

El ID debe corresponder al ID numérico de catálogo convertido a texto.
Pedidos consulta Productos y valida disponibilidad/precio; calcula el total
con los valores vigentes. El nombre/precio enviado no son autoritativos.
Respuesta exitosa: HTTP 201 con entidad boleta y total calculado.

## 6. Integración y códigos de respuesta

```text
React/Axios -> Gateway -> Seguridad (JWT/roles)
                        -> Usuarios (perfil)
                        -> Productos (catálogo)
                        -> Pedidos (boleta) -> Productos (Feign)
```

- `200`: operación de lectura/actualización correcta.
- `201`: creación correcta.
- `204`: sesión cerrada o colección sin contenido, según endpoint.
- `400`: solicitud inválida, validación fallida o precio/stock rechazado.
- `401`: token/credenciales ausentes, inválidos o expirados.
- `403`: identidad válida sin permiso.
- `404`: recurso inexistente.
- `503`: dependencia de catálogo no disponible durante la compra.

## 7. Prueba manual segura

1. Iniciar MySQL, Eureka y servicios según [manual](./MANUAL_USUARIO_GMOON.md).
2. Obtener JWT con `/auth/login`; no guardar el token en Git.
3. Consultar productos; escoger ID real, precio y stock vigentes.
4. Crear boleta de prueba y verificar respuesta 201/total.
5. Probar como CLIENTE que consultar una boleta ajena devuelva 403.
6. Probar operación administrativa con CLIENTE y esperar 403.
7. Renovar mediante `/auth/refresh` dejando que Postman conserve cookies.
8. Cerrar sesión y comprobar revocación.
9. Eliminar únicamente datos de prueba identificados y verificar limpieza.

No usar usuarios reales ni enviar secretos/cookies en capturas o documentación.
