/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.entities;

import integrado.prog2.enums.Estado;
import integrado.prog2.enums.FormaPago;
import integrado.prog2.exceptions.DatosInvalidosException;
import integrado.prog2.exceptions.EntidadNoEncontradaException;
import integrado.prog2.exceptions.StockInvalidoException;
import integrado.prog2.interfaces.Calculable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author javic
 */
public class Pedido extends Base implements Calculable {
    private static long detalleIdCounter = 1;

    private LocalDate fecha;
    private Estado estado;
    private Double total;
    private FormaPago formaPago;
    private Usuario usuario;
    private ArrayList<DetallePedido> detalles;

    public Pedido(Long id, Usuario usuario, FormaPago formaPago) throws DatosInvalidosException {
        super(id);

        if (usuario == null || usuario.isEliminado()) {
            throw new DatosInvalidosException("El pedido debe tener un usuario activo.");
        }

        this.fecha = LocalDate.now();
        this.estado = Estado.PENDIENTE;
        this.total = 0.0;
        this.formaPago = formaPago;
        this.usuario = usuario;
        this.detalles = new ArrayList<>();
    }

    public void addDetallePedido(int cantidad, Double precioUnitario, Producto producto)
            throws DatosInvalidosException, StockInvalidoException {

        if (producto == null || producto.isEliminado() || !producto.getDisponible()) {
            throw new DatosInvalidosException("El producto seleccionado no esta disponible.");
        }

        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad debe ser mayor que 0.");
        }

        if (producto.getStock() < cantidad) {
            throw new StockInvalidoException("No hay stock suficiente para " + producto.getNombre() + ".");
        }

        DetallePedido existente = findDetallePedidoByProducto(producto);

        if (existente != null) {
            throw new DatosInvalidosException("El producto ya fue agregado al pedido.");
        }

        DetallePedido detalle = new DetallePedido(detalleIdCounter, cantidad, precioUnitario, producto);
        detalles.add(detalle);
        detalleIdCounter++;
    }

    public DetallePedido findDetallePedidoByProducto(Producto producto) {
        for (DetallePedido detalle : detalles) {
            if (!detalle.isEliminado() && detalle.getProducto().equals(producto)) {
                return detalle;
            }
        }

        return null;
    }

    public void deleteDetallePedidoByProducto(Producto producto) throws EntidadNoEncontradaException {
        DetallePedido detalle = findDetallePedidoByProducto(producto);

        if (detalle == null) {
            throw new EntidadNoEncontradaException("El producto no esta en el pedido.");
        }

        detalle.setEliminado(true);
    }

    @Override
    public void calcularTotal() {
        double acumulador = 0.0;

        for (DetallePedido detalle : detalles) {
            if (!detalle.isEliminado()) {
                acumulador = acumulador + detalle.getSubtotal();
            }
        }

        this.total = acumulador;
    }

    public void marcarDetallesEliminados() {
        for (DetallePedido detalle : detalles) {
            detalle.setEliminado(true);
        }
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Double getTotal() {
        return total;
    }

    public FormaPago getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(FormaPago formaPago) {
        this.formaPago = formaPago;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public ArrayList<DetallePedido> getDetalles() {
        return detalles;
    }

    @Override
    public String toString() {
        return "Pedido{id=" + getId()
                + ", usuario='" + usuario.getNombre() + " " + usuario.getApellido() + '\''
                + ", fecha=" + fecha
                + ", estado=" + estado
                + ", formaPago=" + formaPago
                + ", total=" + total
                + '}';
    }
}
