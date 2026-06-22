# Food Store - Sistema de Gestión de Pedidos

Trabajo Práctico Integrador de **Programación 2**. El proyecto implementa una aplicación Java de consola para gestionar categorías, productos, usuarios y pedidos de comida usando Programación Orientada a Objetos, colecciones en memoria, enums, interfaces y excepciones propias.

## Datos del proyecto

- **Materia**: Programación 2
- **Alumno**: Javier Rodriguez
- **Lenguaje**: Java
- **Versión objetivo**: Java 21
- **Persistencia**: En memoria con `ArrayList`
- **IDE**: NetBeans

## Enlaces de entrega

- **Video demostrativo**: [https://youtu.be/pbveP8sjJKw](https://youtu.be/pbveP8sjJKw).
- **Documentación PDF**: [Documento de entrega](./assets/Rodriguez%20Javier%20TPI%20Programación%202.pdf).

## Alcance funcional

El sistema permite realizar operaciones CRUD desde un menú de consola:

- **Categorías**:
  - Listar categorías activas.
  - Crear categorías.
  - Editar categorías existentes.
  - Eliminar categorías mediante baja lógica.

- **Productos**:
  - Listar productos activos.
  - Crear productos asociados a una categoría activa.
  - Editar productos.
  - Eliminar productos mediante baja lógica.

- **Usuarios**:
  - Listar usuarios activos.
  - Crear usuarios con rol.
  - Editar usuarios.
  - Eliminar usuarios mediante baja lógica.

- **Pedidos**:
  - Listar pedidos activos.
  - Crear pedidos asociados a un usuario activo.
  - Agregar detalles con productos y cantidades.
  - Calcular subtotales y total.
  - Actualizar estado y forma de pago.
  - Eliminar pedidos mediante baja lógica.

## Estructura del proyecto

```text
src/
└── integrado/
    └── prog2/
        ├── Main.java
        ├── entities/
        │   ├── Base.java
        │   ├── Categoria.java
        │   ├── Producto.java
        │   ├── Usuario.java
        │   ├── Pedido.java
        │   └── DetallePedido.java
        ├── enums/
        │   ├── Rol.java
        │   ├── Estado.java
        │   └── FormaPago.java
        ├── exceptions/
        │   ├── DatosInvalidosException.java
        │   ├── EntidadDuplicadaException.java
        │   ├── EntidadNoEncontradaException.java
        │   └── StockInvalidoException.java
        ├── interfaces/
        │   └── Calculable.java
        ├── services/
        │   ├── CategoriaService.java
        │   ├── ProductoService.java
        │   ├── UsuarioService.java
        │   └── PedidoService.java
        └── ui/
            └── MenuConsola.java
```

## Cómo ejecutar en NetBeans

1. Abrir NetBeans.
2. Seleccionar `File > Open Project`.
3. Elegir la carpeta `rodriguez-javier-tpi`.
4. Ejecutar el proyecto desde `Main.java`.


## Modelo de dominio

El modelo sigue el UML base de Food Store:

- `Categoria` agrupa productos.
- `Producto` pertenece a una categoría.
- `Usuario` puede tener pedidos.
- `Pedido` contiene detalles.
- `DetallePedido` referencia un producto.
- `Pedido` implementa la interfaz `Calculable`.
- Las entidades comparten `id`, `eliminado` y `createdAt` mediante `Base`.

## Reglas de negocio implementadas

- Las bajas son lógicas: se marca `eliminado = true`.
- Los listados muestran solamente entidades activas.
- No se permite crear categorías con nombre vacío.
- No se permite crear categorías con nombre repetido.
- No se permite crear productos sin categoría activa.
- No se permite crear productos con precio menor que 0.
- No se permite crear productos con stock menor que 0.
- No se permite crear usuarios con mail vacío.
- No se permite repetir mail entre usuarios activos.
- No se permite crear pedidos sin usuario activo.
- No se permite guardar pedidos sin detalles.
- No se permite agregar detalles con cantidad menor o igual a 0.
- No se permite agregar detalles si no hay stock suficiente.
- El total del pedido se calcula mediante `calcularTotal()`.

## Decisión de diseño: validación de categoría con productos

La regla que impide eliminar una categoría cuando tiene productos activos asociados se resolvió en la capa de UI, dentro de `MenuConsola`, antes de llamar a `CategoriaService.eliminar(...)`.

Esta fue una decisión tomada para mantener `CategoriaService` simple y evitar que dependa directamente de `ProductoService`. Con esta decisión, el flujo de consola cumple la regla de negocio: si una categoría tiene productos activos, el menú informa el problema y cancela la baja.

Una alternativa posible sería mover esa validación a la capa de servicios. Por ejemplo:

- Inyectar `ProductoService` dentro de `CategoriaService`.
- Crear un método de eliminación que reciba `ProductoService` como colaborador.
- Crear una clase coordinadora que gestione reglas entre servicios.

Esa alternativa centralizaría mejor la regla de negocio fuera de la UI, aunque agregaría más acoplamiento o una capa adicional. Para este TPI se priorizó una solución simple, visible y suficiente para el flujo de consola pedido.

## Excepciones propias

El sistema utiliza excepciones específicas para comunicar errores de dominio:

- `DatosInvalidosException`: datos vacíos, negativos o inconsistentes.
- `EntidadDuplicadaException`: registros repetidos, como categoría por nombre o usuario por mail.
- `EntidadNoEncontradaException`: búsquedas por id inexistente o eliminado.
- `StockInvalidoException`: stock negativo o cantidad mayor al stock disponible.

## Menú principal

Al iniciar, el sistema muestra:

```text
=== SISTEMA DE PEDIDOS (FOOD STORE) ===
1. Categorías
2. Productos
3. Usuarios
4. Pedidos
0. Salir
```

Cada opción abre un submenú con operaciones de listado, creación, edición y eliminación.

## Verificación realizada

1. Crear categoría.
2. Crear producto asociado a la categoría.
3. Crear usuario.
4. Crear pedido con detalle.
5. Listar pedido y verificar total.
