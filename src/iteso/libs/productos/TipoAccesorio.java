package iteso.libs.productos;

/**
 * Tipos de accesorio que maneja la tienda.
 */
public enum TipoAccesorio {
	CONTROL("Control"),
	AUDIFONOS("Audifonos"),
	CARGADOR("Cargador"),
	ALMACENAMIENTO("Almacenamiento"),
	OTRO("Otro");

	private final String nombre;

	private TipoAccesorio(String nombre) {
		this.nombre = nombre;
	}

	public String getNombre() {
		return nombre;
	}

	@Override
	public String toString() {
		return nombre;
	}
}
