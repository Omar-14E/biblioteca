package estructuras;

import java.util.ArrayList;
import java.util.List;

public class ArregloCategorias {
    private List<String> categorias;

    public ArregloCategorias() {
        this.categorias = new ArrayList<>();
    }

    public void agregar(String categoria) {
        if (categoria != null && !categoria.trim().isEmpty()) {
            String catNormalizada = categoria.trim().toLowerCase();
            if (!categorias.contains(catNormalizada)) {
                categorias.add(catNormalizada);
            }
        }
    }

    public List<String> listar() {
        return new ArrayList<>(categorias);
    }

    public void mostrar() {
        if (categorias.isEmpty()) {
            System.out.println("  (sin categorías)");
        } else {
            System.out.println("\n=== CATEGORÍAS ===");
            for (int i = 0; i < categorias.size(); i++) {
                System.out.printf("%2d. %s%n", i + 1, categorias.get(i));
            }
        }
    }

    // Para persistencia
    public void cargarCategorias(List<String> cats) {
        if (cats != null) {
            categorias.clear();
            categorias.addAll(cats);
        }
    }
}