import java.lang.reflect.Modifier;
import java.util.List;

import iteso.libs.compras.Carrito;
import iteso.libs.compras.Cliente;
import iteso.libs.compras.Compra;
import iteso.libs.excepciones.DatoInvalidoException;
import iteso.libs.excepciones.ProductoNoEncontradoException;
import iteso.libs.inventario.Inventario;
import iteso.libs.productos.*;

/**
 * Pruebas basicas del modulo de productos e inventario (README, seccion 8).
 * No usa bibliotecas externas: cada verificacion imprime OK o FALLA.
 */
public class PruebasInventario {

	private static int total = 0;
	private static int correctas = 0;

	// Interfaz funcional propia para poder pasar como lambda codigo que lanza excepciones checked
	private interface Accion {
		void ejecutar() throws Exception;
	}

	private static void verificar(String descripcion, boolean condicion) {
		total++;
		if (condicion) {
			correctas++;
			System.out.println("OK     " + descripcion);
		} else {
			System.out.println("FALLA  " + descripcion);
		}
	}

	private static void verificarExcepcion(String descripcion, Class<? extends Exception> esperada, Accion accion) {
		try {
			accion.ejecutar();
			verificar(descripcion + " (no lanzo excepcion)", false);
		} catch (Exception e) {
			verificar(descripcion, esperada.isInstance(e));
		}
	}

