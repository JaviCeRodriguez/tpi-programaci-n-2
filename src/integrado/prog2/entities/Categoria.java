/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.entities;

import java.util.ArrayList;

/**
 *
 * @author javic
 */
public class Categoria extends Base {
    private String nombre;
    private String descripcion;
    private ArrayList<Producto> productos;
    
    public Categoria(Long id, String nombre, String descripcion) {
        super(id);
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.productos = new ArrayList<>();
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public ArrayList<Producto> getProductos() {
        return productos;
    }
    
    public void agregarProducto(Producto producto) {
        if (producto != null && !productos.contains(producto)) {
            productos.add(producto);
            producto.setCategoria(this);
        }
    }
    
    public void quitarProducto(Producto producto) {
        if (producto != null) {
            productos.remove(producto);
        }
    }
    
    @Override
    public String toString() {
        return "Categoria{id=" + getId()
                + ", nombre='" + nombre + '\''
                + ", descripcion='" + descripcion + '\''
                + ", productos=" + productos.size()
                + '}';
    }
}
