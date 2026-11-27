package iteso.libs.productos;

import iteso.libs.excepciones.DatoInvalidoException;

public class Videojuego extends Producto {

	private Plataforma plataforma;
	private Genero genero;

	public Videojuego(int id, String nombre, double precio, int existencias, Plataforma plataforma, Genero genero)
			throws DatoInvalidoException {
		super(id, nombre, precio, existencias);
		setPlataforma(plataforma);
		setGenero(genero);
	}

	public Plataforma getPlataforma() {
		return plataforma;
	}

	public Genero getGenero() {
		return genero;
	}

	public void setPlataforma(Plataforma plataforma) throws DatoInvalidoException {
		this.plataforma = validarNoNulo("plataforma", plataforma);
	}

	public void setGenero(Genero genero) throws DatoInvalidoException {
		this.genero = validarNoNulo("genero", genero);
	}

	@Override
	public String getTipo() {
		return "Videojuego";
	}

	@Override
	public String toString() {
		return super.toString() + " | Plataforma: " + plataforma + " | Genero: " + genero;
	}
}
