package iteso.libs.productos;

/**
 * Generos de videojuegos que maneja la tienda.
 */
public enum Genero {
	ACCION("Accion"),
	AVENTURA("Aventura"),
	DEPORTES("Deportes"),
	CARRERAS("Carreras"),
	TERROR("Terror");

	private final String nombre;

	private Genero(String nombre) {
		this.nombre = nombre;
	}

	@Override
	public String toString() {
		return nombre;
	}
}
