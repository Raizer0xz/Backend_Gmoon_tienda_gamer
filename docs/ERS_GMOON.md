# ERS - Tienda Gamer Gmoon

**Version:** 1.0  
**Estado:** Especificación para entrega académica  
**Sistema:** Tienda web Gmoon

## 1. Propósito y alcance

Gmoon permite consultar un catálogo gamer, gestionar perfiles y credenciales,
restringir acciones por rol y registrar boletas de compra. El frontend está
implementado en React; el backend en microservicios Spring Boot con MySQL,
Eureka y un API Gateway.

El pago es una simulación: no se cobra dinero ni se reserva o descuenta stock.
El documento describe el comportamiento existente, no funcionalidades futuras.

## 2. Actores

| Actor | Responsabilidad |
|---|---|
| Visitante | Consultar productos/categorías y crear cuenta de cliente |
| CLIENTE | Iniciar sesión, mantener su sesión y crear/consultar sus boletas |
| VENDEDOR | Consultar catálogo y boletas para atención |
| ADMIN | Administrar productos, categorías, perfiles y cuentas |
| Servicios internos | Gateway, Seguridad, Usuarios, Productos, Pedidos y Eureka |

## 3. Requisitos funcionales

| ID | Requisito | Criterio de aceptación |
|---|---|---|
| RF-01 | Consultar el catálogo y sus categorías activas | Visitante puede listar, buscar y abrir productos activos |
| RF-02 | Registrar cliente | Se crea perfil y credencial asociada; los errores no se presentan como éxito |
| RF-03 | Autenticar usuario | Credenciales válidas devuelven identidad, rol y JWT; inválidas se rechazan |
| RF-04 | Renovar sesión | Cookie HttpOnly válida produce nuevo JWT y rota el refresh token |
| RF-05 | Cerrar sesión | Se revoca el refresh token y se elimina la cookie |
| RF-06 | Restringir por rol | React protege vistas y Gateway vuelve a autorizar cada operación |
| RF-07 | Administrar productos/categorías | ADMIN puede crear, actualizar, consultar y desactivar recursos |
| RF-08 | Administrar cuentas | ADMIN puede crear cuentas CLIENTE y privilegiadas permitidas |
| RF-09 | Registrar boleta | CLIENTE crea boleta con items existentes y cantidades válidas |
| RF-10 | Calcular total confiable | Pedidos vuelve a consultar precios/stock y calcula el total desde el catálogo |
| RF-11 | Consultar boletas | CLIENTE consulta las propias; VENDEDOR/ADMIN acceden según permisos |
| RF-12 | Documentar API | Swagger/OpenAPI describe contratos de cada microservicio |

## 4. Requisitos no funcionales

- **RNF-01 Seguridad:** contraseñas con BCrypt; JWT firmado; refresh token persistido como hash.
- **RNF-02 Sesión:** JWT de acceso en memoria del frontend; refresh en cookie HttpOnly.
- **RNF-03 Autorización:** roles ADMIN, VENDEDOR y CLIENTE se verifican en el Gateway.
- **RNF-04 Integridad:** los datos de compra se validan en backend; no se confía en precio/nombre del navegador.
- **RNF-05 Disponibilidad:** si el catálogo requerido no responde, la compra se rechaza; no debe simularse éxito.
- **RNF-06 Compatibilidad:** APIs REST versionadas; alias `/api/v1/pedidos` permanece disponible.
- **RNF-07 Mantenibilidad:** pruebas unitarias y de contexto por servicio; documentación vinculada al contrato real.

## 5. Modelo de información

| Entidad | Servicio | Datos principales |
|---|---|---|
| Usuario | MS-usuarios | ID, nombre, email, teléfono, rol |
| Credencial | MS-seguridad | usuarioId, email, hash de contraseña, rol, estado |
| RefreshToken | MS-seguridad | hash de token, credencial, vencimiento, revocación |
| Producto | MS-productos | ID, categoría, nombre, descripción, precio, stock, descuento, activo |
| Categoría | MS-productos | ID, nombre, grupo, descripción, imagen, activo |
| Boleta | MS-pedidos | ID, usuario, cliente, email, tipo, total, estado |
| DetalleBoleta | MS-pedidos | producto, nombre histórico, cantidad, precio unitario |

Las bases de datos están separadas por servicio; las referencias entre servicios
se representan mediante IDs y llamadas REST/Feign, no claves foráneas entre bases.

## 6. Reglas y límites conocidos

- Una compra se registra como boleta; no procesa un pago real.
- La disponibilidad se comprueba, pero el inventario no se reserva ni descuenta.
- La creación de perfil y credencial no es una transacción distribuida.
- El bootstrap de ADMIN está desactivado por defecto y requiere configuración temporal.
- Los permisos del frontend mejoran la navegación, pero la autorización efectiva se repite en backend.

## 7. Arquitectura y referencias

React → Gateway (`5050`) → Seguridad (`8082`), Usuarios (`8084`),
Productos (`8085`) y Pedidos/Boletas (`8088`); Eureka (`8761`) realiza
descubrimiento de servicios. Pedidos consulta Productos por Feign.

Para contratos y recorrido de ejecución, consultar
[API e integración](./API_E_INTEGRACION_GMOON.md) y
[manual de usuario](./MANUAL_USUARIO_GMOON.md).
