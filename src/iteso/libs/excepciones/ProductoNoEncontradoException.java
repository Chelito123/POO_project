package iteso.libs.excepciones;

/**
 * Se lanza cuando se busca en el inventario un ID que no esta registrado.
 */
public class ProductoNoEncontradoException extends Exception {

	private static final long serialVersionUID = 1L;

	private final int id;

	public ProductoNoEncontradoException(int id) {
		super("No existe un producto con ID " + id);
		this.id = id;
	}

	public int getId() {
		return id;
	}
}