	public static void main(String[] args) throws Exception {
		Inventario inventario = new Inventario();

		// Crear un producto de cada tipo
		Videojuego juego = new Videojuego(1, "Halo Infinite", 899.0, 10, Plataforma.XBOX, Genero.ACCION);
		Consola consola = new Consola(2, "PlayStation 5", 11999.0, 3, "Sony", 825);
		Accesorio control = new Accesorio(3, "Control Pro", 1299.5, 5, TipoAccesorio.CONTROL,
				Plataforma.NINTENDO_SWITCH);

		verificar("Se crea un videojuego", juego.getPlataforma() == Plataforma.XBOX && juego.getGenero() == Genero.ACCION);
		verificar("Se crea una consola", consola.getMarca().equals("Sony") && consola.getAlmacenamientoGB() == 825);
		verificar("Se crea un accesorio", control.getTipoAccesorio() == TipoAccesorio.CONTROL
				&& control.getCompatibilidad() == Plataforma.NINTENDO_SWITCH);

		// Polimorfismo: cada subtipo responde distinto al mismo mensaje
		Producto[] productos = { juego, consola, control };
		verificar("getTipo es polimorfico", productos[0].getTipo().equals("Videojuego")
				&& productos[1].getTipo().equals("Consola") && productos[2].getTipo().equals("Accesorio"));
		verificar("toString muestra los datos", juego.toString().contains("Halo Infinite")
				&& juego.toString().contains("899.00") && juego.toString().contains("Xbox"));

		// Registrar mas de un producto
		inventario.registrarProducto(juego);
		inventario.registrarProducto(consola);
		inventario.registrarProducto(control);
		verificar("Se registran varios productos", inventario.getProductos().size() == 3);

		// Busquedas
		verificar("Buscar por ID existente", inventario.buscarPorId(2) == consola);
		verificarExcepcion("Buscar ID inexistente lanza ProductoNoEncontradoException",
				ProductoNoEncontradoException.class, () -> inventario.buscarPorId(99));
		List<Producto> encontrados = inventario.buscarPorNombre("halo");
		verificar("Buscar por nombre sin distinguir mayusculas", encontrados.size() == 1 && encontrados.get(0) == juego);
		verificar("Buscar por nombre sin coincidencias regresa lista vacia",
				inventario.buscarPorNombre("Zelda").isEmpty());

		// Validaciones de datos
		verificarExcepcion("No se permite precio negativo", DatoInvalidoException.class,
				() -> new Videojuego(4, "FIFA", -1, 1, Plataforma.PC, Genero.DEPORTES));
		verificarExcepcion("No se permite precio NaN", DatoInvalidoException.class, () -> juego.setPrecio(Double.NaN));
		verificar("Un precio rechazado no se guarda", juego.getPrecio() == 899.0);
		verificarExcepcion("No se permiten existencias negativas", DatoInvalidoException.class,
				() -> juego.setExistencias(-5));
		verificarExcepcion("No se permite nombre vacio", DatoInvalidoException.class,
				() -> new Consola(5, "   ", 100, 1, "Nintendo", 0));
		verificarExcepcion("No se permite nombre null", DatoInvalidoException.class,
				() -> new Consola(5, null, 100, 1, "Nintendo", 0));
		verificarExcepcion("No se permite plataforma null", DatoInvalidoException.class,
				() -> new Videojuego(6, "Doom", 500, 1, null, Genero.TERROR));
		verificarExcepcion("No se permite ID cero o negativo", DatoInvalidoException.class,
				() -> new Accesorio(0, "Audifonos", 300, 1, TipoAccesorio.AUDIFONOS, Plataforma.PC));
		verificarExcepcion("No se permiten IDs duplicados", DatoInvalidoException.class,
				() -> inventario.registrarProducto(new Videojuego(1, "Otro", 100, 1, Plataforma.PC, Genero.CARRERAS)));
		verificar("El duplicado no se agrego", inventario.getProductos().size() == 3);
		verificarExcepcion("No se permite registrar null", DatoInvalidoException.class,
				() -> inventario.registrarProducto(null));
		Consola recortada = new Consola(7, "  Switch 2  ", 8999, 2, "Nintendo", 256);
		verificar("El nombre se guarda sin espacios sobrantes", recortada.getNombre().equals("Switch 2"));

		// Existencias y precio desde el inventario
		verificar("Consultar existencias", inventario.consultarExistencias(1) == 10);
		inventario.actualizarExistencias(1, -4);
		verificar("Actualizar existencias (salida)", inventario.consultarExistencias(1) == 6);
		inventario.actualizarExistencias(1, 10);
		verificar("Actualizar existencias (entrada)", inventario.consultarExistencias(1) == 16);
		verificarExcepcion("Actualizar no puede dejar existencias bajo cero", DatoInvalidoException.class,
				() -> inventario.actualizarExistencias(2, -4));
		verificar("Las existencias no cambian si la operacion falla", inventario.consultarExistencias(2) == 3);
		inventario.modificarPrecio(3, 999.0);
		verificar("Modificar precio", inventario.buscarPorId(3).getPrecio() == 999.0);
		verificarExcepcion("Modificar precio de ID inexistente", ProductoNoEncontradoException.class,
				() -> inventario.modificarPrecio(99, 10));

		// Comprobar unidades antes de una compra
		verificar("Hay existencias suficientes", inventario.hayExistencias(2, 3));
		verificar("No hay existencias suficientes", !inventario.hayExistencias(2, 4));
		verificar("Cantidad cero o negativa no es una compra valida", !inventario.hayExistencias(2, 0));

		// Encapsulamiento de la coleccion
		verificarExcepcion("getProductos no permite modificar la lista", UnsupportedOperationException.class,
				() -> inventario.getProductos().add(recortada));

		verificarExcepcion("buscarPorNombre vacio tambien es de solo lectura", UnsupportedOperationException.class,
				() -> inventario.buscarPorNombre("").add(recortada));

		// Los setters validados son final: una subclase no puede saltarse la validacion
		verificar("Los setters de Producto son final",
				Modifier.isFinal(Producto.class.getMethod("setNombre", String.class).getModifiers())
						&& Modifier.isFinal(Producto.class.getMethod("setPrecio", double.class).getModifiers())
						&& Modifier.isFinal(Producto.class.getMethod("setExistencias", int.class).getModifiers()));

		// equals, hashCode y compareTo
		Videojuego mismoId = new Videojuego(1, "Copia", 1, 1, Plataforma.PC, Genero.AVENTURA);
		verificar("equals compara por ID", juego.equals(mismoId) && juego.hashCode() == mismoId.hashCode());
		verificar("compareTo ordena por nombre", control.compareTo(juego) < 0 && juego.compareTo(consola) < 0);

		// Integracion con el modulo de compras (Manuel Sebastian Reyes Campos)
		Carrito carrito = new Carrito();
		Videojuego caro = new Videojuego(30, "Juego caro", 1000, 5, Plataforma.PC, Genero.ACCION);
		carrito.agregarProducto(caro, 1);
		verificar("Sin descuento debajo de $2000", carrito.calcularDescuento() == 0);
		carrito.agregarProducto(caro, 1);
		verificar("10% de descuento desde $2000", carrito.calcularDescuento() == 200.0);
		verificar("Montos con dos decimales", carrito.getDetalles().get(0).toString().endsWith("$2000.00"));
		verificar("Una cantidad enorme no desborda el carrito",
				!carrito.agregarProducto(caro, Integer.MAX_VALUE) && carrito.calcularSubtotal() == 2000);
		verificarExcepcion("No se permite cliente con correo invalido", DatoInvalidoException.class,
				() -> new Cliente(1, "Ana", "sin-arroba"));
		Cliente ana = new Cliente(1, "Ana", "ana@iteso.mx");
		caro.setExistencias(1);
		verificar("No se confirma una compra sin existencias", !new Compra(ana, carrito).confirmarCompra());
		caro.setExistencias(5);
		Compra compra = new Compra(ana, carrito);
		verificar("Una compra fallida no gasta numero de compra",
				compra.confirmarCompra() && compra.getId() == 1 && caro.getExistencias() == 3);

		System.out.println("\nCatalogo ordenado por nombre:");
		inventario.mostrarProductos();

		System.out.println("\nPruebas: " + correctas + "/" + total + " correctas");
		if (correctas != total) {
			System.exit(1);
		}
	}
}
