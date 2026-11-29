package iteso.libs.compras;


import java.util.ArrayList;
import iteso.libs.productos.Producto;

public class Carrito implements Descontable {

    private ArrayList<DetalleCompra> detalles;

    public Carrito() {
        detalles = new ArrayList<>();
    }

    public boolean agregarProducto(Producto producto, int cantidad) {

        if (producto == null || cantidad <= 0) {
            return false;
        }

        for (DetalleCompra detalle : detalles) {
            if (detalle.getProducto() == producto) {

                int nuevaCantidad = detalle.getCantidad() + cantidad;

                if (nuevaCantidad > producto.getExistencias()) {
                    return false;
                }

                detalles.remove(detalle);
                detalles.add(new DetalleCompra(producto, nuevaCantidad));

                return true;
            }
        }

        if (cantidad > producto.getExistencias()) {
            return false;
        }

        detalles.add(new DetalleCompra(producto, cantidad));

        return true;
    }

    public boolean eliminarProducto(int posicion) {

        if (posicion < 0 || posicion >= detalles.size()) {
            return false;
        }

        detalles.remove(posicion);

        return true;
    }

    public double calcularSubtotal() {

        double subtotal = 0;

        for (DetalleCompra detalle : detalles) {
            subtotal += detalle.calcularSubtotal();
        }

        return subtotal;
    }

    @Override
    public double calcularDescuento() {

        if (calcularSubtotal() >= 2000) {
            return calcularSubtotal() * 0.10;
        }

        return 0;
    }

    public double calcularTotal() {
        return calcularSubtotal() - calcularDescuento();
    }

    public ArrayList<DetalleCompra> getDetalles() {
        return new ArrayList<>(detalles);
    }

    public boolean estaVacio() {
        return detalles.isEmpty();
    }

    public void vaciarCarrito() {
        detalles.clear();
    }

    public void mostrarCarrito() {

        if (detalles.isEmpty()) {
            System.out.println("El carrito esta vacio.");
            return;
        }

        System.out.println("===== CARRITO DE COMPRAS =====");

        for (int i = 0; i < detalles.size(); i++) {
            System.out.println(i + ". " + detalles.get(i));
        }

        System.out.println("------------------------------");
        System.out.println("Subtotal: $" + calcularSubtotal());
        System.out.println("Descuento: $" + calcularDescuento());
        System.out.println("Total: $" + calcularTotal());
    }
}
