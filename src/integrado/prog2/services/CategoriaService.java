/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.services;

import integrado.prog2.entities.Categoria;
import integrado.prog2.exceptions.DatosInvalidosException;
import integrado.prog2.exceptions.EntidadDuplicadaException;
import integrado.prog2.exceptions.EntidadNoEncontradaException;
import java.util.ArrayList;

/**
 *
 * @author javic
 */
public class CategoriaService {
    private ArrayList<Categoria> categorias;
    private long proximoId;
    
    public CategoriaService() {
        this.categorias = new ArrayList<>();
        this.proximoId = 1;
    }
    
    public ArrayList<Categoria> listarActivas() {
        ArrayList<Categoria> activas = new ArrayList<>();
        
        for (Categoria categoria : categorias) {
            if (!categoria.isEliminado()) {
                activas.add(categoria);
            }
        }
        
        return activas;
    }
    
    public Categoria crear(String nombre, String descripcion)
            throws DatosInvalidosException, EntidadDuplicadaException {

        validarNombre(nombre);

        if (existeNombre(nombre)) {
            throw new EntidadDuplicadaException("Ya existe una categoria con ese nombre.");
        }

        Categoria categoria = new Categoria(proximoId, nombre.trim(), descripcion.trim());
        categorias.add(categoria);
        proximoId++;
        return categoria;
    }
    
    public Categoria buscarActivaPorId(Long id) throws EntidadNoEncontradaException {
        for (Categoria categoria : categorias) {
            if (categoria.getId().equals(id) && !categoria.isEliminado()) {
                return categoria;
            }
        }

        throw new EntidadNoEncontradaException("No existe una categoria activa con id " + id + ".");
    }
    
    public void editar(Long id, String nombre, String descripcion)
            throws DatosInvalidosException, EntidadDuplicadaException, EntidadNoEncontradaException {

        Categoria categoria = buscarActivaPorId(id);
        validarNombre(nombre);

        if (!categoria.getNombre().equalsIgnoreCase(nombre.trim()) && existeNombre(nombre)) {
            throw new EntidadDuplicadaException("Ya existe otra categoria con ese nombre.");
        }

        categoria.setNombre(nombre.trim());
        categoria.setDescripcion(descripcion.trim());
    }
    
    public void eliminar(Long id) throws EntidadNoEncontradaException {
        Categoria categoria = buscarActivaPorId(id);
        categoria.setEliminado(true);
    }

    private boolean existeNombre(String nombre) {
        for (Categoria categoria : categorias) {
            if (!categoria.isEliminado() && categoria.getNombre().equalsIgnoreCase(nombre.trim())) {
                return true;
            }
        }
        return false;
    }

    private void validarNombre(String nombre) throws DatosInvalidosException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre de la categoria no puede estar vacio.");
        }
    }
}
