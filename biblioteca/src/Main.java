import estructuras.*;
import modelos.*;
import java.util.List;

public class Main {
    private static ArbolLibros arbolLibros = new ArbolLibros();
    private static ArbolUsuarios arbolUsuarios = new ArbolUsuarios();
    private static ListaPrestamos listaPrestamos = new ListaPrestamos();
    private static ColaEspera colaEspera = new ColaEspera();
    private static ArregloCategorias categorias = new ArregloCategorias();

    public static void main(String[] args) {
        System.out.println("=== SISTEMA DE GESTIÓN DE BIBLIOTECA ===");
        System.out.println("Cargando datos...");
        Persistencia.cargarDatos(arbolLibros, arbolUsuarios, listaPrestamos, categorias, colaEspera);

        int opcion;
        do {
            InputHelper.limpiarPantalla();
            mostrarMenuPrincipal();
            opcion = InputHelper.leerIntRango("Seleccione una opción: ", 1, 12);

            switch (opcion) {
                case 1: registrarLibro(); break;
                case 2: registrarUsuario(); break;
                case 3: prestarLibro(); break;
                case 4: devolverLibro(); break;
                case 5: buscarLibro(); break;
                case 6: mostrarLibros(); break;
                case 7: mostrarUsuarios(); break;
                case 8: mostrarPrestamos(); break;
                case 9: verificarVencimientos(); break;
                case 10: mostrarCategorias(); break;
                case 11: guardarYSalir(); break;
                case 12: salirSinGuardar(); break;
            }

            if (opcion != 11 && opcion != 12) {
                InputHelper.pausa();
            }
        } while (opcion != 11 && opcion != 12);
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n=== MENÚ PRINCIPAL ===");
        System.out.println("1.  Registrar nuevo libro");
        System.out.println("2.  Registrar nuevo usuario");
        System.out.println("3.  Prestar libro");
        System.out.println("4.  Devolver libro");
        System.out.println("5.  Buscar libro");
        System.out.println("6.  Mostrar todos los libros");
        System.out.println("7.  Mostrar todos los usuarios");
        System.out.println("8.  Mostrar préstamos");
        System.out.println("9.  Verificar préstamos vencidos");
        System.out.println("10. Mostrar categorías");
        System.out.println("11. Guardar y salir");
        System.out.println("12. Salir sin guardar");
        System.out.println("======================");
    }

    private static void registrarLibro() {
        System.out.println("\n=== REGISTRAR NUEVO LIBRO ===");

        String codigo = InputHelper.leerLinea("Código del libro: ");
        if (arbolLibros.buscarPorCodigo(codigo) != null) {
            System.out.println("❌ Ya existe un libro con ese código.");
            return;
        }

        String titulo = InputHelper.leerLinea("Título: ");
        String autor = InputHelper.leerLinea("Autor: ");
        String categoria = InputHelper.leerLinea("Categoría: ");
        int anio = InputHelper.leerInt("Año de publicación: ");

        Libro nuevoLibro = new Libro(codigo, titulo, autor, categoria, anio);
        arbolLibros.insertar(nuevoLibro);
        categorias.agregar(categoria);

        System.out.println("✅ Libro registrado exitosamente.");
    }

    private static void registrarUsuario() {
        System.out.println("\n=== REGISTRAR NUEVO USUARIO ===");

        String dni = InputHelper.leerLinea("DNI (8 dígitos): ");
        if (!InputHelper.validarDNI(dni)) {
            System.out.println("❌ DNI inválido. Debe tener 8 dígitos.");
            return;
        }

        if (arbolUsuarios.buscarPorDni(dni) != null) {
            System.out.println("❌ Ya existe un usuario con ese DNI.");
            return;
        }

        String nombre = InputHelper.leerLinea("Nombre completo: ");
        String email = InputHelper.leerLinea("Email: ");
        String telefono = InputHelper.leerLinea("Teléfono: ");

        Usuario nuevoUsuario = new Usuario(dni, nombre, email, telefono);
        arbolUsuarios.insertar(nuevoUsuario);

        System.out.println("✅ Usuario registrado exitosamente.");
    }

