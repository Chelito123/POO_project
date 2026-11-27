package iteso.libs.inventario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import iteso.libs.excepciones.DatoInvalidoException;
import iteso.libs.excepciones.ProductoNoEncontradoException;
import iteso.libs.productos.Producto;

/**
 * Administra el catalogo de productos y sus existencias.
 */
public class Inventario {

	private final ArrayList<Producto> productos = new ArrayList<>();

	/** Registra un producto nuevo; el ID no debe estar repetido. */
	public void registrarProducto(Producto producto) throws DatoInvalidoException {
		if (producto == null) {
			throw new DatoInvalidoException("producto", null, "es obligatorio");
		}
		if (productos.contains(producto)) { // contains usa equals, que compara por ID
			throw new DatoInvalidoException("id", producto.getId(), "ya esta registrado");
		}
		productos.add(producto);
	}

	/** Catalogo de solo lectura: para agregar productos se usa registrarProducto. */
	public List<Producto> getProductos() {
		return Collections.unmodifiableList(productos);
	}

	/** Imprime el catalogo ordenado por nombre (orden natural de Producto). */
	public void mostrarProductos() {
		if (productos.isEmpty()) {
			System.out.println("No hay productos registrados");
			return;
		}
		productos.stream().sorted().forEach(System.out::println);
	}

	public Producto buscarPorId(int id) throws ProductoNoEncontradoException {
		for (Producto producto : productos) {
			if (producto.getId() == id) {
				return producto;
			}
		}
		throw new ProductoNoEncontradoException(id);
	}

	/** Productos cuyo nombre contiene el texto, sin distinguir mayusculas. */
	public List<Producto> buscarPorNombre(String texto) {
		if (texto == null || texto.isBlank()) {
			return List.of();
		}
		String buscado = texto.trim().toLowerCase(Locale.ROOT);
		return productos.stream()
				.filter(p -> p.getNombre().toLowerCase(Locale.ROOT).contains(buscado))
				.sorted()
				.toList();
	}

	public int consultarExistencias(int id) throws ProductoNoEncontradoException {
		return buscarPorId(id).getExistencias();
	}

	public void modificarPrecio(int id, double nuevoPrecio) throws ProductoNoEncontradoException, DatoInvalidoException {
		buscarPorId(id).setPrecio(nuevoPrecio);
	}

	/**
	 * Suma (cambio positivo, entrada de mercancia) o resta (cambio negativo, venta)
	 * unidades. Si el resultado quedaria bajo cero no se modifica nada.
	 */
	public void actualizarExistencias(int id, int cambio) throws ProductoNoEncontradoException, DatoInvalidoException {
		Producto producto = buscarPorId(id);
		// Se calcula en long para que una suma muy grande no se desborde a negativo
		long nuevasExistencias = (long) producto.getExistencias() + cambio;
		if (nuevasExistencias > Integer.MAX_VALUE) {
			throw new DatoInvalidoException("existencias", nuevasExistencias, "excede el maximo permitido");
		}
		producto.setExistencias((int) nuevasExistencias);
	}

	/** Indica si se pueden vender 'cantidad' unidades (cantidad debe ser mayor que cero). */
	public boolean hayExistencias(int id, int cantidad) throws ProductoNoEncontradoException {
		return cantidad > 0 && buscarPorId(id).getExistencias() >= cantidad;
	}
}
