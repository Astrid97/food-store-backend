package com.tp.jpa;

import com.tp.jpa.model.Categoria;
import com.tp.jpa.model.Producto;
import com.tp.jpa.repository.CategoriaRepository;
import com.tp.jpa.repository.ProductoRepository;
import com.tp.jpa.util.JPAUtil;
import com.tp.jpa.model.Usuario;
import com.tp.jpa.model.enums.Rol;
import com.tp.jpa.repository.UsuarioRepository;
import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.enums.Estado;
import com.tp.jpa.model.enums.FormaPago;
import com.tp.jpa.repository.PedidoRepository;
import java.time.LocalDate;
import java.util.*;

import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;

public class Main {

    private static final CategoriaRepository categoriaRepo = new CategoriaRepository();
    private static final ProductoRepository productoRepo = new ProductoRepository();
    private static final Scanner scanner = new Scanner(System.in);
    private static final UsuarioRepository usuarioRepo = new UsuarioRepository();
    private static final PedidoRepository pedidoRepo = new PedidoRepository();

    public static void main(String[] args) {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("\n+===========================================+");
            System.out.println("|    Sistema de Gestion de Pedidos - JPA    |");
            System.out.println("+===========================================+");
            System.out.println("\n=============================================");
            System.out.println("               MENU PRINCIPAL                ");
            System.out.println("=============================================");
            System.out.println("1. Gestion de Categorias");
            System.out.println("2. Gestion de Productos");
            System.out.println("3. Gestion de Usuarios");
            System.out.println("4. Gestion de Pedidos");
            System.out.println("5. Reportes");
            System.out.println("0. Salir");
            System.out.println("---------------------------------------------");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1 -> menuCategorias();
                    case 2 -> menuProductos();
                    case 3 -> menuUsuarios();
                    case 4 -> menuPedidos();
                    case 5 -> menuReportes();
                    case 0 -> {
                        System.out.println("Cerrando el sistema... ¡Hasta luego!");
                        JPAUtil.shutdown();
                    }
                    default -> System.out.println("Opcion invalida. Intente nuevamente.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingrese un numero valido.");
            }
        }
    }

    // =========================================================================
    // SUBMENÚ CATEGORÍAS
    // =========================================================================
    private static void menuCategorias() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTION DE CATEGORIAS ---");
            System.out.println("1. Alta de Categoria");
            System.out.println("2. Modificacion de Categoria");
            System.out.println("3. Baja Logica de Categoria");
            System.out.println("4. Listar Categorias Activas");
            System.out.println("0. Volver al Menu Principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1 -> altaCategoria();
                    case 2 -> modificarCategoria();
                    case 3 -> bajaCategoria();
                    case 4 -> listarCategorias();
                    case 0 -> { }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    // Alta de Categoría - usando el metodo auxiliar de validacion
    private static void altaCategoria() {
        System.out.println("\n-- Alta de Categoria --");

        String nombre = leerString("Ingrese el nombre de la categoria: ");
        String descripcion = leerString("Ingrese la descripcion de la categoria: ");

        Categoria nuevaCategoria = Categoria.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .eliminado(false)
                .createdAt(LocalDateTime.now())
                .build();

        Categoria guardada = categoriaRepo.guardar(nuevaCategoria);
        System.out.println("✅ Categoria guardada con exito. ID generado: " + guardada.getId());
    }

    // Listado interno — reutilizado por modificar, baja y reportes
    private static void listarCategorias() {
        System.out.println("\n-- Categorias Activas --");
        List<Categoria> categorias = categoriaRepo.listarActivos();

        if (categorias.isEmpty()) {
            System.out.println("No hay categorias activas en el sistema.");
        } else {
            categorias.forEach(c -> System.out.println(
                    "ID: " + c.getId() +
                            " | Nombre: " + c.getNombre() +
                            " | Descripcion: " + c.getDescripcion()));
        }
    }

    // Modificación de Categoría
    private static void modificarCategoria() {
        System.out.println("\n-- Modificar Categoria --");
        listarCategorias();

        Categoria cat = null;
        // Bucle de validación para atrapar IDs inexistentes
        while (cat == null) {
            Long id = leerLong("Ingrese el ID de la categoria a modificar (0 para cancelar): ");
            if (id == 0) return; // Salida de emergencia

            Optional<Categoria> catOpt = categoriaRepo.buscarPorId(id);

            if (catOpt.isPresent() && !catOpt.get().isEliminado()) {
                cat = catOpt.get(); // Lo encontró, se asigna y rompe el bucle
            } else {
                System.out.println("❌ Error: No se encontro una categoria activa con ese ID. Intente nuevamente.");
            }
        }

        System.out.println("Modificando: [" + cat.getNombre() + "]");

        // Campos opcionales — scanner directo, blanco conserva valor anterior
        System.out.print("Nuevo nombre (deje en blanco para mantener '" + cat.getNombre() + "'): ");
        String nuevoNombre = scanner.nextLine().trim();
        if (!nuevoNombre.isEmpty()) cat.setNombre(nuevoNombre);

        System.out.print("Nueva descripcion (deje en blanco para mantener '" + cat.getDescripcion() + "'): ");
        String nuevaDesc = scanner.nextLine().trim();
        if (!nuevaDesc.isEmpty()) cat.setDescripcion(nuevaDesc);

        categoriaRepo.guardar(cat);
        System.out.println("✅ Categoria actualizada correctamente.");
    }

    // Baja Lógica de Categoría
    private static void bajaCategoria() {
        System.out.println("\n-- Baja Logica de Categoria --");
        listarCategorias();

        Categoria cat = null;
        Long id = null;

        // Bucle de validación para atrapar IDs inexistentes o ya eliminados
        while (cat == null) {
            id = leerLong("Ingrese el ID de la categoria a eliminar (0 para cancelar): ");
            if (id == 0) return; // Salida de emergencia

            Optional<Categoria> catOpt = categoriaRepo.buscarPorId(id);

            if (catOpt.isPresent() && !catOpt.get().isEliminado()) {
                cat = catOpt.get(); // Lo encontró y está activo, rompe el bucle
            } else {
                System.out.println("❌ Error: El ID ingresado no existe o la categoria ya fue dada de baja. Intente nuevamente.");
            }
        }

        // Una vez que sale del bucle, sabemos que el ID es válido
        String nombre = cat.getNombre();
        boolean exito = categoriaRepo.eliminarLogico(id);

        if (exito) {
            System.out.println("✅ La categoria '" + nombre + "' fue dada de baja exitosamente.");
        } else {
            System.out.println("❌ Error interno al intentar dar de baja la categoria.");
        }
    }

    // =========================================================================
    // SUBMENÚ PRODUCTOS
    // =========================================================================
    private static void menuProductos() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTION DE PRODUCTOS ---");
            System.out.println("1. Alta de Producto");
            System.out.println("2. Modificacion de Producto");
            System.out.println("3. Baja Logica de Producto");
            System.out.println("4. Listar Productos Activos");
            System.out.println("0. Volver al Menu Principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1 -> altaProducto();
                    case 2 -> modificarProducto();
                    case 3 -> bajaProducto();
                    case 4 -> listarProductos();
                    case 0 -> { }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    // Alta de Producto
    private static void altaProducto() {
        System.out.println("\n-- Alta de Producto --");

        // 1. Listar y seleccionar categoría
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("❌ Error: No hay categorias activas. Debe crear una categoria primero.");
            return;
        }
        System.out.println("\n-- Categorias Activas --");
        categorias.forEach(c -> System.out.println(
                "ID: " + c.getId() +
                        " | Nombre: " + c.getNombre() +
                        " | Descripcion: " + c.getDescripcion()));


        Categoria categoriaAsignada = null;

        // Bucle de validación para atrapar IDs de categoría inexistentes
        while (categoriaAsignada == null) {
            Long idCategoria = leerLong("Ingrese el ID de la categoria para este producto (0 para cancelar): ");
            if (idCategoria == 0) return; // Salida de emergencia

            Optional<Categoria> catOpt = categoriaRepo.buscarPorId(idCategoria);

            if (catOpt.isPresent() && !catOpt.get().isEliminado()) {
                categoriaAsignada = catOpt.get(); // Lo encontró, se asigna y rompe el bucle
            } else {
                System.out.println("❌ Error: Categoria invalida o inexistente. Intente nuevamente.");
            }
        }

        // 2. Datos básicos
        String nombre = leerString("Ingrese el nombre del producto: ");
        String descripcion = leerString("Ingrese la descripcion: ");
        String imagen = leerString("Ingrese el nombre o ruta de la imagen (ej: prod.jpg): ");
        boolean disponible = leerBoolean("¿Esta disponible? (true/false): ");

        // 3. Precio y stock con validación
        Double precio = leerDouble("Ingrese el precio (mayor a 0): ", 0);
        Integer stock = leerInteger("Ingrese el stock (mayor o igual a 0): ", 0);

        // 4. Crear y persistir — todos los campos incluidos
        Producto nuevoProducto = Producto.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(precio)
                .stock(stock)
                .imagen(imagen)
                .disponible(disponible)
                .eliminado(false)
                .createdAt(LocalDateTime.now())
                .build();

        Producto guardado = productoRepo.guardar(nuevoProducto);
        categoriaAsignada.addProducto(guardado);
        categoriaRepo.guardar(categoriaAsignada);
        System.out.println("✅ Producto guardado con exito. ID generado: " + guardado.getId() +
                    " | Categoria: " + categoriaAsignada.getNombre());
    }

    // Listado interno — reutilizado por modificar, baja y reportes
    private static void listarProductos() {
        System.out.println("\n-- Productos Activos --");
        List<Producto> productos = productoRepo.listarActivos();

        if (productos.isEmpty()) {
            System.out.println("No hay productos activos en el sistema.");
        } else {
            productos.forEach(p -> System.out.println(
                    "ID: " + p.getId() +
                            " | " + p.getNombre() +
                            " | $" + p.getPrecio() +
                            " | Stock: " + p.getStock()));
        }
    }

    // Modificación de Producto
    private static void modificarProducto() {
        System.out.println("\n-- Modificar Producto --");
        listarProductos();

        Producto prod = null;

        // Bucle de validación para atrapar IDs inexistentes
        while (prod == null) {
            Long id = leerLong("Ingrese el ID del producto a modificar (0 para cancelar): ");
            if (id == 0) return; // Salida de emergencia

            Optional<Producto> prodOpt = productoRepo.buscarPorId(id);

            if (prodOpt.isPresent() && !prodOpt.get().isEliminado()) {
                prod = prodOpt.get(); // Lo encontró, se asigna y rompe el bucle
            } else {
                System.out.println("❌ Error: No se encontro un producto activo con ese ID. Intente nuevamente.");
            }
        }

        System.out.println("Modificando: [" + prod.getNombre() +
                " - $" + prod.getPrecio() +
                " - Stock: " + prod.getStock() + "]");

            // Campos opcionales — scanner directo, blanco conserva valor anterior
            System.out.print("Nuevo nombre (deje en blanco para mantener): ");
            String nuevoNombre = scanner.nextLine().trim();
            if (!nuevoNombre.isEmpty()) prod.setNombre(nuevoNombre);

            System.out.print("Nueva descripcion (deje en blanco para mantener): ");
            String nuevaDesc = scanner.nextLine().trim();
            if (!nuevaDesc.isEmpty()) prod.setDescripcion(nuevaDesc);

            System.out.print("Nueva imagen (deje en blanco para mantener): ");
            String nuevaImagen = scanner.nextLine().trim();
            if (!nuevaImagen.isEmpty()) prod.setImagen(nuevaImagen);

            Boolean nuevaDisp = leerBooleanOpcional("¿Cambiar disponibilidad? (true/false, deje en blanco para mantener '" + prod.getDisponible() + "'): ");
            if (nuevaDisp != null) {
                prod.setDisponible(nuevaDisp);
            }

            System.out.print("Nuevo precio (deje en blanco para mantener): ");
            String strPrecio = scanner.nextLine().trim();
            while (!strPrecio.isEmpty()) {
                try {
                    Double nuevoPrecio = Double.parseDouble(strPrecio);
                    if (nuevoPrecio <= 0) {
                        System.out.println("❌ Error: El precio debe ser mayor a 0.");
                        System.out.print("Nuevo precio (deje en blanco para mantener): ");
                        strPrecio = scanner.nextLine().trim();
                    } else {
                        prod.setPrecio(nuevoPrecio);
                        break;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("❌ Error: Ingrese un valor numerico valido.");
                    System.out.print("Nuevo precio (deje en blanco para mantener): ");
                    strPrecio = scanner.nextLine().trim();
                }
            }

            System.out.print("Nuevo stock (deje en blanco para mantener): ");
            String strStock = scanner.nextLine().trim();
            while (!strStock.isEmpty()) {
                try {
                    Integer nuevoStock = Integer.parseInt(strStock);
                    if (nuevoStock < 0) {
                        System.out.println("❌ Error: El stock no puede ser negativo.");
                        System.out.print("Nuevo stock (deje en blanco para mantener): ");
                        strStock = scanner.nextLine().trim();
                    } else {
                        prod.setStock(nuevoStock);
                        break;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("❌ Error: Ingrese un numero entero valido.");
                    System.out.print("Nuevo stock (deje en blanco para mantener): ");
                    strStock = scanner.nextLine().trim();
                }
            }

            productoRepo.guardar(prod);
            System.out.println("✅ Producto actualizado correctamente.");
    }

    // Baja Lógica de Producto
    private static void bajaProducto() {
        System.out.println("\n-- Baja Logica de Producto --");
        listarProductos();

        Producto prod = null;
        Long id = null;

        // Bucle de validación para atrapar IDs inexistentes o ya eliminados
        while (prod == null) {
            id = leerLong("Ingrese el ID del producto a eliminar (0 para cancelar): ");
            if (id == 0) return; // Salida de emergencia

            Optional<Producto> prodOpt = productoRepo.buscarPorId(id);

            if (prodOpt.isPresent() && !prodOpt.get().isEliminado()) {
                prod = prodOpt.get(); // Lo encontró y está activo, rompe el bucle
            } else {
                System.out.println("❌ Error: El ID ingresado no existe o el producto ya fue dado de baja. Intente nuevamente.");
            }
        }

        // Una vez que sale del bucle, estamos seguros de que el ID es válido
        String nombre = prod.getNombre();
        boolean exito = productoRepo.eliminarLogico(id);

        if (exito) {
            System.out.println("✅ El producto '" + nombre + "' fue dado de baja exitosamente.");
        } else {
            System.out.println("❌ Error interno al intentar dar de baja el producto.");
        }
    }

    // =========================================================================
    //  ***************             SUBMENÚ USUARIOS             ***************
    // =========================================================================
    private static void menuUsuarios() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTION DE USUARIOS ---");
            System.out.println("1. Alta de Usuario");
            System.out.println("2. Modificacion de Usuario");
            System.out.println("3. Baja Logica de Usuario");
            System.out.println("4. Listar Usuarios Activos");
            System.out.println("5. Buscar Usuario por Mail");
            System.out.println("0. Volver al Menu Principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1 -> altaUsuario();
                    case 2 -> modificarUsuario();
                    case 3 -> bajaUsuario();
                    case 4 -> listarUsuarios();
                    case 5 -> buscarUsuarioPorMail();
                    case 0 -> { }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    // Alta de Usuario
    private static void altaUsuario() {
        System.out.println("\n-- Alta de Usuario --");

        String nombre = leerSoloLetras("Ingrese el nombre: ");
        String apellido = leerSoloLetras("Ingrese el apellido: ");

        String mail;
        while (true) {
            mail = leerMail("Ingrese el mail: ");
            // Validacion de unicidad de mail
            if (usuarioRepo.buscarPorMail(mail).isPresent()) {
                System.out.println("❌ Error: Ya existe un usuario activo con ese mail. Intente con otro.");
            } else {
                break;
            }
        }

        String celular = leerCelularOpcional("Ingrese el celular (opcional, deje en blanco para omitir): ");
        String contrasenia = leerPassword("Ingrese la contrasenia: ");
        Rol rol = leerRol("Seleccione el rol (ADMIN / USUARIO): ");

        Usuario nuevoUsuario = Usuario.builder()
                .nombre(nombre)
                .apellido(apellido)
                .mail(mail)
                .celular(celular == null ? "" : celular)
                .contrasenia(contrasenia)
                .rol(rol)
                .eliminado(false)
                .createdAt(LocalDateTime.now())
                .build();

        Usuario guardado = usuarioRepo.guardar(nuevoUsuario);
        System.out.println("✅ Usuario guardado con exito. ID generado: " + guardado.getId());
    }

    // Listado interno de Usuarios
    private static void listarUsuarios() {
        System.out.println("\n-- Usuarios Activos --");
        List<Usuario> usuarios = usuarioRepo.listarActivos();

        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios activos en el sistema.");
        } else {
            usuarios.forEach(u -> System.out.println(
                    "ID: " + u.getId() +
                            " | Nombre: " + u.getNombre() + " " + u.getApellido() +
                            " | Mail: " + u.getMail() +
                            " | Rol: " + u.getRol()));
        }
    }

    // Modificación de Usuario
    private static void modificarUsuario() {
        System.out.println("\n-- Modificar Usuario --");
        listarUsuarios();

        Usuario user = null;

        while (user == null) {
            Long id = leerLong("Ingrese el ID del usuario a modificar (0 para cancelar): ");
            if (id == 0) return;

            Optional<Usuario> userOpt = usuarioRepo.buscarPorId(id);
            if (userOpt.isPresent() && !userOpt.get().isEliminado()) {
                user = userOpt.get();
            } else {
                System.out.println("❌ Error: No se encontro un usuario activo con ese ID.");
            }
        }

        System.out.println("Modificando: [" + user.getNombre() + " " + user.getApellido() + " - " + user.getMail() + "]");

        String nuevoNombre = leerSoloLetrasOpcional("Nuevo nombre (deje en blanco para mantener): ");
        if (nuevoNombre != null) user.setNombre(nuevoNombre);

        String nuevoApellido = leerSoloLetrasOpcional("Nuevo apellido (deje en blanco para mantener): ");
        if (nuevoApellido != null) user.setApellido(nuevoApellido);

        String nuevoCelular = leerCelularOpcional("Nuevo celular (deje en blanco para mantener): ");
        if (nuevoCelular != null) user.setCelular(nuevoCelular);

        String nuevaPass = leerPasswordOpcional("Nueva contrasenia (deje en blanco para mantener): ");
        if (nuevaPass != null) user.setContrasenia(nuevaPass);

        // Lógica especial para validar que el nuevo mail no pise a otro usuario
        while (true) {
            String nuevoMail = leerMailOpcional("Nuevo mail (deje en blanco para mantener): ");
            if (nuevoMail == null) {
                break; // Mantiene el anterior
            }
            if (!nuevoMail.equalsIgnoreCase(user.getMail())) {
                Optional<Usuario> existente = usuarioRepo.buscarPorMail(nuevoMail);
                // Si el mail existe y el ID no es el del usuario que estoy modificando, tira error
                if (existente.isPresent() && !existente.get().getId().equals(user.getId())) {
                    System.out.println("❌ Error: El mail ingresado ya esta en uso por otro usuario.");
                } else {
                    user.setMail(nuevoMail);
                    break;
                }
            } else {
                break; // Ingresó el mismo mail que ya tenía
            }
        }

        usuarioRepo.guardar(user);
        System.out.println("✅ Usuario actualizado correctamente.");
    }

    // Baja Lógica de Usuario
    private static void bajaUsuario() {
        System.out.println("\n-- Baja Logica de Usuario --");
        listarUsuarios();

        Usuario user = null;
        Long id = null;

        while (user == null) {
            id = leerLong("Ingrese el ID del usuario a eliminar (0 para cancelar): ");
            if (id == 0) return;

            Optional<Usuario> userOpt = usuarioRepo.buscarPorId(id);
            if (userOpt.isPresent() && !userOpt.get().isEliminado()) {
                user = userOpt.get();
            } else {
                System.out.println("❌ Error: El ID ingresado no existe o ya fue dado de baja.");
            }
        }

        String nombreCompleto = user.getNombre() + " " + user.getApellido();
        boolean exito = usuarioRepo.eliminarLogico(id);

        if (exito) {
            System.out.println("✅ El usuario '" + nombreCompleto + "' fue dado de baja exitosamente.");
        } else {
            System.out.println("❌ Error interno al intentar dar de baja al usuario.");
        }
    }

    // Buscar Usuario por Mail
    private static void buscarUsuarioPorMail() {
        System.out.println("\n-- Buscar Usuario por Mail --");
        String mail = leerString("Ingrese el mail a buscar: ");

        Optional<Usuario> userOpt = usuarioRepo.buscarPorMail(mail);

        if (userOpt.isPresent()) {
            Usuario u = userOpt.get();
            System.out.println("\nResultados:");
            System.out.println("ID: " + u.getId());
            System.out.println("Nombre Completo: " + u.getNombre() + " " + u.getApellido());
            System.out.println("Mail: " + u.getMail());
            System.out.println("Celular: " + u.getCelular());
            System.out.println("Rol: " + u.getRol());
            // No imprimimos la contraseña
        } else {
            System.out.println("⚠️ No existe ningun usuario activo registrado con ese mail.");
        }
    }

    // =========================================================================
    // ***************           SUBMENÚ PEDIDOS                 ***************
    // =========================================================================
    private static void menuPedidos() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- GESTION DE PEDIDOS ---");
            System.out.println("1. Alta de Pedido");
            System.out.println("2. Cambiar Estado de Pedido");
            System.out.println("3. Baja Logica de Pedido");
            System.out.println("4. Listar Pedidos Activos");
            System.out.println("5. Pedidos por Usuario");
            System.out.println("6. Pedidos por Estado");
            System.out.println("0. Volver al Menu Principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1 -> altaPedido();
                    case 2 -> cambiarEstadoPedido();
                    case 3 -> bajaPedido();
                    case 4 -> listarPedidos();
                    case 5 -> listarPedidosPorUsuario();
                    case 6 -> listarPedidosPorEstado();
                    case 0 -> { }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    // Alta de Pedido
    private static void altaPedido() {
        System.out.println("\n-- Alta de Pedido --");

        // FASE 1: Seleccionar Usuario
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) {
            System.out.println("❌ Error: No hay usuarios activos para asociar al pedido.");
            return;
        }
        System.out.println("\n-- Usuarios Activos --");
        usuarios.forEach(u -> System.out.println("ID: " + u.getId() + " | " + u.getNombre() + " " + u.getApellido()));

        Usuario usuarioSeleccionado = null;
        while (usuarioSeleccionado == null) {
            Long idUsu = leerLong("Ingrese el ID del usuario (0 para cancelar): ");
            if (idUsu == 0) return;
            Optional<Usuario> usuOpt = usuarioRepo.buscarPorId(idUsu);
            if (usuOpt.isPresent() && !usuOpt.get().isEliminado()) {
                usuarioSeleccionado = usuOpt.get();
            } else {
                System.out.println("❌ Error: Usuario invalido.");
            }
        }

        // FASE 2: Seleccionar Forma de Pago
        FormaPago formaPago = leerFormaPago("Seleccione la forma de pago: ");

        // FASE 3: Armar el Carrito temporal (Mapa de ID_Producto -> Cantidad)
        Map<Long, Integer> carrito = new HashMap<>();
        boolean seguirComprando = true;

        while (seguirComprando) {
            System.out.println("\n-- Productos Disponibles --");
            List<Producto> productos = productoRepo.listarActivos();
            boolean hayDisponibles = false;

            for (Producto p : productos) {
                // Descontamos lo que ya ingreso al carrito para mostrar el stock real a esta altura de la compra
                int enCarrito = carrito.getOrDefault(p.getId(), 0);
                int stockRealMostrar = p.getStock() - enCarrito;

                // Validación: debe estar disponible y el stock real debe ser mayor a 0
                if (Boolean.TRUE.equals(p.getDisponible()) && stockRealMostrar > 0) {
                    System.out.println("ID: " + p.getId() + " | " + p.getNombre() + " | $" + p.getPrecio() + " | Stock disponible: " + stockRealMostrar);
                    hayDisponibles = true;
                }
            }

            if (!hayDisponibles) {
                System.out.println("⚠️ No hay productos disponibles con stock en este momento.");
                break;
            }

            Long idProd = leerLong("\nIngrese el ID del producto a agregar (0 para finalizar carga): ");
            if (idProd == 0) break;

            Optional<Producto> prodOpt = productoRepo.buscarPorId(idProd);
            if (prodOpt.isEmpty() || prodOpt.get().isEliminado() || !Boolean.TRUE.equals(prodOpt.get().getDisponible())) {
                System.out.println("❌ Error: Producto invalido o no disponible.");
                continue;
            }

            Producto p = prodOpt.get();

            // Calcula cuánto stock le queda restando lo que ya metió en el carrito virtual en esta misma compra
            int cantidadPreviaEnCarrito = carrito.getOrDefault(p.getId(), 0);
            int stockRealDisponible = p.getStock() - cantidadPreviaEnCarrito;

            if (stockRealDisponible <= 0) {
                System.out.println("❌ Error: Ya no queda stock disponible para agregar de este producto.");
                continue;
            }

            Integer cantidad = leerInteger("Ingrese la cantidad (disponible: " + stockRealDisponible + "): ", 1);
            if (cantidad > stockRealDisponible) {
                System.out.println("❌ Error: Stock insuficiente. Solo quedan " + stockRealDisponible + " unidades.");
                continue;
            }

            // Agregamos al carrito temporal
            carrito.put(p.getId(), cantidadPreviaEnCarrito + cantidad);
            System.out.println("✅ Agregado al carrito: " + cantidad + " x " + p.getNombre());

            seguirComprando = leerRespuestaSN("¿Desea agregar otro producto? (S/N, deje en blanco para NO): ");
        }

        if (carrito.isEmpty()) {
            System.out.println("❌ Cancelando pedido: El pedido debe tener al menos un detalle.");
            return; // Se cancela todo, no cambia la base de datos.
        }

        // FASE 4: TRANSACCIÓN ATÓMICA EN LA BASE DE DATOS
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();

            // 1. Recupera el usuario dentro de esta transaccion
            Usuario usuarioRef = em.find(Usuario.class, usuarioSeleccionado.getId());

            // 2. Crea la instancia del pedido con estado inicial PENDIENTE
            Pedido nuevoPedido = Pedido.builder()
                    .fecha(LocalDate.now())
                    .estado(Estado.PENDIENTE)
                    .formaPago(formaPago)
                    .eliminado(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            // 3. Procesa el carrito: Busca el producto, agrega el detalle y resta el stock
            for (Map.Entry<Long, Integer> item : carrito.entrySet()) {
                Producto prodBD = em.find(Producto.class, item.getKey());

                // El metodo helper addDetallePedido crea el DetallePedido y calcula su subtotal
                nuevoPedido.addDetallePedido(item.getValue(), prodBD);

                // Reduce el stock (al hacer set, Hibernate lo actualiza automáticamente al final)
                prodBD.setStock(prodBD.getStock() - item.getValue());
            }

            // 4. Calcula el total final del pedido
            nuevoPedido.calcularTotal();

            // 5. Como la relación es unidireccional (El usuario es el dueño de la flecha),
            // se agrega el pedido en la lista del usuario para que se guarde la clave foránea.
            usuarioRef.getPedidos().add(nuevoPedido);

            // Persiste todo. Gracias al cascade=ALL, se guarda el Pedido y todos sus Detalles.
            em.persist(nuevoPedido);
            em.merge(usuarioRef);

            em.getTransaction().commit();

            // FASE 5: Mostrar ticket
            System.out.println("\n=============================================");
            System.out.println("✅ PEDIDO CONFIRMADO Y GUARDADO");
            System.out.println("=============================================");
            System.out.println("ID Pedido: " + nuevoPedido.getId());
            System.out.println("Fecha: " + nuevoPedido.getFecha());
            System.out.println("Usuario: " + usuarioRef.getNombre() + " " + usuarioRef.getApellido());
            System.out.println("Forma de pago: " + nuevoPedido.getFormaPago());
            System.out.println("Detalles:");
            nuevoPedido.getDetalles().forEach(d -> System.out.println(
                    "  - " + d.getCantidad() + " x " + d.getProducto().getNombre() + " = $" + d.getSubtotal()));
            System.out.println("---------------------------------------------");
            System.out.println("TOTAL A PAGAR: $" + nuevoPedido.getTotal());
            System.out.println("=============================================");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            } // Si fallo algo, deshacemos todo. El stock vuelve a la normalidad.
            System.out.println("❌ Ocurrio un error critico al guardar el pedido. Transaccion revertida.");
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // Cambiar Estado de Pedido
    private static void cambiarEstadoPedido() {
        System.out.println("\n-- Cambiar Estado de Pedido --");
        listarPedidos(); // Muestra los activos primero

        Long id = leerLong("Ingrese el ID del pedido (0 para cancelar): ");
        if (id == 0) return;

        Optional<Pedido> pedOpt = pedidoRepo.buscarPorId(id);
        if (pedOpt.isPresent() && !pedOpt.get().isEliminado()) {
            Pedido p = pedOpt.get();
            System.out.println("Estado actual: " + p.getEstado());

            Estado nuevoEstado = leerEstado("Seleccione el nuevo estado: ");
            p.setEstado(nuevoEstado);

            pedidoRepo.guardar(p);
            System.out.println("✅ Estado actualizado. Pedido ID: " + p.getId() + " | Nuevo Estado: " + p.getEstado());
        } else {
            System.out.println("❌ Error: No se encontro un pedido activo con ese ID.");
        }
    }

    // Baja Lógica de Pedido
    private static void bajaPedido() {
        System.out.println("\n-- Baja Logica de Pedido --");
        listarPedidos();

        Long id = leerLong("Ingrese el ID del pedido a dar de baja (0 para cancelar): ");
        if (id == 0) return;

        Optional<Pedido> pedOpt = pedidoRepo.buscarPorId(id);
        if (pedOpt.isPresent() && !pedOpt.get().isEliminado()) {
            Double totalPrevio = pedOpt.get().getTotal();

            boolean exito = pedidoRepo.eliminarLogico(id);
            if (exito) {
                System.out.println("✅ Pedido ID " + id + " dado de baja exitosamente. Total: $" + totalPrevio);

                System.out.println("⚠️ Nota: El stock de los productos NO ha sido restaurado.");
            } else {
                System.out.println("❌ Error interno al dar de baja el pedido.");
            }
        } else {
            System.out.println("❌ Error: El ID ingresado no existe o ya fue dado de baja.");
        }
    }

    // Listado general de pedidos
    private static void listarPedidos() {
        System.out.println("\n-- Listado de Pedidos --");
        List<Pedido> pedidos = pedidoRepo.listarActivos();

        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos activos en el sistema.");
            return;
        }

        for (Pedido p : pedidos) {
            // Usamos el helper seguro en lugar de navegar colecciones Lazy
            String nombreUsuario = buscarNombreUsuarioPorPedido(p.getId());

            System.out.println("ID: " + p.getId() +
                    " | Fecha: " + p.getFecha() +
                    " | Estado: " + p.getEstado() +
                    " | Pago: " + p.getFormaPago() +
                    " | Usuario: " + nombreUsuario +
                    " | Total: $" + p.getTotal());
        }
    }

    // Consulta de Pedidos por Usuario
    private static void listarPedidosPorUsuario() {
        System.out.println("\n-- Pedidos por Usuario --");
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios activos.");
            return;
        }

        System.out.println("Usuarios disponibles:");
        usuarios.forEach(u -> System.out.println("ID: " + u.getId() + " | " + u.getNombre() + " " + u.getApellido()));

        Long id = leerLong("\nIngrese el ID del usuario: ");
        List<Pedido> pedidos = usuarioRepo.buscarPedidosPorUsuario(id);

        if (pedidos.isEmpty()) {
            System.out.println("⚠️ El usuario no tiene pedidos activos.");
        } else {
            System.out.println("\nResultados:");
            pedidos.forEach(p -> System.out.println("ID: " + p.getId() + " | Fecha: " + p.getFecha() +
                    " | Estado: " + p.getEstado() + " | Pago: " + p.getFormaPago() + " | Total: $" + p.getTotal()));
        }
    }

    // Consulta JPQL de Pedidos por Estado
    private static void listarPedidosPorEstado() {
        System.out.println("\n-- Pedidos por Estado --");
        Estado estado = leerEstado("Seleccione el estado a buscar: ");

        List<Pedido> pedidos = pedidoRepo.buscarPorEstado(estado);

        if (pedidos.isEmpty()) {
            System.out.println("⚠️ No hay pedidos activos con el estado: " + estado);
        } else {
            System.out.println("\nResultados:");
            for (Pedido p : pedidos) {
                // Usamos el helper seguro en lugar de navegar colecciones Lazy
                String nombreUsuario = buscarNombreUsuarioPorPedido(p.getId());

                System.out.println("ID: " + p.getId() + " | Fecha: " + p.getFecha() +
                        " | Usuario: " + nombreUsuario + " | Total: $" + p.getTotal());
            }
        }

    }



    // =========================================================================
    // ***************              SUBMENÚ REPORTES             ***************
    // =========================================================================
    private static void menuReportes() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n--- REPORTES ---");
            System.out.println("1. Productos por Categoria");
            System.out.println("2. Pedidos por Usuario");
            System.out.println("3. Pedidos por Estado");
            System.out.println("4. Total Facturado");
            System.out.println("0. Volver al Menu Principal");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1 -> listarProductosPorCategoria();
                    case 2 -> listarPedidosPorUsuario();
                    case 3 -> listarPedidosPorEstado();
                    case 4 -> reporteTotalFacturado();
                    case 0 -> { }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    // Consulta JPQL — Productos por Categoría
    private static void listarProductosPorCategoria() {
        System.out.println("\n-- Productos por Categoria --");

        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("No hay categorias disponibles.");
            return;
        }

        categorias.forEach(c -> System.out.println(
                "ID: " + c.getId() + " | Nombre: " + c.getNombre()));

        Long catId = leerLong("Ingrese el ID de la categoria a consultar: ");

        List<Producto> productos = categoriaRepo.buscarProductosPorCategoria(catId);

        if (productos.isEmpty()) {
            System.out.println("⚠️ No se encontraron productos activos en esta categoria.");
        } else {
            System.out.println("\nResultados:");
            productos.forEach(p -> System.out.println(
                    "ID: " + p.getId() +
                            " | " + p.getNombre() +
                            " | $" + p.getPrecio() +
                            " | Stock: " + p.getStock()));
        }
    }

    // HU-21: Reporte de Total Facturado
    private static void reporteTotalFacturado() {
        System.out.println("\n-- Reporte: Total Facturado --");

        // 1. Obtener SÓLO los pedidos con estado TERMINADO usando el repo
        List<Pedido> pedidosTerminados = pedidoRepo.buscarPorEstado(Estado.TERMINADO);

        // Si no hay pedidos terminados, mostrar $0.00
        if (pedidosTerminados.isEmpty()) {
            System.out.println("Total facturado: $0.00");
            System.out.println("⚠️ Nota: No hay pedidos finalizados para contabilizar.");
            return;
        }

        // 2. Sumar los totales usando Streams (como sugiere la consigna)
        double totalFacturado = pedidosTerminados.stream()
                .mapToDouble(p -> p.getTotal() != null ? p.getTotal() : 0.0)
                .sum();

        // 3. Formatear a dos decimales usando Locale.US
        String totalFormateado = String.format(java.util.Locale.US, "%.2f", totalFacturado);

        System.out.println("=============================================");
        System.out.println("          RESUMEN DE FACTURACION             ");
        System.out.println("=============================================");
        System.out.println("Pedidos contabilizados: " + pedidosTerminados.size());
        System.out.println("Total facturado: $" + totalFormateado);
        System.out.println("=============================================");

    }

    // =========================================================================
    // ***************            METODOS AUXILIARES            ***************
    // =========================================================================

    // Metodo auxiliar para leer un Boolean
    private static Boolean leerBoolean(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("true") || input.equals("false")) {
                return input.equals("true");
            }
            System.out.println("❌ Error: Ingrese 'true' o 'false'.");
        }
    }

    // Metodo auxiliar para leer un String valido con bucle
    private static String leerString(String mensaje) {
        String valor = null;
        while (valor == null) {
            System.out.print(mensaje);
            valor = scanner.nextLine().trim();
            if (valor.isEmpty()) {
                System.out.println("❌ Error: Este campo no puede estar vacio. Intente de nuevo.");
                valor = null;
            }
        }
        return valor;
    }

    // Metodo auxiliar para leer un Double valido con bucle
    private static Double leerDouble(String mensaje, double minValor) {
        Double valor = null;
        while (valor == null) {
            System.out.print(mensaje);
            try {
                valor = Double.parseDouble(scanner.nextLine());
                if (valor <= minValor) {
                    System.out.println("❌ Error: El valor debe ser mayor a " + minValor + ". Intente de nuevo.");
                    valor = null;
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Error: Ingrese un valor numerico valido.");
            }
        }
        return valor;
    }

    // Metodo auxiliar para leer un Integer valido con bucle
    private static Integer leerInteger(String mensaje, int minValor) {
        Integer valor = null;
        while (valor == null) {
            System.out.print(mensaje);
            try {
                valor = Integer.parseInt(scanner.nextLine());
                if (valor < minValor) {
                    System.out.println("❌ Error: El valor no puede ser menor a " + minValor + ". Intente de nuevo.");
                    valor = null;
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Error: Ingrese un numero entero valido.");
            }
        }
        return valor;
    }

    // Metodo auxiliar para leer un Long valido con bucle (para IDs)
    private static Long leerLong(String mensaje) {
        Long valor = null;
        while (valor == null) {
            System.out.print(mensaje);
            try {
                valor = Long.parseLong(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Error: Ingrese un numero valido.");
            }
        }
        return valor;
    }

    // Metodo auxiliar para leer un Boolean opcional con bucle (para modificaciones)
    private static Boolean leerBooleanOpcional(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.isEmpty()) {
                return null; // Retorna null si el usuario decide dejarlo en blanco
            }
            if (input.equals("true") || input.equals("false")) {
                return input.equals("true"); // Retorna el valor booleano correcto
            }
            System.out.println("❌ Error: Ingrese 'true', 'false', o deje en blanco para mantener el actual.");
        }
    }

    // Metodo auxiliar para leer un Rol valido (ADMIN o USUARIO)
    private static Rol leerRol(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("ADMIN") || input.equals("USUARIO")) {
                return Rol.valueOf(input);
            }
            System.out.println("❌ Error: Ingrese 'ADMIN' o 'USUARIO'.");
        }
    }

    // Metodo auxiliar para leer una Forma de Pago valida
    private static FormaPago leerFormaPago(String mensaje) {
        while (true) {
            System.out.println("\nFormas de pago disponibles: TARJETA, TRANSFERENCIA, EFECTIVO");
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return FormaPago.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("❌ Error: Ingrese una forma de pago valida de la lista.");
            }
        }
    }

    // Metodo auxiliar para leer un Estado de pedido valido
    private static Estado leerEstado(String mensaje) {
        while (true) {
            System.out.println("\nEstados disponibles: PENDIENTE, CONFIRMADO, TERMINADO, CANCELADO");
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return Estado.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("❌ Error: Ingrese un estado valido de la lista.");
            }
        }
    }

    // Metodo auxiliar para leer un String que puede dejarse en blanco
    private static String leerStringOpcional(String mensaje) {
        System.out.print(mensaje);
        String valor = scanner.nextLine().trim();
        if (valor.isEmpty()) {
            return null; // Retorna null si lo deja en blanco
        }
        return valor;
    }

    // Metodo auxiliar para leer un Mail validando el '@'
    private static String leerMail(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String mail = scanner.nextLine().trim();
            if (mail.isEmpty()) {
                System.out.println("❌ Error: El mail no puede estar vacio.");
            } else if (!mail.contains("@")) {
                System.out.println("❌ Error: Formato invalido. El correo debe contener un '@'.");
            } else {
                return mail;
            }
        }
    }

    // Metodo auxiliar para leer un Mail opcional (para modificaciones)
    private static String leerMailOpcional(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String mail = scanner.nextLine().trim();
            if (mail.isEmpty()) {
                return null; // El usuario decidio no modificarlo
            } else if (!mail.contains("@")) {
                System.out.println("❌ Error: Formato invalido. El correo debe contener un '@'.");
            } else {
                return mail;
            }
        }
    }

    // Metodo auxiliar para leer Contraseña validando min 6 caracteres
    private static String leerPassword(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String pass = scanner.nextLine().trim();
            if (pass.length() < 6) {
                System.out.println("❌ Error: La contrasenia debe tener al menos 6 caracteres.");
            } else {
                return pass;
            }
        }
    }

    // Metodo auxiliar para leer Contraseña opcional (para modificaciones)
    private static String leerPasswordOpcional(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String pass = scanner.nextLine().trim();
            if (pass.isEmpty()) {
                return null; // El usuario decidio no modificarla
            } else if (pass.length() < 6) {
                System.out.println("❌ Error: La contrasenia debe tener al menos 6 caracteres.");
            } else {
                return pass;
            }
        }
    }

    // Metodo auxiliar para leer un texto que SOLO contenga letras (ideal para nombres y apellidos)
    private static String leerSoloLetras(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = scanner.nextLine().trim();

            if (valor.isEmpty()) {
                System.out.println("❌ Error: Este campo no puede estar vacio.");
                // La expresion regular valida: letras de la A a la Z (mayus y minus), acentos, eñes y espacios.
            } else if (!valor.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
                System.out.println("❌ Error: Ingrese un valor valido (solo letras y espacios).");
            } else {
                return valor;
            }
        }
    }

    // Metodo auxiliar para leer solo letras pero opcional (para cuando modificamos un usuario)
    private static String leerSoloLetrasOpcional(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = scanner.nextLine().trim();

            if (valor.isEmpty()) {
                return null; // El usuario decidio no modificar este campo
            } else if (!valor.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
                System.out.println("❌ Error: Ingrese un valor valido (solo letras y espacios).");
            } else {
                return valor;
            }
        }
    }

    // Metodo auxiliar para leer un Celular opcional (solo numeros)
    private static String leerCelularOpcional(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = scanner.nextLine().trim();

            if (valor.isEmpty()) {
                return null; // El usuario decidio omitirlo o no modificarlo
            } else if (!valor.matches("^[0-9]+$")) {
                System.out.println("❌ Error: Ingrese un numero de celular valido (solo numeros, sin espacios ni letras).");
            } else if (valor.length() < 8 || valor.length() > 15) {
                System.out.println("❌ Error: El celular debe tener entre 8 y 15 digitos.");
            } else {
                return valor; // Pasó todas las validaciones
            }
        }
    }

    // Metodo auxiliar para leer respuestas estricta de Si o No (S/N)
    private static boolean leerRespuestaSN(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.equals("S")) {
                return true;
            } else if (input.equals("N") || input.isEmpty()) {
                return false; // Toma la N o el enter vacío como un "No"
            } else {
                System.out.println("❌ Error: Ingrese 'S' para Si, 'N' para No, o deje en blanco para NO.");
            }
        }
    }

    // Helper para buscar el dueño de un pedido
    private static String buscarNombreUsuarioPorPedido(Long idPedido) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // JPQL que busca al Usuario que contiene este idPedido en su coleccion interna
            String jpql = "SELECT u FROM Usuario u JOIN u.pedidos p WHERE p.id = :idPedido AND u.eliminado = false";
            List<Usuario> resultados = em.createQuery(jpql, Usuario.class)
                    .setParameter("idPedido", idPedido)
                    .getResultList();
            if (!resultados.isEmpty()) {
                Usuario u = resultados.get(0);
                return u.getNombre() + " " + u.getApellido();
            }
            return "Usuario Desconocido";
        } catch (Exception e) {
            System.err.println("❌ Error interno al buscar usuario del pedido " + idPedido + ": " + e.getMessage());
            return "Error al buscar";
        } finally {
            em.close();
        }
    }
}