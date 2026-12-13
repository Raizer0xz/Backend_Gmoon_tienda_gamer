# Manual de usuario - Tienda Gmoon

## 1. Requisitos para abrir la tienda

Se requiere el frontend, el Gateway y los servicios backend conectados a sus
bases de datos. En el entorno local habitual:

1. Iniciar MySQL con las bases de datos configuradas en cada microservicio.
2. Iniciar Eureka en `http://localhost:8761`.
3. Iniciar Seguridad, Usuarios, Productos y Pedidos.
4. Iniciar Gateway en `http://localhost:5050`.
5. Desde `Gmoon-tienda-gamer/frontend`, ejecutar `npm install` una vez y luego
   `npm run dev`. Abrir `http://localhost:5173`.

Los valores de entorno se describen en los archivos `.env.example` y en la
configuración de cada servicio. No copiar secretos de ejemplo a producción.

## 2. Visitante

- Usa Inicio, Productos, Ofertas y Blog para explorar el contenido.
- Abre un producto para ver sus detalles.
- Usa la búsqueda y navegación para encontrar productos.
- Desde “Crear cuenta”, ingresa nombre, correo y contraseña. Los errores se
  muestran junto al campo correspondiente.
- Si el backend rechaza el registro, la interfaz informa el error; no confirma
  una cuenta que no se haya creado.

## 3. Cliente

1. Inicia sesión con el correo y contraseña registrados.
2. Agrega productos al carrito y ajusta cantidades.
3. Abre el carrito y continúa al checkout.
4. Confirma la compra de demostración. No ingreses datos de tarjeta: no hay
   cobro real.
5. Consulta el historial en “Mis compras”.

La aplicación conserva el carrito en el navegador. Si una boleta falla, el
carrito se mantiene. Al recargar, la app intenta restaurar la sesión usando una
cookie HttpOnly; el JWT de acceso se mantiene en memoria.

## 4. Vendedor

Inicia sesión con una cuenta VENDEDOR. La ruta `/vendedor` permite consultar el
catálogo y boletas según los permisos del Gateway. No puede administrar el
catálogo ni crear boletas desde las operaciones reservadas a ADMIN/CLIENTE.

## 5. Administrador

Inicia sesión con una cuenta ADMIN. El panel `/admin` ofrece administración de
productos, categorías, usuarios y cuentas según los permisos del backend.

Para una instalación nueva, un operador debe crear/verificar el perfil ADMIN y
sus credenciales usando el procedimiento seguro documentado en
[MS_gateway_security/README.md](../MS_gateway_security/README.md). El proceso
de bootstrap es de operación inicial; no es una pantalla pública de registro.

## 6. Sesión y errores comunes

- **Sesión expirada:** si la renovación no es válida, vuelve a iniciar sesión.
- **Backend no disponible:** espera a que el equipo técnico restaure los
  servicios; no repitas una compra hasta verificar si la boleta se registró.
- **Producto sin stock o precio actualizado:** revisa el catálogo y vuelve a
  intentar con los datos vigentes.
- **Acceso denegado:** inicia sesión con el rol autorizado. Ocultar una ruta en
  React no concede permisos al servidor.
- **Cerrar sesión:** usa “Cerrar sesión”; el backend revoca la cookie de refresh.

## 7. Soporte y límites

La compra actual es demostrativa: no existe integración de pago, reserva ni
descuento de inventario. Para ayuda técnica, entrega el mensaje de error y la
hora aproximada, pero nunca envíes contraseñas, JWT ni cookies.
