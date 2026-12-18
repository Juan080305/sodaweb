# SodaWeb

Sistema web de menú y gestión de pedidos para retiro en una soda local.

**Curso:** Aplicaciones Web y Patrones · Universidad Fidélitas · Grupo 10
**Profesor:** Wilberth Molina Pérez
**Equipo inicial:** Juan José Tijerino · Julián Miranda · Miranda M. · José Sancho
**Entrega final:** Juan José Tijerino (único integrante del equipo que continúa en el curso)

## Descripción
Aplicación web responsiva para que los clientes consulten el menú por categorías, armen su pedido y lo confirmen para retirarlo en el local, eligiendo el método de pago al retirar (efectivo, SINPE Móvil o tarjeta). El encargado gestiona los pedidos y sus estados; el administrador gestiona productos, categorías y alertas de stock.

## Tecnologías
- Java 21 + Spring Boot 3.5 (Spring MVC, Spring Data JPA / Hibernate, Bean Validation)
- Thymeleaf con fragmentos reutilizables e internacionalización (español / inglés)
- Bootstrap 5, Font Awesome y jQuery por medio de webjars
- MySQL 8
- Spring Security con usuarios, roles y contraseñas cifradas (BCrypt)
- Tareas programadas de Spring (`@EnableScheduling` y `@Scheduled`) para el cierre diario automático
- Lombok
- Maven (NetBeans)

## Requisitos de ejecución
1. **JDK 21** y **MySQL 8** instalados.
2. En MySQL Workbench ejecutar `sql/creaTablas.sql`. El script crea la base `sodaweb`, el usuario `usuario_sodaweb` (clave `Soda_Clave.`), las tablas y datos de prueba del menú.
3. Abrir el proyecto en NetBeans (*File → Open Project*), hacer **Clean and Build** y ejecutar `SodaWebApplication`.
4. Abrir `http://localhost` (puerto 80, igual que en clase). Si el puerto está ocupado, cambiar `server.port` en `application.properties`.
5. Las imágenes se registran como URL en la nube (no hay imágenes locales). Si un producto no tiene imagen, se muestra un ícono.

## Estructura (MVC)
```
com.sodaweb
├── ProjectConfig          → plantillas, idioma, messageSource y seguridad (SecurityFilterChain)
├── domain                 → Categoria, Producto, Pedido, DetallePedido, Item (carrito), Proveedor, Usuario, Rol, Ruta, CierreDiario
├── repository             → interfaces JpaRepository con consultas derivadas y JPQL
├── service                → reglas de negocio con @Transactional
└── controller             → Index, Categoria, Producto, Carrito, Pedido, Proveedor, Usuario y CierreDiario
templates
├── general/fragmentos     → head, header, footer, mostrarToast, confirmarEliminar
├── menu, carrito, pedido, producto, categoria, proveedor, usuario, cierre → fragmentos.html + vistas
└── error.html             → página de error con el diseño del sitio
```

## Rutas principales
| Ruta | Rol | Historia |
|---|---|---|
| `/` y `/menu/{idCategoria}` | Cliente | HU-01 |
| `/menu/producto/{idProducto}` | Cliente | HU-02 |
| `/carrito/listado` | Cliente | HU-03, HU-04 |
| `/pedido/recibido/{idPedido}` | Cliente | HU-04 |
| `/pedido/listado`, `/pedido/detalle/{idPedido}` | Encargado | HU-05, HU-06 |
| `/producto/listado` | Administrador | HU-07, HU-08, HU-10 |
| `/producto/alertas` | Administrador | HU-12 |
| `/categoria/listado` | Administrador | HU-09, HU-11 |
| `/proveedor/listado` | Administrador | HU-13 |
| `/usuario/listado`, `/login` | Administrador / Personal | HU-14 |
| `/cierre/listado`, `/cierre/generar` | Administrador | Cierre diario (investigación) |

## Estado de la entrega final
Las 14 historias de usuario del backlog están implementadas, más la funcionalidad de investigación adicional.

