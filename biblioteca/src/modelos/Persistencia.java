package modelos;

import estructuras.*;
import java.io.*;
import java.util.*;

public class Persistencia{
    private static final String ARCHIVO_LIBROS = "biblioteca_libros.dat";
    private static final String ARCHIVO_USUARIOS = "biblioteca_usuarios.dat";
    private static final String ARCHIVO_PRESTAMOS = "biblioteca_prestamos.dat";
    private static final String ARCHIVO_CATEGORIAS = "biblioteca_categorias.dat";
    private static final String ARCHIVO_COLA_ESPERA = "biblioteca_cola_espera.dat";

    public static boolean guardarDatos(ArbolLibros arbolLibros, ArbolUsuarios arbolUsuarios,
                                       ListaPrestamos listaPrestamos, ArregloCategorias categorias,
                                       ColaEspera colaEspera) {
        try {
            guardarLibros(arbolLibros.obtenerTodosLibros());
            guardarUsuarios(arbolUsuarios.obtenerTodosUsuarios());
            guardarPrestamos(listaPrestamos.getTodosPrestamos());
            guardarCategorias(categorias.listar());
            guardarColaEspera(colaEspera.getEsperaMap());

            System.out.println("Datos guardados exitosamente.");
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar datos: " + e.getMessage());
            return false;
        }
    }

    public static boolean cargarDatos(ArbolLibros arbolLibros, ArbolUsuarios arbolUsuarios,
                                      ListaPrestamos listaPrestamos, ArregloCategorias categorias,
                                      ColaEspera colaEspera) {
        try {
            List<Libro> libros = cargarLibros();
            for (Libro libro : libros) {
                arbolLibros.insertar(libro);
            }

            List<Usuario> usuarios = cargarUsuarios();
            for (Usuario usuario : usuarios) {
                usuario.inicializarEstructuras();
                arbolUsuarios.insertar(usuario);
            }

            List<Prestamo> prestamos = cargarPrestamos(arbolLibros, arbolUsuarios);
            listaPrestamos.cargarPrestamos(prestamos);

            List<String> cats = cargarCategorias();
            categorias.cargarCategorias(cats);

            Map<String, Queue<String>> colaMap = cargarColaEspera();
            colaEspera.setEsperaMap(colaMap);

            System.out.println("Datos cargados exitosamente.");
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No se encontraron datos previos. Se comenzará con datos vacíos.");
            return false;
        }
    }

    private static void guardarLibros(List<Libro> libros) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_LIBROS))) {
            oos.writeObject(libros);
        }
    }

    private static List<Libro> cargarLibros() throws IOException, ClassNotFoundException {
        File archivo = new File(ARCHIVO_LIBROS);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            return (List<Libro>) ois.readObject();
        }
    }

    private static void guardarUsuarios(List<Usuario> usuarios) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_USUARIOS))) {
            oos.writeObject(usuarios);
        }
    }

    private static List<Usuario> cargarUsuarios() throws IOException, ClassNotFoundException {
        File archivo = new File(ARCHIVO_USUARIOS);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            return (List<Usuario>) ois.readObject();
        }
    }

    private static void guardarPrestamos(List<Prestamo> prestamos) throws IOException {
        List<PrestamoSerializable> serializables = new ArrayList<>();
        for (Prestamo p : prestamos) {
            serializables.add(new PrestamoSerializable(p));
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_PRESTAMOS))) {
            oos.writeObject(serializables);
        }
    }

    private static List<Prestamo> cargarPrestamos(ArbolLibros arbolLibros, ArbolUsuarios arbolUsuarios)
            throws IOException, ClassNotFoundException {
        File archivo = new File(ARCHIVO_PRESTAMOS);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            List<PrestamoSerializable> serializables = (List<PrestamoSerializable>) ois.readObject();
            List<Prestamo> prestamos = new ArrayList<>();

            for (PrestamoSerializable ps : serializables) {
                Libro libro = arbolLibros.buscarPorCodigo(ps.codigoLibro);
                Usuario usuario = arbolUsuarios.buscarPorDni(ps.dniUsuario);

                if (libro != null && usuario != null) {
                    Prestamo p = new Prestamo(
                            ps.id, libro, usuario,
                            ps.fechaPrestamo, ps.fechaVencimiento,
                            ps.fechaDevolucion, ps.devuelto,
                            ps.multa, ps.multaPagada
                    );
                    prestamos.add(p);
                    usuario.getPrestamos().agregar(p);
                }
            }
            return prestamos;
        }
    }

    private static void guardarCategorias(List<String> categorias) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_CATEGORIAS))) {
            oos.writeObject(categorias);
        }
    }

    private static List<String> cargarCategorias() throws IOException, ClassNotFoundException {
        File archivo = new File(ARCHIVO_CATEGORIAS);
        if (!archivo.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            return (List<String>) ois.readObject();
        }
    }

    private static void guardarColaEspera(Map<String, Queue<String>> colaMap) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_COLA_ESPERA))) {
            oos.writeObject(new ArrayList<>(colaMap.entrySet()));
        }
    }

    private static Map<String, Queue<String>> cargarColaEspera() throws IOException, ClassNotFoundException {
        File archivo = new File(ARCHIVO_COLA_ESPERA);
        if (!archivo.exists()) {
            return new HashMap<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            List<Map.Entry<String, Queue<String>>> entries =
                    (List<Map.Entry<String, Queue<String>>>) ois.readObject();
            Map<String, Queue<String>> colaMap = new HashMap<>();
            for (Map.Entry<String, Queue<String>> entry : entries) {
                colaMap.put(entry.getKey(), new LinkedList<>(entry.getValue()));
            }
            return colaMap;
        }
    }

    private static class PrestamoSerializable implements Serializable {
        String id;
        String codigoLibro;
        String dniUsuario;
        java.time.LocalDate fechaPrestamo;
        java.time.LocalDate fechaVencimiento;
        java.time.LocalDate fechaDevolucion;
        boolean devuelto;
        double multa;
        boolean multaPagada;

        PrestamoSerializable(Prestamo p) {
            this.id = p.getId();
            this.codigoLibro = p.getLibro().getCodigo();
            this.dniUsuario = p.getUsuario().getDni();
            this.fechaPrestamo = p.getFechaPrestamo();
            this.fechaVencimiento = p.getFechaVencimiento();
            this.fechaDevolucion = p.getFechaDevolucion();
            this.devuelto = p.isDevuelto();
            this.multa = p.getMulta();
            this.multaPagada = p.isMultaPagada();
        }
    }
}