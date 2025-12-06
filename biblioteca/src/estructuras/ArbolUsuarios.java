package estructuras;

import modelos.Usuario;
import java.util.ArrayList;
import java.util.List;

public class ArbolUsuarios {
    private NodoUsuario raiz;

    public ArbolUsuarios() {
        this.raiz = null;
    }

    public void insertar(Usuario usuario) {
        this.raiz = insertarRec(this.raiz, usuario);
    }

    private NodoUsuario insertarRec(NodoUsuario nodo, Usuario usuario) {
        if (nodo == null) {
            return new NodoUsuario(usuario);
        }

        int cmp = usuario.getDni().compareTo(nodo.usuario.getDni());
        if (cmp < 0) {
            nodo.izquierdo = insertarRec(nodo.izquierdo, usuario);
        } else if (cmp > 0) {
            nodo.derecho = insertarRec(nodo.derecho, usuario);
        } else {
            nodo.usuario = usuario; // Actualizar si existe
        }

        return nodo;
    }

    public Usuario buscarPorDni(String dni) {
        return buscarPorDniRec(this.raiz, dni);
    }

    private Usuario buscarPorDniRec(NodoUsuario nodo, String dni) {
        if (nodo == null) return null;

        int cmp = dni.compareTo(nodo.usuario.getDni());
        if (cmp < 0) {
            return buscarPorDniRec(nodo.izquierdo, dni);
        } else if (cmp > 0) {
            return buscarPorDniRec(nodo.derecho, dni);
        } else {
            return nodo.usuario;
        }
    }

    public void mostrarInOrden() {
        inOrden(this.raiz);
    }

    private void inOrden(NodoUsuario nodo) {
        if (nodo != null) {
            inOrden(nodo.izquierdo);
            System.out.println(nodo.usuario);
            inOrden(nodo.derecho);
        }
    }

    // Obtener todos los usuarios (para persistencia)
    public List<Usuario> obtenerTodosUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        obtenerTodosRec(raiz, usuarios);
        return usuarios;
    }

    private void obtenerTodosRec(NodoUsuario nodo, List<Usuario> usuarios) {
        if (nodo != null) {
            obtenerTodosRec(nodo.izquierdo, usuarios);
            usuarios.add(nodo.usuario);
            obtenerTodosRec(nodo.derecho, usuarios);
        }
    }

    private static class NodoUsuario {
        Usuario usuario;
        NodoUsuario izquierdo;
        NodoUsuario derecho;

        NodoUsuario(Usuario usuario) {
            this.usuario = usuario;
        }
    }
}