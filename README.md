# Tienda de Videojuegos — Proyecto Integrador POO

Proyecto Eclipse `TiendaVideojuegos` (Java 17 o superior, sin bibliotecas externas).

## Cómo abrirlo y probarlo

1. Eclipse → *File → Import → Existing Projects into Workspace* → seleccionar la carpeta del repo.
2. Ejecutar `Principal` (*Run As → Java Application*) para usar la tienda desde la consola.
3. Ejecutar `PruebasInventario` para las pruebas del inventario y del carrito. Debe terminar con `Pruebas: 44/44 correctas`.

Ejecutable ya compilado (Java 17 o superior). Es un programa de consola: en Windows, doble clic en **`ejecutar.bat`** (no en el `.jar`, que con doble clic abre sin consola y no se ve nada), o desde una terminal:

```bash
java -jar TiendaVideojuegos.jar
```

Compilar y regenerar el `.jar` desde terminal:

```bash
javac -encoding UTF-8 -d bin src/*.java src/iteso/libs/*/*.java
java -cp bin PruebasInventario
jar --create --file TiendaVideojuegos.jar --main-class Principal -C bin .
```

## Menú de `Principal`

Al iniciar carga un catálogo de 8 productos y pide nombre y correo del cliente.

| Opción | Acción | Usa |
|---|---|---|
| 1 | Ver catálogo (ordenado por nombre) | `Inventario.mostrarProductos` |
| 2 | Buscar producto por nombre | `Inventario.buscarPorNombre` |
| 3 | Agregar producto al carrito | `Inventario.buscarPorId`, `Carrito.agregarProducto` |
| 4 | Ver carrito (con descuento de 10% desde $2000) | `Carrito.mostrarCarrito` |
| 5 | Quitar producto del carrito | `Carrito.eliminarProducto` |
| 6 | Confirmar compra e imprimir ticket | `Compra.confirmarCompra`, `Compra.mostrarTicket` |
| 7 | [Admin] Registrar producto | `Inventario.registrarProducto` + enums |
| 8 | [Admin] Modificar precio | `Inventario.modificarPrecio` |
| 9 | [Admin] Actualizar existencias | `Inventario.actualizarExistencias` |
| 0 | Salir | |

## Estructura

Como en los ejemplos de clase, las clases reutilizables van en paquetes `iteso.libs.<lo que hacen>` y en el paquete por defecto (`src/`) solo queda la clase con el `main`.

```text
src/
├── Principal.java                 main: menú de la tienda (integra ambos módulos)
├── PruebasInventario.java         main: pruebas básicas del inventario
└── iteso/libs/
    ├── productos/
    │   ├── Producto.java          clase abstracta base (id, nombre, precio, existencias)
    │   ├── Videojuego.java        + Plataforma, Genero
    │   ├── Consola.java           + marca, almacenamientoGB (0 = no aplica)
    │   ├── Accesorio.java         + TipoAccesorio, compatibilidad (Plataforma)
    │   ├── Plataforma.java        enum: PC, PLAYSTATION, XBOX, NINTENDO_SWITCH
    │   ├── Genero.java            enum: ACCION, AVENTURA, DEPORTES, CARRERAS, TERROR
    │   └── TipoAccesorio.java     enum: CONTROL, AUDIFONOS, CARGADOR, ALMACENAMIENTO, OTRO
    ├── inventario/
    │   └── Inventario.java        catálogo y existencias (ArrayList<Producto>)
    ├── compras/                   Integrante 2
    │   ├── Descontable.java       interfaz: calcularDescuento()
    │   ├── Carrito.java           implements Descontable; ArrayList<DetalleCompra>
    │   ├── DetalleCompra.java     producto + cantidad + subtotal
    │   ├── Compra.java            confirma la compra, descuenta existencias, imprime ticket
    │   └── Cliente.java           id, nombre, correo
    └── excepciones/
        ├── DatoInvalidoException.java
        └── ProductoNoEncontradoException.java
```

Imports que usa el módulo de compras:

```java
import iteso.libs.productos.*;
import iteso.libs.inventario.Inventario;
import iteso.libs.excepciones.*;
```

El código del Integrante 2 llegó en el paquete `proyecto`; al integrarlo solo se cambió la línea `package`, se agregaron los imports de arriba y `throws DatoInvalidoException` en `Compra.confirmarCompra()` (porque `setExistencias` valida). El original está en el commit *"Agregar modulo de compras del Integrante 2 (archivos originales sin cambios)"*. Después se corrigió: montos con dos decimales, constantes `MONTO_MINIMO_DESCUENTO` y `PORCENTAJE_DESCUENTO` en `Carrito`, validación de nombre y correo en `Cliente`, y `Compra` solo gasta número de compra cuando se confirma.

