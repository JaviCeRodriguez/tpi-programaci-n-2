/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.ui;

import integrado.prog2.entities.Categoria;
import integrado.prog2.exceptions.DatosInvalidosException;
import integrado.prog2.exceptions.EntidadDuplicadaException;
import integrado.prog2.exceptions.EntidadNoEncontradaException;
import integrado.prog2.services.CategoriaService;
import integrado.prog2.entities.Producto;
import integrado.prog2.exceptions.StockInvalidoException;
import integrado.prog2.services.ProductoService;
import integrado.prog2.enums.Rol;
import integrado.prog2.services.UsuarioService;
import integrado.prog2.entities.Pedido;
import integrado.prog2.entities.Usuario;
import integrado.prog2.enums.Estado;
import integrado.prog2.enums.FormaPago;
import integrado.prog2.services.PedidoService;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 *
 * @author javic
 */
public class MenuConsola {
    private Scanner scanner;
    private CategoriaService categoriaService;
    private ProductoService productoService;
    private UsuarioService usuarioService;
    private PedidoService pedidoService;

    public MenuConsola() {
        this.scanner = new Scanner(System.in);
        this.categoriaService = new CategoriaService();
        this.productoService = new ProductoService();
        this.usuarioService = new UsuarioService();
        this.pedidoService = new PedidoService();
    }
    
