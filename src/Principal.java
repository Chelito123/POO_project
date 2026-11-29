import java.util.List;
import java.util.Scanner;

import iteso.libs.compras.Carrito;
import iteso.libs.compras.Cliente;
import iteso.libs.compras.Compra;
import iteso.libs.excepciones.DatoInvalidoException;
import iteso.libs.excepciones.ProductoNoEncontradoException;
import iteso.libs.inventario.Inventario;
import iteso.libs.productos.*;

/**
 * Menu principal de la tienda: une el modulo de productos e inventario
 * (Adrian Marcelo Ballesteros Herrera) con el modulo de carrito y compras
 * (Manuel Sebastian Reyes Campos).
 */
public class Principal {

	private static final int SALIR = 0;
	private static final int TIPO_VIDEOJUEGO = 1;
	private static final int TIPO_CONSOLA = 2;
	private static final int TIPO_ACCESORIO = 3;

	private static final Scanner ENTRADA = new Scanner(System.in);
	private static final Inventario INVENTARIO = new Inventario();
	private static final Carrito CARRITO = new Carrito();

	public static void main(String[] args) {
		try {
			cargarCatalogo();
		} catch (DatoInvalidoException e) {
			System.out.println("No se pudo cargar el catalogo: " + e.getMessage());
			return;
		}

		System.out.println("===== TIENDA DE VIDEOJUEGOS =====");
		Cliente cliente = null;
		while (cliente == null) {
			try {
				cliente = new Cliente(1, leerTexto("Nombre del cliente: "), leerTexto("Correo del cliente: "));
			} catch (DatoInvalidoException e) {
				System.out.println("Error: " + e.getMessage());
			}
		}

		int opcion;
		do {
			mostrarMenu();
			opcion = leerEntero("Opcion: ");
			try {
				switch (opcion) {
				case 1 -> INVENTARIO.mostrarProductos();
				case 2 -> buscarPorNombre();
				case 3 -> agregarAlCarrito();
				case 4 -> CARRITO.mostrarCarrito();
				case 5 -> quitarDelCarrito();
				case 6 -> confirmarCompra(cliente);
				case 7 -> registrarProducto();
				case 8 -> INVENTARIO.modificarPrecio(leerEntero("ID del producto: "), leerDouble("Nuevo precio: "));
				case 9 -> INVENTARIO.actualizarExistencias(leerEntero("ID del producto: "),
						leerEntero("Unidades a agregar (negativo para retirar): "));
				case SALIR -> System.out.println("Gracias por tu visita, " + cliente.getNombre() + ".");
				default -> System.out.println("Opcion no valida.");
				}
			} catch (ProductoNoEncontradoException | DatoInvalidoException e) {
				System.out.println("Error: " + e.getMessage());
			}
		} while (opcion != SALIR);
	}

	private static void mostrarMenu() {
		System.out.println();
		System.out.println("---------- MENU ----------");
		System.out.println("1. Ver catalogo");
		System.out.println("2. Buscar producto por nombre");
		System.out.println("3. Agregar producto al carrito");
		System.out.println("4. Ver carrito");
		System.out.println("5. Quitar producto del carrito");
		System.out.println("6. Confirmar compra");
		System.out.println("7. [Admin] Registrar producto");
		System.out.println("8. [Admin] Modificar precio");
		System.out.println("9. [Admin] Actualizar existencias");
		System.out.println("0. Salir");
	}

	private static void cargarCatalogo() throws DatoInvalidoException {
		INVENTARIO.registrarProducto(new Videojuego(1, "Halo Infinite", 899, 10, Plataforma.XBOX, Genero.ACCION));
		INVENTARIO.registrarProducto(new Videojuego(2, "Forza Horizon 5", 1199, 6, Plataforma.XBOX, Genero.CARRERAS));
		INVENTARIO.registrarProducto(new Videojuego(3, "EA Sports FC 26", 1399, 8, Plataforma.PLAYSTATION, Genero.DEPORTES));
		INVENTARIO.registrarProducto(new Videojuego(4, "Resident Evil 4", 799, 4, Plataforma.PC, Genero.TERROR));
		INVENTARIO.registrarProducto(new Consola(5, "PlayStation 5", 11999, 3, "Sony", 825));
		INVENTARIO.registrarProducto(new Consola(6, "Nintendo Switch 2", 8999, 2, "Nintendo", 256));
		INVENTARIO.registrarProducto(new Accesorio(7, "Control Pro", 1299, 5, TipoAccesorio.CONTROL,
				Plataforma.NINTENDO_SWITCH));
		INVENTARIO.registrarProducto(new Accesorio(8, "Audifonos Pulse", 1899, 7, TipoAccesorio.AUDIFONOS,
				Plataforma.PLAYSTATION));
	}

