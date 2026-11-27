package iteso.libs.productos;

import iteso.libs.excepciones.DatoInvalidoException;

public class Consola extends Producto {

	/** Valor de almacenamiento para consolas donde no aplica (por ejemplo, retro). */
	public static final int SIN_ALMACENAMIENTO = 0;

	private String marca;
	private int almacenamientoGB;

	public Consola(int id, String nombre, double precio, int existencias, String marca, int almacenamientoGB)
			throws DatoInvalidoException {
		super(id, nombre, precio, existencias);
		setMarca(marca);
		setAlmacenamientoGB(almacenamientoGB);
	}

	public String getMarca() {
		return marca;
	}

	public int getAlmacenamientoGB() {
		return almacenamientoGB;
	}

	public void setMarca(String marca) throws DatoInvalidoException {
		this.marca = validarTexto("marca", marca);
	}

	public void setAlmacenamientoGB(int almacenamientoGB) throws DatoInvalidoException {
		if (almacenamientoGB < SIN_ALMACENAMIENTO) {
			throw new DatoInvalidoException("almacenamientoGB", almacenamientoGB, "no puede ser negativo");
		}
		this.almacenamientoGB = almacenamientoGB;
	}

	@Override
	public String getTipo() {
		return "Consola";
	}

	@Override
	public String toString() {
		String almacenamiento = almacenamientoGB == SIN_ALMACENAMIENTO ? "N/A" : almacenamientoGB + " GB";
		return super.toString() + " | Marca: " + marca + " | Almacenamiento: " + almacenamiento;
	}
}