    private static void prestarLibro() {
        System.out.println("\n=== PRESTAR LIBRO ===");

        String codigoLibro = InputHelper.leerLinea("Código del libro: ");
        Libro libro = arbolLibros.buscarPorCodigo(codigoLibro);

        if (libro == null) {
            System.out.println("❌ Libro no encontrado.");
            return;
        }

        String dniUsuario = InputHelper.leerLinea("DNI del usuario: ");
        Usuario usuario = arbolUsuarios.buscarPorDni(dniUsuario);

        if (usuario == null) {
            System.out.println("❌ Usuario no encontrado.");
            return;
        }

        if (!usuario.puedePrestar()) {
            System.out.println("❌ Usuario no puede realizar más préstamos (límite: 3).");
            return;
        }

        if (!libro.isDisponible()) {
            System.out.println("⚠️  Libro no disponible. Agregando a cola de espera...");
            colaEspera.encolar(codigoLibro, dniUsuario);
            usuario.getHistorial().agregar("Agregado a cola de espera para: " + libro.getTitulo());
            return;
        }

        Prestamo prestamo = new Prestamo(libro, usuario);
        libro.prestar();
        usuario.getPrestamos().agregar(prestamo);
        listaPrestamos.agregar(prestamo);

        usuario.getHistorial().agregar("Préstamo realizado: " + libro.getTitulo() + " (ID: " + prestamo.getId() + ")");

        System.out.println("✅ Préstamo realizado exitosamente.");
        System.out.println("ID del préstamo: " + prestamo.getId());
        System.out.println("Fecha de vencimiento: " + prestamo.getFechaVencimiento());
    }

    private static void devolverLibro() {
        System.out.println("\n=== DEVOLVER LIBRO ===");

        String codigoLibro = InputHelper.leerLinea("Código del libro: ");
        String dniUsuario = InputHelper.leerLinea("DNI del usuario: ");

        Libro libro = arbolLibros.buscarPorCodigo(codigoLibro);
        if (libro == null) {
            System.out.println("❌ Libro no encontrado.");
            return;
        }

        Usuario usuario = arbolUsuarios.buscarPorDni(dniUsuario);
        if (usuario == null) {
            System.out.println("❌ Usuario no encontrado.");
            return;
        }

        boolean exito = usuario.getPrestamos().marcarDevuelto(codigoLibro, dniUsuario);

        if (exito) {
            usuario.getHistorial().agregar("Devolución realizada: " + libro.getTitulo());
            System.out.println("✅ Devolución registrada exitosamente.");

            Prestamo prestamo = usuario.getPrestamos().buscarPrestamoActivoPorLibro(codigoLibro);
            if (prestamo != null && prestamo.getMulta() > 0) {
                System.out.printf("⚠️  Multa pendiente: $%.2f%n", prestamo.getMulta());
                boolean pagar = InputHelper.leerSiNo("¿Desea pagar la multa ahora?");
                if (pagar) {
                    prestamo.pagarMulta();
                }
            }

            if (colaEspera.tieneEspera(codigoLibro)) {
                String siguienteDni = colaEspera.desencolar(codigoLibro);
                Usuario siguiente = arbolUsuarios.buscarPorDni(siguienteDni);

                if (siguiente != null && siguiente.puedePrestar()) {
                    libro.prestar();
                    Prestamo nuevoPrestamo = new Prestamo(libro, siguiente);
                    siguiente.getPrestamos().agregar(nuevoPrestamo);
                    listaPrestamos.agregar(nuevoPrestamo);

                    siguiente.getHistorial().agregar("Préstamo asignado desde cola: " + libro.getTitulo());
                    System.out.println("📚 Libro asignado automáticamente a: " + siguiente.getNombre());
                }
            }
        } else {
            System.out.println("❌ No se encontró un préstamo activo de ese libro para este usuario.");
        }
    }

    private static void buscarLibro() {
        System.out.println("\n=== BUSCAR LIBRO ===");
        System.out.println("1. Buscar por código");
        System.out.println("2. Buscar por título");
        System.out.println("3. Buscar por autor");
        System.out.println("4. Buscar por categoría");

        int opcion = InputHelper.leerIntRango("Seleccione tipo de búsqueda: ", 1, 4);
        String termino = InputHelper.leerLinea("Término de búsqueda: ");

        List<Libro> resultados = null;

        switch (opcion) {
            case 1:
                Libro libro = arbolLibros.buscarPorCodigo(termino);
                if (libro != null) {
                    System.out.println("\nResultado encontrado:");
                    System.out.println(libro);
                } else {
                    System.out.println("❌ No se encontró ningún libro con ese código.");
                }
                break;

            case 2:
                resultados = arbolLibros.buscarPorTitulo(termino);
                mostrarResultadosBusqueda(resultados, "título");
                break;

            case 3:
                System.out.println("⚠️  Búsqueda por autor aún no implementada completamente.");
                break;

            case 4:
                System.out.println("⚠️  Búsqueda por categoría aún no implementada completamente.");
                break;
        }
    }

