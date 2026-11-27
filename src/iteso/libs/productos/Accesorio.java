package iteso.libs.productos;

import iteso.libs.excepciones.DatoInvalidoException;

public class Accesorio extends Producto {

	private TipoAccesorio tipoAccesorio;
	private Plataforma compatibilidad;

	public Accesorio(int id, String nombre, double precio, int existencias, TipoAccesorio tipoAccesorio,
			Plataforma compatibilidad) throws DatoInvalidoException {
		super(id, nombre, precio, existencias);
		setTipoAccesorio(tipoAccesorio);
		setCompatibilidad(compatibilidad);
	}

	public TipoAccesorio getTipoAccesorio() {
		return tipoAccesorio;
	}

	public Plataforma getCompatibilidad() {
		return compatibilidad;
	}

	public void setTipoAccesorio(TipoAccesorio tipoAccesorio) throws DatoInvalidoException {
		this.tipoAccesorio = validarNoNulo("tipoAccesorio", tipoAccesorio);
	}

	public void setCompatibilidad(Plataforma compatibilidad) throws DatoInvalidoException {
		this.compatibilidad = validarNoNulo("compatibilidad", compatibilidad);
	}

	@Override
	public String getTipo() {
		return "Accesorio";
	}

	@Override
	public String toString() {
		return super.toString() + " | Tipo: " + tipoAccesorio + " | Compatible con: " + compatibilidad;
	}
}
