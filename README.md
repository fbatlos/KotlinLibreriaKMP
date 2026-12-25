# LeafRead

Aplicación de librería multiplataforma para **Android** y **escritorio**, hecha con Kotlin y Compose Multiplatform. Un único código compartido para las dos plataformas, conectado a una API REST propia.

Proyecto final de ciclo (TFG) de Francisco José Batista de los Santos.

![Pantalla de inicio en escritorio](docs/capturas/inicio.webp)

| Catálogo en modo oscuro | Ficha del libro |
|---|---|
| ![Catálogo con filtros y favoritos](docs/capturas/catalogo-oscuro.webp) | ![Ficha de Drácula con libros parecidos](docs/capturas/ficha.webp) |
| **Cesta con el total y el envío** | **Pedidos** |
| ![Cesta con el resumen al lado](docs/capturas/cesta.webp) | ![Lista de pedidos pagados](docs/capturas/pedidos-oscuro.webp) |

**El mismo código en una pantalla de móvil**

<p>
  <img src="docs/capturas/movil-catalogo.webp" width="240" alt="Catálogo en dos columnas">
  <img src="docs/capturas/movil-ficha-oscuro.webp" width="240" alt="Ficha del libro en modo oscuro">
  <img src="docs/capturas/movil-cesta.webp" width="240" alt="Cesta con el resumen debajo">
</p>

<sub>Las opiniones que trae el catálogo son datos de demostración, con usuarios inventados. Catálogo real; usuario, cesta y pedidos de ejemplo. Las vistas de móvil están generadas a 390 px de ancho.</sub>

## Qué hace

**Usuario**
- Registro, inicio de sesión y gestión del perfil con avatar.
- Catálogo con búsqueda, filtros por categoría, stock y precio, favoritos y ficha de detalle.
- Cesta y compra con direcciones de envío y pago con Stripe (en modo de prueba).
- Valoraciones de libros y listado de las propias.
- Tickets de compra y de dudas.

**Experiencia**
- Se adapta al ancho: menú fijo en escritorio y desplegable en móvil.
- Modo claro y oscuro, según el sistema o a elección.
- Siluetas de carga, aviso cuando el servidor gratuito está despertando y botón para reintentar si falla.

**Administrador**
- Gestión de libros (alta, edición y baja) y de su stock.
- Revisión de compras.
- Atención de los tickets de duda.

## Stack

| Capa | Tecnología |
|---|---|
| UI | Compose Multiplatform, Material 3 y tema propio |
| Lenguaje | Kotlin 2.1 |
| Arquitectura | MVVM con ViewModels compartidos (Moko MVVM) |
| Red | Ktor Client con `kotlinx.serialization` |
| Navegación | Rutas propias en `commonMain` con implementación por plataforma |
| Imágenes | Coil (Android) y Kamel (escritorio) |
| Seguridad | Autenticación con JWT contra el backend |
| Pruebas | `kotlin.test` con Ktor MockEngine (37 tests) y Compose UI Test en Android |
| Backend | [API_TFG_Libreria](https://github.com/fbatlos/API_TFG_Libreria): Spring Boot, Kotlin y MongoDB |
| Prototipo | [Figma](https://www.figma.com/design/d5yVnbsP0XTDM58yEqbFN6/Figma-libreria?node-id=1-2&t=Oi1C7d9sEdZWQSqG-1) |

## Estructura

```
composeApp/src
├── commonMain          Lógica y pantallas compartidas
│   ├── BaseDeDatos     Cliente HTTP, DTOs y modelos
│   ├── Screens         Pantallas de usuario y de administrador
│   ├── ViewModel       Estado y lógica de cada pantalla
│   ├── theme           Colores, letras, espacios y formatos
│   └── NavController   Rutas de la aplicación
├── commonTest          Pruebas de la lógica compartida
├── androidMain         Actividad, navegación y piezas específicas de Android
├── desktopMain         Punto de entrada y piezas específicas de escritorio
└── androidInstrumentedTest   Pruebas de UI en dispositivo
```

El código específico de cada plataforma se resuelve con `expect`/`actual`, lo que mantiene casi toda la app en `commonMain`.

## Diagrama de flujo

![Diagrama de flujo](composeApp/imagenes/Diagramly_2025-06-10T19_12_08.751Z.png)

## Cómo ejecutarlo

Requisitos: JDK 17 o superior y, para Android, Android Studio con un emulador o un dispositivo.

```bash
git clone https://github.com/fbatlos/KotlinLibreriaKMP.git
cd KotlinLibreriaKMP

# Escritorio
./gradlew :composeApp:run

# Android: abre el proyecto en Android Studio y ejecuta la configuración composeApp
```

La app apunta por defecto a la API desplegada en Render (`BASE_URL` en `composeApp/src/commonMain/.../BaseDeDatos/API.kt`). Si la API está dormida, la primera petición puede tardar. Para usar tu propio backend, cambia esa constante y levanta [API_TFG_Libreria](https://github.com/fbatlos/API_TFG_Libreria).

Para generar instaladores de escritorio (`.msi`, `.dmg`, `.deb`): `./gradlew :composeApp:packageDistributionForCurrentOS`.

## Pruebas

```bash
./gradlew :composeApp:desktopTest
```

Son 37 pruebas que no necesitan servidor. Cubren, entre otras cosas:

- La confirmación del pago, con una API simulada: pagado, sin pagar, fallo al registrar el pedido y sesión caducada.
- Los estados de carga: fallo, reintento y lista vacía.
- Las reseñas: quién puede opinar, el resumen por estrellas, el orden, la edición y el borrado.
- Los gastos de envío, el total de los pedidos y el registro.
- El contraste de los colores en modo claro y oscuro.

Además hay una prueba de UI instrumentada en Android (`inicioSesionTest`) que valida el formulario de inicio de sesión:

![Resultado de la prueba de UI en Android](composeApp/imagenes/pruebaUI.png)

## Lo que aprendí

- Compartir lógica y pantallas entre Android y escritorio con Kotlin Multiplatform, y decidir qué debe ir por plataforma.
- Consumir una API con autenticación JWT desde un cliente multiplataforma y manejar sus errores.
- Diseñar un flujo completo de comercio: catálogo, carrito, direcciones, compras y roles de administración.
- Desplegar un backend en un servicio gratuito y convivir con sus limitaciones.

## Mejoras previstas

- Confirmar los pagos con un webhook de Stripe, para no depender de que la app siga abierta.
- Modo sin conexión en escritorio.
- Soporte multilenguaje.
- Mejor sistema de estadísticas para el administrador.
- Mover la URL de la API a configuración por entorno.

## Autor

**Francisco José Batista de los Santos**: desarrollador backend y full-stack junior.
GitHub: [@fbatlos](https://github.com/fbatlos)
