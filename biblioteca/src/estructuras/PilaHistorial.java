package estructuras;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

public class PilaHistorial {
    private Deque<String> pila;
    private DateTimeFormatter formatter;

    public PilaHistorial() {
        this.pila = new ArrayDeque<>();
        this.formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    }

    public void agregar(String accion) {
        String timestamp = LocalDateTime.now().format(formatter);
        pila.push(timestamp + " - " + accion);

        if (pila.size() > 100) {
            Deque<String> nuevaPila = new ArrayDeque<>();
            int count = 0;
            for (String item : pila) {
                if (count < 50) {
                    nuevaPila.addLast(item);
                }
                count++;
            }
            pila = nuevaPila;
        }
    }

    public String obtenerReciente() {
        return pila.isEmpty() ? null : pila.peek();
    }

    public String eliminarReciente() {
        return pila.isEmpty() ? null : pila.pop();
    }

    public boolean estaVacia() {
        return pila.isEmpty();
    }

    public void mostrar() {
        if (pila.isEmpty()) {
            System.out.println("  (historial vacío)");
        } else {
            System.out.println("\n=== HISTORIAL (más reciente primero) ===");
            int contador = 1;
            for (String accion : pila) {
                System.out.printf("%3d. %s%n", contador++, accion);
            }
        }
    }

    public int tamaño() {
        return pila.size();
    }

    // Para persistencia
    public Deque<String> getHistorialCompleto() {
        return new ArrayDeque<>(pila);
    }

    public void cargarHistorial(Deque<String> historial) {
        pila.clear();
        if (historial != null) {
            pila.addAll(historial);
        }
    }
}