    private static void mostrarResultadosBusqueda(List<Libro> resultados, String criterio) {
        if (resultados == null || resultados.isEmpty()) {
            System.out.println("❌ No se encontraron libros con ese " + criterio + ".");
        } else {
            System.out.println("\n📚 Libros encontrados (" + resultados.size() + "):");
            for (int i = 0; i < resultados.size(); i++) {
                System.out.printf("%2d. %s%n", i + 1, resultados.get(i));
            }
        }
    }

    private static void mostrarLibros() {
        System.out.println("\n=== LISTA DE LIBROS ===");
        arbolLibros.mostrarInOrden();
        System.out.println("\n📊 Total: " + contarLibros() + " libro(s)");
    }

    private static void mostrarUsuarios() {
        System.out.println("\n=== LISTA DE USUARIOS ===");
        arbolUsuarios.mostrarInOrden();

        String dni = InputHelper.leerLinea("\nIngrese DNI para ver detalles (o ENTER para omitir): ");
        if (!dni.isEmpty()) {
            Usuario usuario = arbolUsuarios.buscarPorDni(dni);
            if (usuario != null) {
                System.out.println("\n=== DETALLES DE USUARIO ===");
                System.out.println(usuario);

                System.out.println("\n📚 Préstamos activos:");
                List<Prestamo> activos = usuario.getPrestamos().obtenerPrestamosActivosUsuario(dni);
                if (activos.isEmpty()) {
                    System.out.println("  (sin préstamos activos)");
                } else {
                    for (Prestamo p : activos) {
                        System.out.println("  • " + p.infoCorta());
                    }
                }

                System.out.println("\n📋 Historial (últimas 5 acciones):");
                usuario.getHistorial().mostrar();
            } else {
                System.out.println("❌ Usuario no encontrado.");
            }
        }
    }

    private static void mostrarPrestamos() {
        System.out.println("\n=== PRÉSTAMOS REGISTRADOS ===");
        listaPrestamos.mostrar();

        System.out.println("\n=== PRÉSTAMOS ACTIVOS ===");
        List<Prestamo> todos = listaPrestamos.listarTodos();
        int activos = 0;
        for (Prestamo p : todos) {
            if (!p.isDevuelto()) {
                System.out.println("  " + p.infoCorta());
                activos++;
            }
        }

        if (activos == 0) {
            System.out.println("  (sin préstamos activos)");
        }
    }

    private static void verificarVencimientos() {
        System.out.println("\n=== VERIFICAR PRÉSTAMOS VENCIDOS ===");

        List<Prestamo> todos = listaPrestamos.listarTodos();
        int vencidos = 0;
        double multaTotal = 0;

        for (Prestamo p : todos) {
            if (p.estaVencido()) {
                p.calcularMulta();
                System.out.println("⚠️  " + p);
                vencidos++;
                multaTotal += p.getMulta();
            }
        }

        if (vencidos == 0) {
            System.out.println("✅ No hay préstamos vencidos.");
        } else {
            System.out.printf("\n📊 Resumen: %d préstamo(s) vencido(s)%n", vencidos);
            System.out.printf("💰 Multa total pendiente: $%.2f%n", multaTotal);
        }
    }

    private static void mostrarCategorias() {
        categorias.mostrar();
    }

    private static void guardarYSalir() {
        System.out.println("\n💾 Guardando datos...");
        boolean exito = Persistencia.guardarDatos(arbolLibros, arbolUsuarios, listaPrestamos, categorias, colaEspera);

        if (exito) {
            System.out.println("✅ Datos guardados exitosamente.");
        } else {
            System.out.println("⚠️  Hubo problemas al guardar algunos datos.");
        }

        System.out.println("👋 ¡Hasta pronto!");
    }

    private static void salirSinGuardar() {
        System.out.println("\n⚠️  ADVERTENCIA: Los cambios no guardados se perderán.");
        boolean confirmar = InputHelper.leerSiNo("¿Está seguro de salir sin guardar?");

        if (confirmar) {
            System.out.println("👋 ¡Hasta pronto!");
            System.exit(0);
        }
    }

    private static int contarLibros() {
        List<Libro> libros = arbolLibros.obtenerTodosLibros();
        return libros.size();
    }
}