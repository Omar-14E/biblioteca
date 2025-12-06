package estructuras;

import modelos.Libro;
import java.util.ArrayList;
import java.util.List;

public class ArbolLibros {
    private NodoAVL raiz;

    public ArbolLibros() {
        this.raiz = null;
    }

    // Insertar libro con balanceo AVL
    public void insertar(Libro libro) {
        this.raiz = insertarAVL(this.raiz, libro);
    }

    private NodoAVL insertarAVL(NodoAVL nodo, Libro libro) {
        if (nodo == null) {
            return new NodoAVL(libro);
        }

        int cmp = libro.getCodigo().compareTo(nodo.libro.getCodigo());

        if (cmp < 0) {
            nodo.izquierdo = insertarAVL(nodo.izquierdo, libro);
        } else if (cmp > 0) {
            nodo.derecho = insertarAVL(nodo.derecho, libro);
        } else {
            nodo.libro = libro; // Actualizar si existe
            return nodo;
        }

        // Actualizar altura
        nodo.altura = 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));

        // Balancear el árbol
        int balance = getBalance(nodo);

        // Casos de desbalance
        if (balance > 1 && libro.getCodigo().compareTo(nodo.izquierdo.libro.getCodigo()) < 0) {
            return rotarDerecha(nodo);
        }

        if (balance < -1 && libro.getCodigo().compareTo(nodo.derecho.libro.getCodigo()) > 0) {
            return rotarIzquierda(nodo);
        }

        if (balance > 1 && libro.getCodigo().compareTo(nodo.izquierdo.libro.getCodigo()) > 0) {
            nodo.izquierdo = rotarIzquierda(nodo.izquierdo);
            return rotarDerecha(nodo);
        }

        if (balance < -1 && libro.getCodigo().compareTo(nodo.derecho.libro.getCodigo()) < 0) {
            nodo.derecho = rotarDerecha(nodo.derecho);
            return rotarIzquierda(nodo);
        }

        return nodo;
    }

    // Buscar por código
    public Libro buscarPorCodigo(String codigo) {
        return buscarPorCodigoRec(raiz, codigo);
    }

    private Libro buscarPorCodigoRec(NodoAVL nodo, String codigo) {
        if (nodo == null) return null;

        int cmp = codigo.compareTo(nodo.libro.getCodigo());
        if (cmp < 0) {
            return buscarPorCodigoRec(nodo.izquierdo, codigo);
        } else if (cmp > 0) {
            return buscarPorCodigoRec(nodo.derecho, codigo);
        } else {
            return nodo.libro;
        }
    }

    // Búsqueda por título
    public List<Libro> buscarPorTitulo(String titulo) {
        List<Libro> resultados = new ArrayList<>();
        buscarPorTituloRec(raiz, titulo.toLowerCase(), resultados);
        return resultados;
    }

    private void buscarPorTituloRec(NodoAVL nodo, String titulo, List<Libro> resultados) {
        if (nodo == null) return;

        buscarPorTituloRec(nodo.izquierdo, titulo, resultados);

        if (nodo.libro.getTitulo().toLowerCase().contains(titulo)) {
            resultados.add(nodo.libro);
        }

        buscarPorTituloRec(nodo.derecho, titulo, resultados);
    }

    // Mostrar en orden
    public void mostrarInOrden() {
        inOrden(raiz);
    }

    private void inOrden(NodoAVL nodo) {
        if (nodo != null) {
            inOrden(nodo.izquierdo);
            System.out.println(nodo.libro);
            inOrden(nodo.derecho);
        }
    }

    // Métodos auxiliares AVL
    private int altura(NodoAVL nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    private int getBalance(NodoAVL nodo) {
        return nodo == null ? 0 : altura(nodo.izquierdo) - altura(nodo.derecho);
    }

    private NodoAVL rotarDerecha(NodoAVL y) {
        NodoAVL x = y.izquierdo;
        NodoAVL T2 = x.derecho;

        x.derecho = y;
        y.izquierdo = T2;

        y.altura = Math.max(altura(y.izquierdo), altura(y.derecho)) + 1;
        x.altura = Math.max(altura(x.izquierdo), altura(x.derecho)) + 1;

        return x;
    }

    private NodoAVL rotarIzquierda(NodoAVL x) {
        NodoAVL y = x.derecho;
        NodoAVL T2 = y.izquierdo;

        y.izquierdo = x;
        x.derecho = T2;

        x.altura = Math.max(altura(x.izquierdo), altura(x.derecho)) + 1;
        y.altura = Math.max(altura(y.izquierdo), altura(y.derecho)) + 1;

        return y;
    }

    // Obtener todos los libros (para persistencia)
    public List<Libro> obtenerTodosLibros() {
        List<Libro> libros = new ArrayList<>();
        obtenerTodosRec(raiz, libros);
        return libros;
    }

    private void obtenerTodosRec(NodoAVL nodo, List<Libro> libros) {
        if (nodo != null) {
            obtenerTodosRec(nodo.izquierdo, libros);
            libros.add(nodo.libro);
            obtenerTodosRec(nodo.derecho, libros);
        }
    }

    // Clase Nodo AVL
    private static class NodoAVL {
        Libro libro;
        NodoAVL izquierdo;
        NodoAVL derecho;
        int altura;

        NodoAVL(Libro libro) {
            this.libro = libro;
            this.altura = 1;
        }
    }
}