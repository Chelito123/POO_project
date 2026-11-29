package iteso.libs.excepciones;

/**
 * Se lanza cuando un dato de un producto o del inventario no cumple las reglas
 * (precio negativo, nombre vacio, ID repetido, existencias bajo cero, etc.).
 */
public class DatoInvalidoException extends Exception {

	private static final long serialVersionUID = 1L;

	public DatoInvalidoException(String campo, Object valor, String motivo) {
		super("Dato invalido en '" + campo + "' (" + valor + "): " + motivo);
	}
}
