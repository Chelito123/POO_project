package iteso.libs.compras;


import iteso.libs.excepciones.DatoInvalidoException;

public class Cliente {

    private int id;
    private String nombre;
    private String correo;

    public Cliente(int id, String nombre, String correo) throws DatoInvalidoException {
        if (nombre == null || nombre.isBlank()) {
            throw new DatoInvalidoException("nombre", nombre, "no puede estar vacio");
        }
        if (correo == null || !correo.contains("@")) {
            throw new DatoInvalidoException("correo", correo, "debe contener @");
        }
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    @Override
    public String toString() {
        return "Cliente: " + nombre +
               "\nCorreo: " + correo +
               "\nID: " + id;
    }
}