	private static void buscarPorNombre() {
		List<Producto> encontrados = INVENTARIO.buscarPorNombre(leerTexto("Texto a buscar: "));
		if (encontrados.isEmpty()) {
			System.out.println("No se encontraron productos.");
		}
		encontrados.forEach(System.out::println);
	}

	private static void agregarAlCarrito() throws ProductoNoEncontradoException {
		Producto producto = INVENTARIO.buscarPorId(leerEntero("ID del producto: "));
		int cantidad = leerEntero("Cantidad: ");
		if (CARRITO.agregarProducto(producto, cantidad)) {
			System.out.println("Agregado: " + producto.getNombre() + " x" + cantidad);
		} else {
			System.out.println("Cantidad no valida o no hay existencias suficientes (disponibles: "
					+ producto.getExistencias() + ").");
		}
	}

	private static void quitarDelCarrito() {
		if (CARRITO.estaVacio()) {
			System.out.println("El carrito esta vacio.");
			return;
		}
		CARRITO.mostrarCarrito();
		if (!CARRITO.eliminarProducto(leerEntero("Numero de renglon a quitar: "))) {
			System.out.println("Renglon no valido.");
		}
	}

	private static void confirmarCompra(Cliente cliente) throws DatoInvalidoException {
		if (CARRITO.estaVacio()) {
			System.out.println("El carrito esta vacio.");
			return;
		}
		Compra compra = new Compra(cliente, CARRITO);
		if (compra.confirmarCompra()) {
			compra.mostrarTicket();
			CARRITO.vaciarCarrito();
		} else {
			System.out.println("Ya no hay existencias suficientes para algun producto del carrito.");
		}
	}

	private static void registrarProducto() throws DatoInvalidoException {
		System.out.println("Tipo: " + TIPO_VIDEOJUEGO + ". Videojuego  " + TIPO_CONSOLA + ". Consola  "
				+ TIPO_ACCESORIO + ". Accesorio");
		int tipo = leerEntero("Tipo: ");
		if (tipo < TIPO_VIDEOJUEGO || tipo > TIPO_ACCESORIO) {
			System.out.println("Tipo no valido.");
			return;
		}
		int id = leerEntero("ID: ");
		String nombre = leerTexto("Nombre: ");
		double precio = leerDouble("Precio: ");
		int existencias = leerEntero("Existencias: ");

		// Polimorfismo: la variable es Producto pero el objeto es del subtipo elegido
		Producto producto;
		if (tipo == TIPO_VIDEOJUEGO) {
			producto = new Videojuego(id, nombre, precio, existencias, elegir("Plataforma", Plataforma.values()),
					elegir("Genero", Genero.values()));
		} else if (tipo == TIPO_CONSOLA) {
			producto = new Consola(id, nombre, precio, existencias, leerTexto("Marca: "),
					leerEntero("Almacenamiento en GB (0 si no aplica): "));
		} else {
			producto = new Accesorio(id, nombre, precio, existencias, elegir("Tipo de accesorio", TipoAccesorio.values()),
					elegir("Compatible con", Plataforma.values()));
		}
		INVENTARIO.registrarProducto(producto);
		System.out.println("Registrado: " + producto);
	}

	// Metodo generico: sirve para elegir un valor de cualquier enumeracion
	private static <E extends Enum<E>> E elegir(String titulo, E[] valores) {
		System.out.println(titulo + ":");
		for (E valor : valores) {
			System.out.println("  " + (valor.ordinal() + 1) + ". " + valor);
		}
		while (true) {
			int opcion = leerEntero("Opcion: ");
			if (opcion >= 1 && opcion <= valores.length) {
				return valores[opcion - 1];
			}
			System.out.println("Opcion fuera de rango.");
		}
	}

	private static String leerTexto(String mensaje) {
		while (true) {
			System.out.print(mensaje);
			String texto = ENTRADA.nextLine().trim();
			if (!texto.isEmpty()) {
				return texto;
			}
			System.out.println("No puede quedar vacio.");
		}
	}

	private static int leerEntero(String mensaje) {
		while (true) {
			try {
				return Integer.parseInt(leerTexto(mensaje));
			} catch (NumberFormatException e) {
				System.out.println("Escribe un numero entero.");
			}
		}
	}

	private static double leerDouble(String mensaje) {
		while (true) {
			try {
				return Double.parseDouble(leerTexto(mensaje));
			} catch (NumberFormatException e) {
				System.out.println("Escribe un numero.");
			}
		}
	}
}