## Contrato para el Integrante 2 (compras)

Ambas excepciones son *checked* (`extends Exception`): hay que atraparlas con `try/catch` o declararlas con `throws`. Todos los métodos de `Inventario` que reciben un `id` lanzan `ProductoNoEncontradoException` si ese ID no existe. Los setters de `Producto` son `final`, así que ninguna subclase puede saltarse la validación.

### `Producto` (y sus subclases)

| Método | Descripción |
|---|---|
| `int getId()` | Identificador único (no cambia). |
| `String getNombre()` | Nombre. |
| `double getPrecio()` | Precio actual. |
| `int getExistencias()` | Unidades disponibles. |
| `void setPrecio(double precio)` | `DatoInvalidoException` si es negativo, NaN o infinito. |
| `void setExistencias(int cantidad)` | `DatoInvalidoException` si es negativo. |
| `void setNombre(String nombre)` | `DatoInvalidoException` si es `null` o vacío; guarda el nombre sin espacios sobrantes. |
| `String getTipo()` | `"Videojuego"`, `"Consola"` o `"Accesorio"`. |
| `String toString()` | Línea lista para mostrar en pantalla. |

### `Inventario`

| Método | Descripción |
|---|---|
| `void registrarProducto(Producto p)` | `DatoInvalidoException` si es `null` o el ID ya existe. |
| `List<Producto> getProductos()` | Catálogo de **solo lectura** (vista en vivo: no registrar productos mientras se recorre). |
| `void mostrarProductos()` | Imprime el catálogo ordenado por nombre. |
| `Producto buscarPorId(int id)` | `ProductoNoEncontradoException` si no existe. |
| `List<Producto> buscarPorNombre(String texto)` | Coincidencia parcial, sin distinguir mayúsculas, ordenada por nombre. Lista vacía (de solo lectura) si no hay. |
| `int consultarExistencias(int id)` | Unidades del producto. |
| `void modificarPrecio(int id, double precio)` | `DatoInvalidoException` si el precio no es válido. |
| `void actualizarExistencias(int id, int cambio)` | `cambio` positivo = entrada, negativo = venta. Si quedaría bajo cero lanza `DatoInvalidoException` y **no cambia nada**. |
| `boolean hayExistencias(int id, int cantidad)` | `true` si `cantidad > 0` y hay unidades suficientes. |

Ejemplo de uso al confirmar una compra:

```java
try {
    if (inventario.hayExistencias(id, cantidad)) {
        Producto p = inventario.buscarPorId(id);
        inventario.actualizarExistencias(id, -cantidad);
        System.out.println("Vendido: " + p.getNombre() + " x" + cantidad + " = $" + p.getPrecio() * cantidad);
    } else {
        System.out.println("No hay unidades suficientes");
    }
} catch (ProductoNoEncontradoException e) {
    System.out.println(e.getMessage());
} catch (DatoInvalidoException e) {
    System.out.println(e.getMessage());
}
```

## Competencias de la rúbrica cubiertas

| Competencia | Dónde |
|---|---|
| Herencia | `Videojuego`, `Consola`, `Accesorio` extienden `Producto` (abstracta). |
| Polimorfismo | `getTipo()` abstracto y `toString()` sobrescrito en cada subtipo; `Inventario` trabaja con `Producto`. |
| Interfaces | `Carrito implements Descontable`; `Producto implements Comparable<Producto>`; interfaz funcional `Accion` en las pruebas. |
| Enumeraciones | `Plataforma`, `Genero`, `TipoAccesorio` (con constructor y atributo). |
| Excepciones | `DatoInvalidoException`, `ProductoNoEncontradoException` en `iteso.libs.excepciones`. |
| Paquetes | `iteso.libs.productos`, `iteso.libs.inventario`, `iteso.libs.compras`, `iteso.libs.excepciones`; solo las clases con `main` en el paquete por defecto. |
| Contenedores genéricos | `ArrayList<Producto>`, `ArrayList<DetalleCompra>`, `List<Producto>`; métodos genéricos `validarNoNulo<T>` y `Principal.elegir<E extends Enum<E>>`. |
| Investigado por cuenta propia | Streams y lambdas (`stream().filter().sorted().toList()`, `System.out::println`), `Collections.unmodifiableList`, `String.format` con `Locale`, `switch` con flechas y multi-catch en `Principal`. |
