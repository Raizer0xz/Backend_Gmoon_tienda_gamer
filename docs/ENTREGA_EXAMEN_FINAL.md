# Entrega del examen final - Gmoon

## Resumen

Gmoon mantiene una arquitectura de microservicios Spring Boot y un frontend React.
La rama `examen-final` contiene los ajustes de entrega separados de `develop`.

## Roles

| Rol | Acceso frontend | Autorizacion backend |
|---|---|---|
| ADMIN | Panel administrativo | Operaciones privilegiadas y asignacion de roles |
| VENDEDOR | Panel de vendedor | Gestion de productos y pedidos |
| CLIENTE | Tienda y compras | Registro, consulta propia y pedidos |

## Seguridad

- JWT de acceso.
- Refresh token rotativo almacenado como hash y entregado mediante cookie HttpOnly.
- Endpoint `POST /auth/refresh` para renovar el JWT.
- Restauracion de sesion al recargar.
- Restricciones de rutas por rol en React.
- Bootstrap administrativo activado solamente con variables de entorno temporales.

## Ejecutar pruebas

```powershell
cd MS-usuarios
.\mvnw.cmd test

cd ..\MS_gateway_security
.\mvnw.cmd test
```

Desde el frontend:

```powershell
cd C:\Users\Raizer\Desktop\Gmoon-tienda-gamer\frontend
npm run test:run
npm run build
npm run lint
```

Las pruebas Spring usan H2, y no requieren MySQL, Eureka ni servicios externos para cargar el contexto.
Para ejecutar la aplicacion completa se deben iniciar MySQL, Eureka y los microservicios correspondientes.

## Bootstrap administrativo

El perfil ADMIN se crea primero desde `MS-usuarios` mediante el runner condicional.
Las credenciales se crean despues desde `MS_gateway_security`, validando ID, email y rol.
No se deben guardar contrasenas ni JWT secretos en el repositorio.

Consulte `MS_gateway_security/README.md` para los comandos exactos con variables temporales.

## Resultados actuales

- Frontend: 46 pruebas Vitest aprobadas en 13 archivos.
- Build React: aprobado.
- MS-usuarios: suite Maven aprobada con contexto H2.
- MS_gateway_security: suite Maven aprobada con contexto H2.
