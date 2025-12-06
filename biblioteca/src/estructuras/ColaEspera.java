package estructuras;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

public class ColaEspera {
    private Map<String, Queue<String>> esperaMap;

    public ColaEspera() {
        this.esperaMap = new HashMap<>();
    }

    public void encolar(String codigoLibro, String dniUsuario) {
        if (codigoLibro == null || dniUsuario == null) return;

        esperaMap.computeIfAbsent(codigoLibro, k -> new LinkedList<>()).add(dniUsuario);
        System.out.println("Usuario DNI " + dniUsuario + " agregado a la cola de espera para el libro " + codigoLibro);
    }

    public String desencolar(String codigoLibro) {
        Queue<String> cola = esperaMap.get(codigoLibro);
        if (cola != null && !cola.isEmpty()) {
            String dni = cola.poll();
            if (cola.isEmpty()) {
                esperaMap.remove(codigoLibro);
            }
            return dni;
        }
        return null;
    }

    public boolean tieneEspera(String codigoLibro) {
        Queue<String> cola = esperaMap.get(codigoLibro);
        return cola != null && !cola.isEmpty();
    }

    public void mostrarCola(String codigoLibro) {
        Queue<String> cola = esperaMap.get(codigoLibro);
        if (cola == null || cola.isEmpty()) {
            System.out.println("  (sin espera para el libro " + codigoLibro + ")");
        } else {
            System.out.println("Cola de espera para " + codigoLibro + ":");
            int posicion = 1;
            for (String dni : cola) {
                System.out.printf("  %d. DNI: %s%n", posicion++, dni);
            }
        }
    }

    // Para persistencia
    public Map<String, Queue<String>> getEsperaMap() {
        Map<String, Queue<String>> copia = new HashMap<>();
        for (Map.Entry<String, Queue<String>> entry : esperaMap.entrySet()) {
            copia.put(entry.getKey(), new LinkedList<>(entry.getValue()));
        }
        return copia;
    }

    public void setEsperaMap(Map<String, Queue<String>> nuevoMap) {
        if (nuevoMap != null) {
            esperaMap.clear();
            esperaMap.putAll(nuevoMap);
        }
    }
}