    public void iniciar() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n=== SISTEMA DE PEDIDOS (FOOD STORE) ===");
            System.out.println("1. Categorias");
            System.out.println("2. Productos");
            System.out.println("3. Usuarios");
            System.out.println("4. Pedidos");
            System.out.println("0. Salir");
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> menuCategorias();
                case 2 -> menuProductos();
                case 3 -> menuUsuarios();
                case 4 -> menuPedidos();
                case 0 -> System.out.println("Programa finalizado.");
                default -> System.out.println("Opcion invalida.");
            }
        }
    }
    
    private void menuCategorias() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n--- CATEGORIAS ---");
            System.out.println("1. Listar");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Eliminar");
            System.out.println("0. Volver");
            opcion = leerEntero("Seleccione: ");

            try {
                if (opcion == 1) {
                    listarCategorias();
                } else if (opcion == 2) {
                    crearCategoria();
                } else if (opcion == 3) {
                    editarCategoria();
                } else if (opcion == 4) {
                    eliminarCategoria();
                } else if (opcion != 0) {
                    System.out.println("Opcion invalida.");
                }
            } catch (DatosInvalidosException | EntidadNoEncontradaException | EntidadDuplicadaException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private void listarCategorias() {
        ArrayList<Categoria> categorias = categoriaService.listarActivas();

        if (categorias.isEmpty()) {
            System.out.println("No hay categorias cargadas.");
        } else {
            for (Categoria categoria : categorias) {
                System.out.println(categoria);
            }
        }
    }

    private void crearCategoria() throws DatosInvalidosException, EntidadDuplicadaException {
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Descripcion: ");
        String descripcion = scanner.nextLine();

        Categoria categoria = categoriaService.crear(nombre, descripcion);
        System.out.println("Categoria creada con id " + categoria.getId() + ".");
    }
    
    private void editarCategoria()
            throws DatosInvalidosException, EntidadDuplicadaException, EntidadNoEncontradaException {

        listarCategorias();
        Long id = leerLong("Id de categoria a editar: ");
        System.out.print("Nuevo nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Nueva descripcion: ");
        String descripcion = scanner.nextLine();

        categoriaService.editar(id, nombre, descripcion);
        System.out.println("Categoria actualizada.");
    }

    private void eliminarCategoria() throws EntidadNoEncontradaException {
        listarCategorias();
        Long id = leerLong("Id de categoria a eliminar: ");
        System.out.print("Confirma eliminacion? (S/N): ");
        String confirma = scanner.nextLine();

        if (confirma.equalsIgnoreCase("S")) {
            if (productoService.existeProductoActivoEnCategoria(id)) {
                System.out.println("No se puede eliminar la categoria porque tiene productos activos.");
                return;
            }
            categoriaService.eliminar(id);
            System.out.println("Categoria eliminada logicamente.");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }
    
    private void menuProductos() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n--- PRODUCTOS ---");
            System.out.println("1. Listar");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Eliminar");
            System.out.println("0. Volver");
            opcion = leerEntero("Seleccione: ");

            try {
                if (opcion == 1) {
                    listarProductos();
                } else if (opcion == 2) {
                    crearProducto();
                } else if (opcion == 3) {
                    editarProducto();
                } else if (opcion == 4) {
                    eliminarProducto();
                } else if (opcion != 0) {
                    System.out.println("Opcion invalida.");
                }
            } catch (DatosInvalidosException | EntidadNoEncontradaException | StockInvalidoException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private void listarProductos() {
        ArrayList<Producto> productos = productoService.listarActivos();

        if (productos.isEmpty()) {
            System.out.println("No hay productos cargados.");
        } else {
            for (Producto producto : productos) {
                System.out.println(producto);
            }
        }
    }
    
    private void crearProducto()
        throws DatosInvalidosException, EntidadNoEncontradaException, StockInvalidoException {

        listarCategorias();
        Long idCategoria = leerLong("Id de categoria: ");
        Categoria categoria = categoriaService.buscarActivaPorId(idCategoria);

        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Descripcion: ");
        String descripcion = scanner.nextLine();
        Double precio = leerDouble("Precio: ");
        int stock = leerEntero("Stock: ");
        System.out.print("Imagen: ");
        String imagen = scanner.nextLine();
        Boolean disponible = leerBoolean("Disponible? (S/N): ");

        Producto producto = productoService.crear(
                nombre, descripcion, precio, stock, imagen, disponible, categoria
        );

        System.out.println("Producto creado con id " + producto.getId() + ".");
    }
    
    private void editarProducto() throws DatosInvalidosException, EntidadNoEncontradaException, StockInvalidoException {

        listarProductos();
        Long idProducto = leerLong("Id de producto a editar: ");

        listarCategorias();
        Long idCategoria = leerLong("Nuevo id de categoria: ");
        Categoria categoria = categoriaService.buscarActivaPorId(idCategoria);

        System.out.print("Nuevo nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Nueva descripcion: ");
        String descripcion = scanner.nextLine();
        Double precio = leerDouble("Nuevo precio: ");
        int stock = leerEntero("Nuevo stock: ");
        System.out.print("Nueva imagen: ");
        String imagen = scanner.nextLine();
        Boolean disponible = leerBoolean("Disponible? (S/N): ");

        productoService.editar(idProducto, nombre, descripcion, precio, stock, imagen, disponible, categoria);
        System.out.println("Producto actualizado.");
    }
    
    private void eliminarProducto() throws EntidadNoEncontradaException {
        listarProductos();
        Long id = leerLong("Id de producto a eliminar: ");
        System.out.print("Confirma eliminacion? (S/N): ");
        String confirma = scanner.nextLine();

        if (confirma.equalsIgnoreCase("S")) {
            productoService.eliminar(id);
            System.out.println("Producto eliminado logicamente.");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }

    private void menuUsuarios() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n--- USUARIOS ---");
            System.out.println("1. Listar");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Eliminar");
            System.out.println("0. Volver");
            opcion = leerEntero("Seleccione: ");

            try {
                if (opcion == 1) {
                    listarUsuarios();
                } else if (opcion == 2) {
                    crearUsuario();
                } else if (opcion == 3) {
                    editarUsuario();
                } else if (opcion == 4) {
                    eliminarUsuario();
                } else if (opcion != 0) {
                    System.out.println("Opcion invalida.");
                }
            } catch (DatosInvalidosException | EntidadDuplicadaException | EntidadNoEncontradaException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private void listarUsuarios() {
        ArrayList<Usuario> usuarios = usuarioService.listarActivos();

        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios cargados.");
        } else {
            for (Usuario usuario : usuarios) {
                System.out.println(usuario);
            }
        }
    }
    
    private void crearUsuario() throws DatosInvalidosException, EntidadDuplicadaException {
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Apellido: ");
        String apellido = scanner.nextLine();
        System.out.print("Mail: ");
        String mail = scanner.nextLine();
        System.out.print("Celular: ");
        String celular = scanner.nextLine();
        System.out.print("Contrasena: ");
        String contrasena = scanner.nextLine();
        Rol rol = leerRol();

        Usuario usuario = usuarioService.crear(nombre, apellido, mail, celular, contrasena, rol);
        System.out.println("Usuario creado con id " + usuario.getId() + ".");
    }
    
    private void editarUsuario() throws DatosInvalidosException, EntidadDuplicadaException, EntidadNoEncontradaException {
        listarUsuarios();
        Long id = leerLong("Id de usuario a editar: ");
        System.out.print("Nuevo nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Nuevo apellido: ");
        String apellido = scanner.nextLine();
        System.out.print("Nuevo mail: ");
        String mail = scanner.nextLine();
        System.out.print("Nuevo celular: ");
        String celular = scanner.nextLine();
        System.out.print("Nueva contrasena: ");
        String contrasena = scanner.nextLine();
        Rol rol = leerRol();

        usuarioService.editar(id, nombre, apellido, mail, celular, contrasena, rol);
        System.out.println("Usuario actualizado.");
    }
    
    private void eliminarUsuario() throws EntidadNoEncontradaException {
        listarUsuarios();
        Long id = leerLong("Id de usuario a eliminar: ");
        System.out.print("Confirma eliminacion? (S/N): ");
        String confirma = scanner.nextLine();

        if (confirma.equalsIgnoreCase("S")) {
            usuarioService.eliminar(id);
            System.out.println("Usuario eliminado logicamente.");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }

    private void menuPedidos() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n--- PEDIDOS ---");
            System.out.println("1. Listar");
            System.out.println("2. Crear");
            System.out.println("3. Actualizar estado / forma de pago");
            System.out.println("4. Eliminar");
            System.out.println("0. Volver");
            opcion = leerEntero("Seleccione: ");

            try {
                if (opcion == 1) {
                    listarPedidos();
                } else if (opcion == 2) {
                    crearPedido();
                } else if (opcion == 3) {
                    actualizarPedido();
                } else if (opcion == 4) {
                    eliminarPedido();
                } else if (opcion != 0) {
                    System.out.println("Opcion invalida.");
                }
            } catch (DatosInvalidosException | EntidadNoEncontradaException | StockInvalidoException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private void listarPedidos() {
        ArrayList<Pedido> pedidos = pedidoService.listarActivos();

        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos cargados.");
        } else {
            for (Pedido pedido : pedidos) {
                System.out.println(pedido);
            }
        }
    }
    
    private void crearPedido() throws DatosInvalidosException, EntidadNoEncontradaException, StockInvalidoException {
        listarUsuarios();
        Long idUsuario = leerLong("Id de usuario: ");
        Usuario usuario = usuarioService.buscarActivoPorId(idUsuario);

        FormaPago formaPago = leerFormaPago();
        Pedido pedido = pedidoService.iniciarPedido(usuario, formaPago);

        boolean seguir = true;

        while (seguir) {
            listarProductos();
            Long idProducto = leerLong("Id de producto: ");
            Producto producto = productoService.buscarActivoPorId(idProducto);
            int cantidad = leerEntero("Cantidad: ");

            pedido.addDetallePedido(cantidad, producto.getPrecio(), producto);

            System.out.print("Agregar otro producto? (S/N): ");
            String respuesta = scanner.nextLine();
            seguir = respuesta.equalsIgnoreCase("S");
        }

        pedido.calcularTotal();
        pedidoService.guardar(pedido);
        System.out.println("Pedido creado con id " + pedido.getId() + ". Total: " + pedido.getTotal());
    }
    
    private void actualizarPedido() throws DatosInvalidosException, EntidadNoEncontradaException {
        listarPedidos();
        Long id = leerLong("Id de pedido a actualizar: ");
        Estado estado = leerEstado();
        FormaPago formaPago = leerFormaPago();

        pedidoService.actualizarEstadoYFormaPago(id, estado, formaPago);
        System.out.println("Pedido actualizado.");
    }

    private void eliminarPedido() throws EntidadNoEncontradaException {
        listarPedidos();
        Long id = leerLong("Id de pedido a eliminar: ");
        System.out.print("Confirma eliminacion? (S/N): ");
        String confirma = scanner.nextLine();

        if (confirma.equalsIgnoreCase("S")) {
            pedidoService.eliminar(id);
            System.out.println("Pedido eliminado logicamente.");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }
    
    private Estado leerEstado() {
        while (true) {
            System.out.println("Estado:");
            System.out.println("1. PENDIENTE");
            System.out.println("2. CONFIRMADO");
            System.out.println("3. TERMINADO");
            System.out.println("4. CANCELADO");
            int opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> {
                    return Estado.PENDIENTE;
                }
                case 2 -> {
                    return Estado.CONFIRMADO;
                }
                case 3 -> {
                    return Estado.TERMINADO;
                }
                case 4 -> {
                    return Estado.CANCELADO;
                }
                default -> System.out.println("Estado invalido.");
            }
        }
    }

    private FormaPago leerFormaPago() {
        while (true) {
            System.out.println("Forma de pago:");
            System.out.println("1. TARJETA");
            System.out.println("2. TRANSFERENCIA");
            System.out.println("3. EFECTIVO");
            int opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> {
                    return FormaPago.TARJETA;
                }
                case 2 -> {
                    return FormaPago.TRANSFERENCIA;
                }
                case 3 -> {
                    return FormaPago.EFECTIVO;
                }
                default -> System.out.println("Forma de pago invalida.");
            }
        }
    }
    
    private Rol leerRol() {
        while (true) {
            System.out.println("Rol:");
            System.out.println("1. ADMIN");
            System.out.println("2. USUARIO");
            int opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> {
                    return Rol.ADMIN;
                }
                case 2 -> {
                    return Rol.USUARIO;
                }
                default -> System.out.println("Rol invalido.");
            }
        }
    }
    
    private Double leerDouble(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                Double numero = scanner.nextDouble();
                scanner.nextLine();
                return numero;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Debe ingresar un numero decimal valido.");
            }
        }
    }

    private Boolean leerBoolean(String mensaje) {
        System.out.print(mensaje);
        String respuesta = scanner.nextLine();
        return respuesta.equalsIgnoreCase("S");
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                int numero = scanner.nextInt();
                scanner.nextLine();
                return numero;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Debe ingresar un numero entero.");
            }
        }
    }
    
    private Long leerLong(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                Long numero = scanner.nextLong();
                scanner.nextLine();
                return numero;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("Debe ingresar un numero valido.");
            }
        }
    }
}
