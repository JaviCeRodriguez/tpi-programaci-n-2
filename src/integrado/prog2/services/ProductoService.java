/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.services;

import integrado.prog2.entities.Categoria;
import integrado.prog2.entities.Producto;
import integrado.prog2.exceptions.DatosInvalidosException;
import integrado.prog2.exceptions.EntidadNoEncontradaException;
import integrado.prog2.exceptions.StockInvalidoException;
import java.util.ArrayList;

/**
 *
 * @author javic
 */
public class ProductoService {
    private ArrayList<Producto> productos;
    private long proximoId;

    public ProductoService() {
        this.productos = new ArrayList<>();
        this.proximoId = 1;
    }

    public ArrayList<Producto> listarActivos() {
        ArrayList<Producto> activos = new ArrayList<>();

        for (Producto producto : productos) {
            if (!producto.isEliminado()) {
                activos.add(producto);
            }
        }

        return activos;
    }

    public ArrayList<Producto> listarActivosPorCategoria(Long idCategoria) {
        ArrayList<Producto> filtrados = new ArrayList<>();

        for (Producto producto : productos) {
            if (!producto.isEliminado()
                    && producto.getCategoria() != null
                    && producto.getCategoria().getId().equals(idCategoria)) {

                filtrados.add(producto);
            }
        }

        return filtrados;
    }
    
    public Producto crear(String nombre, String descripcion, Double precio, int stock,
            String imagen, Boolean disponible, Categoria categoria)
            throws DatosInvalidosException, StockInvalidoException {

        validarProducto(nombre, precio, stock);

        if (categoria == null || categoria.isEliminado()) {
            throw new DatosInvalidosException("La categoria seleccionada no es valida.");
        }

        Producto producto = new Producto(
                proximoId,
                nombre.trim(),
                precio,
                descripcion.trim(),
                stock,
                imagen.trim(),
                disponible,
                categoria
        );

        productos.add(producto);
        categoria.agregarProducto(producto);
        proximoId++;
        return producto;
    }
    
    public Producto buscarActivoPorId(Long id) throws EntidadNoEncontradaException {
        for (Producto producto : productos) {
            if (producto.getId().equals(id) && !producto.isEliminado()) {
                return producto;
            }
        }

        throw new EntidadNoEncontradaException("No existe un producto activo con id " + id + ".");
    }
    
    public void editar(Long id, String nombre, String descripcion, Double precio, int stock,
            String imagen, Boolean disponible, Categoria categoria)
            throws DatosInvalidosException, StockInvalidoException, EntidadNoEncontradaException {

        Producto producto = buscarActivoPorId(id);
        validarProducto(nombre, precio, stock);

        if (categoria == null || categoria.isEliminado()) {
            throw new DatosInvalidosException("La categoria seleccionada no es valida.");
        }

        Categoria categoriaAnterior = producto.getCategoria();

        if (categoriaAnterior != null && !categoriaAnterior.equals(categoria)) {
            categoriaAnterior.quitarProducto(producto);
        }

        producto.setNombre(nombre.trim());
        producto.setDescripcion(descripcion.trim());
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setImagen(imagen.trim());
        producto.setDisponible(disponible);
        categoria.agregarProducto(producto);
    }
    
    public void eliminar(Long id) throws EntidadNoEncontradaException {
        Producto producto = buscarActivoPorId(id);
        producto.setEliminado(true);
    }

    public boolean existeProductoActivoEnCategoria(Long idCategoria) {
        for (Producto producto : productos) {
            if (!producto.isEliminado()
                    && producto.getCategoria() != null
                    && producto.getCategoria().getId().equals(idCategoria)) {

                return true;
            }
        }

        return false;
    }
    
    private void validarProducto(String nombre, Double precio, int stock)
            throws DatosInvalidosException, StockInvalidoException {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre del producto no puede estar vacio.");
        }

        if (precio == null || precio < 0) {
            throw new DatosInvalidosException("El precio no puede ser menor que 0.");
        }

        if (stock < 0) {
            throw new StockInvalidoException("El stock no puede ser menor que 0.");
        }
    }
}