| ID | Historia | Estado |
|---|---|---|
| HU-01 | Consultar el menú digital por categorías | ✅ Implementada |
| HU-02 | Ver el detalle de un producto (agotado no se puede agregar) | ✅ Implementada |
| HU-03 | Agregar productos al carrito y modificar cantidades | ✅ Implementada |
| HU-04 | Confirmar pedido para retiro con nombre, teléfono y método de pago | ✅ Implementada |
| HU-05 | Visualizar los pedidos nuevos y sus detalles (solo encargado) | ✅ Implementada |
| HU-06 | Actualizar el estado de los pedidos sin retroceder | ✅ Implementada |
| HU-07 | Registrar y actualizar productos, precios y disponibilidad | ✅ Implementada |
| HU-08 | Registrar productos (AF-01) | ✅ Implementada |
| HU-09 | Registrar categoría (AF-02) | ✅ Implementada |
| HU-10 | Modificar productos con búsqueda por nombre y categoría (AF-03) | ✅ Implementada |
| HU-11 | Modificar categoría (AF-04) | ✅ Implementada |
| HU-12 | Alerta de stock con mínimo y tipo de alerta (AF-05) | ✅ Implementada |
| HU-13 | Proveedores con búsqueda por nombre (AF-06) | ✅ Implementada |
| HU-14 | Roles de usuario e inicio de sesión (AF-07) | ✅ Implementada |
| Investigación | Cierre diario automático de pedidos con `@Scheduled` | ✅ Implementada |

### Base de datos (10 tablas)
`categoria`, `producto`, `proveedor`, `pedido`, `detalle_pedido`, `cierre_diario`, `usuario`, `rol`, `usuario_rol` y `ruta`.
Las tablas transaccionales son `pedido` y `detalle_pedido`: cada pedido confirmado se guarda con su detalle en una sola
transacción y rebaja las existencias. `cierre_diario` guarda el resumen de cada día.

### Temas del curso integrados
1. Spring Boot con arquitectura MVC (controller, service, repository, domain y vistas).
2. Thymeleaf con fragmentos reutilizables (encabezado, pie, mensajes y ventanas de confirmación).
3. Bootstrap por medio de webjars (diseño responsive, tablas, formularios y modales).
4. Hibernate/JPA con relaciones `@ManyToOne` y `@OneToMany`.
5. CRUD de productos, categorías, proveedores y usuarios.
6. Consultas derivadas, JPQL y SQL nativa (menú, búsquedas, alertas de stock y cierre diario).
7. Spring Security con usuarios, roles y rutas leídos de la base de datos.
8. Carrito de compras en la sesión y registro transaccional del pedido.
9. Internacionalización en español e inglés.

### Investigación adicional: cierre diario automático
Spring permite ejecutar métodos de forma automática según un horario con `@EnableScheduling` y `@Scheduled`.
`CierreDiarioService` usa una expresión *cron* (`sodaweb.cierre.cron` en `application.properties`, por defecto todos
los días a las 4:30 p.m., media hora después del cierre de la soda) para registrar en `cierre_diario` cuántos pedidos
hubo, cuántos se entregaron, cuántos quedaron sin retirar y el total vendido. Así la propietaria tiene el resumen de
cada día sin hacerlo a mano. Si la soda cierra antes, el administrador puede generar el cierre con un botón en
`/cierre/listado`; el sistema no permite dos cierres para la misma fecha.

## Usuarios de prueba
| Usuario | Clave | Rol | Puede entrar a |
|---|---|---|---|
| `admin` | `admin123` | Administrador (y encargado) | Productos, categorías, alertas, proveedores, usuarios, cierres y pedidos |
| `encargado` | `encargado123` | Encargado | Pedidos de hoy |

Los permisos de cada ruta se leen de la tabla `ruta` (Spring Security). El menú, el carrito y la confirmación del pedido son públicos.

## Pruebas funcionales
| Caso | Resultado obtenido |
|---|---|
| Agregar un producto agotado | El botón está deshabilitado y no se agrega |
| Confirmar pedido sin teléfono | Se muestra el mensaje de validación y no se guarda |
| Confirmar pedido válido | Se guarda pedido y detalle, bajan las existencias y se muestra el código |
| Encargado entra a `/cierre/listado` | Se muestra la página de acceso denegado |
| Avanzar un pedido entregado | Se informa que el pedido ya fue entregado |
| Cambiar el idioma a inglés | Menú, botones y mensajes cambian a inglés |
| Generar dos cierres el mismo día | Se rechaza el segundo cierre |
| Abrir una dirección inexistente | Se muestra la página de error con el código 404 |

## Trabajo por ramas
Ver [ACUERDO_RAMAS.md](ACUERDO_RAMAS.md). Cada historia se trabaja en una rama `feature/...` y se integra a `develop` por Pull Request revisado por otro integrante.

## Artículo científico
El artículo en formato IEEE con el proceso, los resultados y las conclusiones del proyecto está en
[`docs/Articulo_IEEE_SodaWeb.pdf`](docs/Articulo_IEEE_SodaWeb.pdf).
