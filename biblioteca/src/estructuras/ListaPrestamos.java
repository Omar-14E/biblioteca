package estructuras;

import modelos.Prestamo;
import java.util.ArrayList;
import java.util.List;

public class ListaPrestamos {
    private Nodo cabeza;
    private int tamaño;

    public ListaPrestamos() {
        this.cabeza = null;
        this.tamaño = 0;
    }

    public void agregar(Prestamo prestamo) {
        Nodo nuevo = new Nodo(prestamo);
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        tamaño++;
    }

    public boolean marcarDevuelto(String codigoLibro, String dniUsuario) {
        Nodo actual = cabeza;
        while (actual != null) {
            Prestamo p = actual.prestamo;
            if (p.getLibro().getCodigo().equals(codigoLibro) &&
                    p.getUsuario().getDni().equals(dniUsuario) &&
                    !p.isDevuelto()) {
                p.devolver();
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public Prestamo buscarPrestamoActivoPorLibro(String codigoLibro) {
        Nodo actual = cabeza;
        while (actual != null) {
            Prestamo p = actual.prestamo;
            if (p.getLibro().getCodigo().equals(codigoLibro) && !p.isDevuelto()) {
                return p;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public List<Prestamo> obtenerPrestamosActivosUsuario(String dniUsuario) {
        List<Prestamo> activos = new ArrayList<>();
        Nodo actual = cabeza;
        while (actual != null) {
            Prestamo p = actual.prestamo;
            if (p.getUsuario().getDni().equals(dniUsuario) && !p.isDevuelto()) {
                activos.add(p);
            }
            actual = actual.siguiente;
        }
        return activos;
    }

    public List<Prestamo> listarTodos() {
        List<Prestamo> lista = new ArrayList<>();
        Nodo actual = cabeza;
        while (actual != null) {
            lista.add(actual.prestamo);
            actual = actual.siguiente;
        }
        return lista;
    }

    public void mostrar() {
        Nodo actual = cabeza;
        if (actual == null) {
            System.out.println("  (sin préstamos registrados)");
        } else {
            System.out.println("\n=== PRÉSTAMOS ===");
            while (actual != null) {
                System.out.println("  " + actual.prestamo);
                actual = actual.siguiente;
            }
            System.out.println("Total: " + tamaño + " préstamo(s)");
        }
    }

    public int getTamaño() {
        return tamaño;
    }

    // Para persistencia
    public List<Prestamo> getTodosPrestamos() {
        return listarTodos();
    }

    public void cargarPrestamos(List<Prestamo> prestamos) {
        cabeza = null;
        tamaño = 0;
        if (prestamos != null) {
            for (Prestamo p : prestamos) {
                agregar(p);
            }
        }
    }

    private static class Nodo {
        Prestamo prestamo;
        Nodo siguiente;

        Nodo(Prestamo prestamo) {
            this.prestamo = prestamo;
        }
    }
}