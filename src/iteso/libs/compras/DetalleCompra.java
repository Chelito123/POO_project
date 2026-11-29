package iteso.libs.compras;

import iteso.libs.productos.Producto;

public class DetalleCompra {

    private Producto producto;
    private int cantidad;

    public DetalleCompra(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double calcularSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    @Override
    public String toString() {
        return producto.getNombre() +
               " x" + cantidad +
               String.format(" = $%.2f", calcularSubtotal());
    }
}
