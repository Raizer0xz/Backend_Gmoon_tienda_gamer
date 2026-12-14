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
cd MS-eureka-server
.\mvnw.cmd test

cd ..\MS-gateway
.\mvnw.cmd test

cd ..\MS-usuarios
.\mvnw.cmd test

cd ..\MS_gateway_security
.\mvnw.cmd test

cd ..\MS-productos
.\mvnw.cmd test

cd ..\MS-pedidos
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

- Frontend: 52 pruebas Vitest aprobadas en 17 archivos.
- Cobertura frontend: 31,31 % de líneas (325/1038).
- Build, lint React y respuesta HTTP 200 del servidor Vite: aprobados.
- Suites Java verificadas: 153 pruebas aprobadas entre los seis servicios.
- El intento de arranque de Eureka desde el depurador Java fallo durante la compilacion Maven.
- MySQL80 y Docker Desktop estaban detenidos; MySQL (3306) y Eureka (8761) no respondian.
- No se pudo validar una sesion integrada en vivo. Ademas, algunas pruebas de contexto registraron advertencias porque H2 no acepto DDL `engine=InnoDB`; las suites pasaron, pero eso no valida el esquema productivo MySQL.

## Documentos de entrega

- [Documentacion completa del proyecto (DOCX)](./Gmoon_Documentacion_Proyecto.docx)
- [Matrices del proyecto (Excel)](./Gmoon_Matrices_Proyecto.xlsx)
- [ERS](./ERS_GMOON.md)
- [Manual de usuario](./MANUAL_USUARIO_GMOON.md)
- [API e integración](./API_E_INTEGRACION_GMOON.md)
- [Guía de arquitectura y defensa](./GUIA_ESTUDIO_GMOON_PUNTOS_1_A_6.md)
- [Enlaces Postman/Swagger](./ENLACES_POSTMAN_SWAGGER_GMOON.txt)
- [Cobertura del frontend](../../Gmoon-tienda-gamer/frontend/TESTING.md)
