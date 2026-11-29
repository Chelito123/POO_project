package iteso.libs.productos;

/**
 * Plataformas que maneja la tienda.
 */
public enum Plataforma {
	PC("PC"),
	PLAYSTATION("PlayStation"),
	XBOX("Xbox"),
	NINTENDO_SWITCH("Nintendo Switch");

	private final String nombre;

	private Plataforma(String nombre) {
		this.nombre = nombre;
	}

	@Override
	public String toString() {
		return nombre;
	}
}
