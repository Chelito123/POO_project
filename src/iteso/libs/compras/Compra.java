package iteso.libs.compras;


import java.util.ArrayList;
import iteso.libs.excepciones.DatoInvalidoException;
import iteso.libs.productos.Producto;

public class Compra {

    private static int contador = 1;

    private int id;
    private Cliente cliente;
    private ArrayList<DetalleCompra> detalles;
    private double subtotal;
    private double descuento;
    private double total;

    public Compra(Cliente cliente, Carrito carrito) {

        this.cliente = cliente;
        this.detalles = new ArrayList<>(carrito.getDetalles());

        this.subtotal = carrito.calcularSubtotal();
        this.descuento = carrito.calcularDescuento();
        this.total = carrito.calcularTotal();
    }

    public boolean confirmarCompra() throws DatoInvalidoException {

        if (detalles.isEmpty()) {
            return false;
        }

        for (DetalleCompra detalle : detalles) {

            if (detalle.getCantidad() >
                detalle.getProducto().getExistencias()) {
                return false;
            }
        }

        for (DetalleCompra detalle : detalles) {

            Producto producto = detalle.getProducto();

            producto.setExistencias(
                producto.getExistencias() - detalle.getCantidad()
            );
        }

        id = contador++; // el numero se asigna solo a compras confirmadas
        return true;
    }

    public void mostrarTicket() {

        System.out.println("\n===== TICKET DE COMPRA =====");
        System.out.println("Compra #" + id);
        System.out.println(cliente);

        System.out.println("\nProductos:");

        for (DetalleCompra detalle : detalles) {
            System.out.println(detalle);
        }

        System.out.println("----------------------------");
        System.out.printf("Subtotal: $%.2f%n", subtotal);
        System.out.printf("Descuento: $%.2f%n", descuento);
        System.out.printf("TOTAL: $%.2f%n", total);
        System.out.println("============================");
    }

    public double getTotal() {
        return total;
    }

    public int getId() {
        return id;
    }
}
