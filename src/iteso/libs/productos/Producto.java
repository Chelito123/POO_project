package iteso.libs.productos;

import java.util.Locale;

import iteso.libs.excepciones.DatoInvalidoException;

/**
 * Datos comunes a todos los productos de la tienda. Es abstracta porque no se
 * vende un "producto" generico: siempre es un videojuego, consola o accesorio.
 */
public abstract class Producto implements Comparable<Producto> {

	public static final int ID_MINIMO = 1;
	public static final double PRECIO_MINIMO = 0.0;
	public static final int EXISTENCIAS_MINIMAS = 0;

	// El ID no cambia una vez creado el producto, por eso no tiene setter
	private final int id;
	private String nombre;
	private double precio;
	private int existencias;

	public Producto(int id, String nombre, double precio, int existencias) throws DatoInvalidoException {
		if (id < ID_MINIMO) {
			throw new DatoInvalidoException("id", id, "debe ser mayor o igual a " + ID_MINIMO);
		}
		this.id = id;
		setNombre(nombre);
		setPrecio(precio);
		setExistencias(existencias);
	}

	// Getters
	public int getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public double getPrecio() {
		return precio;
	}

	public int getExistencias() {
		return existencias;
	}

	// Setters validados; son final para que ninguna subclase pueda saltarse la validacion
	public final void setNombre(String nombre) throws DatoInvalidoException {
		this.nombre = validarTexto("nombre", nombre);
	}

	public final void setPrecio(double precio) throws DatoInvalidoException {
		// Se escribe con ! para que tambien rechace NaN (NaN >= 0 es false)
		if (!(precio >= PRECIO_MINIMO) || Double.isInfinite(precio)) {
			throw new DatoInvalidoException("precio", precio, "no puede ser negativo");
		}
		this.precio = precio;
	}

	public final void setExistencias(int existencias) throws DatoInvalidoException {
		if (existencias < EXISTENCIAS_MINIMAS) {
			throw new DatoInvalidoException("existencias", existencias, "no pueden ser negativas");
		}
		this.existencias = existencias;
	}

	/** Cada subtipo indica que clase de producto es (polimorfismo). */
	public abstract String getTipo();

	// Validaciones reutilizadas por las subclases
	protected static String validarTexto(String campo, String texto) throws DatoInvalidoException {
		if (texto == null || texto.isBlank()) {
			throw new DatoInvalidoException(campo, texto, "no puede estar vacio");
		}
		return texto.trim();
	}

	protected static <T> T validarNoNulo(String campo, T valor) throws DatoInvalidoException {
		if (valor == null) {
			throw new DatoInvalidoException(campo, null, "es obligatorio");
		}
		return valor;
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "[%s] #%d %s | $%.2f | Existencias: %d", getTipo(), id, nombre, precio,
				existencias);
	}

	// Dos productos son el mismo si tienen el mismo ID (el ID es unico en la tienda)
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof Producto)) {
			return false;
		}
		return id == ((Producto) obj).id;
	}

	@Override
	public int hashCode() {
		return Integer.hashCode(id);
	}

	// Orden natural: por nombre sin distinguir mayusculas; si empatan, por ID
	@Override
	public int compareTo(Producto otro) {
		int porNombre = nombre.compareToIgnoreCase(otro.nombre);
		return porNombre != 0 ? porNombre : Integer.compare(id, otro.id);
	}
}
