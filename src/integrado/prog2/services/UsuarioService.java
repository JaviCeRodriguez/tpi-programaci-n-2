/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.services;

import integrado.prog2.entities.Usuario;
import integrado.prog2.enums.Rol;
import integrado.prog2.exceptions.DatosInvalidosException;
import integrado.prog2.exceptions.EntidadDuplicadaException;
import integrado.prog2.exceptions.EntidadNoEncontradaException;
import java.util.ArrayList;

/**
 *
 * @author javic
 */
public class UsuarioService {
    private ArrayList<Usuario> usuarios;
    private long proximoId;

    public UsuarioService() {
        this.usuarios = new ArrayList<>();
        this.proximoId = 1;
    }

    public ArrayList<Usuario> listarActivos() {
        ArrayList<Usuario> activos = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            if (!usuario.isEliminado()) {
                activos.add(usuario);
            }
        }

        return activos;
    }

    public Usuario crear(String nombre, String apellido, String mail, String celular,
            String contrasena, Rol rol)
            throws DatosInvalidosException, EntidadDuplicadaException {

        validarUsuario(nombre, apellido, mail, rol);

        if (existeMail(mail)) {
            throw new EntidadDuplicadaException("Ya existe un usuario con ese mail.");
        }

        Usuario usuario = new Usuario(
                proximoId,
                nombre.trim(),
                apellido.trim(),
                mail.trim(),
                celular.trim(),
                contrasena.trim(),
                rol
        );

        usuarios.add(usuario);
        proximoId++;
        return usuario;
    }

    public Usuario buscarActivoPorId(Long id) throws EntidadNoEncontradaException {
        for (Usuario usuario : usuarios) {
            if (usuario.getId().equals(id) && !usuario.isEliminado()) {
                return usuario;
            }
        }

        throw new EntidadNoEncontradaException("No existe un usuario activo con id " + id + ".");
    }

    public void editar(Long id, String nombre, String apellido, String mail,
            String celular, String contrasena, Rol rol)
            throws DatosInvalidosException, EntidadDuplicadaException, EntidadNoEncontradaException {

        Usuario usuario = buscarActivoPorId(id);
        validarUsuario(nombre, apellido, mail, rol);

        if (!usuario.getMail().equalsIgnoreCase(mail.trim()) && existeMail(mail)) {
            throw new EntidadDuplicadaException("Ya existe otro usuario con ese mail.");
        }

        usuario.setNombre(nombre.trim());
        usuario.setApellido(apellido.trim());
        usuario.setMail(mail.trim());
        usuario.setCelular(celular.trim());
        usuario.setContrasena(contrasena.trim());
        usuario.setRol(rol);
    }

    public void eliminar(Long id) throws EntidadNoEncontradaException {
        Usuario usuario = buscarActivoPorId(id);
        usuario.setEliminado(true);
    }

    private boolean existeMail(String mail) {
        for (Usuario usuario : usuarios) {
            if (!usuario.isEliminado() && usuario.getMail().equalsIgnoreCase(mail.trim())) {
                return true;
            }
        }
        return false;
    }

    private void validarUsuario(String nombre, String apellido, String mail, Rol rol)
            throws DatosInvalidosException {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre del usuario no puede estar vacio.");
        }

        if (apellido == null || apellido.trim().isEmpty()) {
            throw new DatosInvalidosException("El apellido del usuario no puede estar vacio.");
        }

        if (mail == null || mail.trim().isEmpty()) {
            throw new DatosInvalidosException("El mail del usuario no puede estar vacio.");
        }

        if (rol == null) {
            throw new DatosInvalidosException("El rol seleccionado no es valido.");
        }
    }
}
