/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.services;

import integrado.prog2.entities.DetallePedido;
import integrado.prog2.entities.Pedido;
import integrado.prog2.entities.Usuario;
import integrado.prog2.enums.Estado;
import integrado.prog2.enums.FormaPago;
import integrado.prog2.exceptions.DatosInvalidosException;
import integrado.prog2.exceptions.EntidadNoEncontradaException;
import java.util.ArrayList;

/**
 *
 * @author javic
 */
public class PedidoService {
    private ArrayList<Pedido> pedidos;
    private long proximoId;

    public PedidoService() {
        this.pedidos = new ArrayList<>();
        this.proximoId = 1;
    }

    public ArrayList<Pedido> listarActivos() {
        ArrayList<Pedido> activos = new ArrayList<>();

        for (Pedido pedido : pedidos) {
            if (!pedido.isEliminado()) {
                activos.add(pedido);
            }
        }

        return activos;
    }

    public ArrayList<Pedido> listarActivosPorUsuario(Long idUsuario) {
        ArrayList<Pedido> filtrados = new ArrayList<>();

        for (Pedido pedido : pedidos) {
            if (!pedido.isEliminado()
                    && pedido.getUsuario() != null
                    && pedido.getUsuario().getId().equals(idUsuario)) {

                filtrados.add(pedido);
            }
        }

        return filtrados;
    }

    public Pedido iniciarPedido(Usuario usuario, FormaPago formaPago) throws DatosInvalidosException {
        if (formaPago == null) {
            throw new DatosInvalidosException("La forma de pago no es valida.");
        }

        Pedido pedido = new Pedido(proximoId, usuario, formaPago);
        proximoId++;
        return pedido;
    }

    public void guardar(Pedido pedido) throws DatosInvalidosException {
        if (pedido == null) {
            throw new DatosInvalidosException("No hay pedido para guardar.");
        }

        if (pedido.getDetalles().isEmpty()) {
            throw new DatosInvalidosException("No se puede guardar un pedido sin detalles.");
        }

        pedido.calcularTotal();

        for (DetallePedido detalle : pedido.getDetalles()) {
            if (!detalle.isEliminado()) {
                detalle.getProducto().descontarStock(detalle.getCantidad());
            }
        }

        pedidos.add(pedido);
        pedido.getUsuario().agregarPedido(pedido);
    }

    public Pedido buscarActivoPorId(Long id) throws EntidadNoEncontradaException {
        for (Pedido pedido : pedidos) {
            if (pedido.getId().equals(id) && !pedido.isEliminado()) {
                return pedido;
            }
        }

        throw new EntidadNoEncontradaException("No existe un pedido activo con id " + id + ".");
    }

    public void actualizarEstadoYFormaPago(Long id, Estado estado, FormaPago formaPago)
            throws DatosInvalidosException, EntidadNoEncontradaException {

        Pedido pedido = buscarActivoPorId(id);

        if (estado == null || formaPago == null) {
            throw new DatosInvalidosException("Estado o forma de pago invalida.");
        }

        pedido.setEstado(estado);
        pedido.setFormaPago(formaPago);
    }

    public void eliminar(Long id) throws EntidadNoEncontradaException {
        Pedido pedido = buscarActivoPorId(id);
        pedido.setEliminado(true);
        pedido.marcarDetallesEliminados();
    }
}
