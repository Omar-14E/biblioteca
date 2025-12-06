package modelos;

import java.io.Serializable;

public class Libro implements Serializable {
    private String codigo;
    private String titulo;
    private String autor;
    private String categoria;
    private int anioPublicacion;
    private boolean disponible;
    private int vecesPrestado;

    public Libro(String codigo, String titulo, String autor, String categoria, int anioPublicacion) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.anioPublicacion = anioPublicacion;
        this.disponible = true;
        this.vecesPrestado = 0;
    }

    public Libro(String codigo, String titulo, String autor, String categoria) {
        this(codigo, titulo, autor, categoria, 2000);
    }

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getCategoria() { return categoria; }
    public int getAnioPublicacion() { return anioPublicacion; }
    public boolean isDisponible() { return disponible; }
    public int getVecesPrestado() { return vecesPrestado; }

    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setAutor(String autor) { this.autor = autor; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setAnioPublicacion(int anio) { this.anioPublicacion = anio; }

    public void prestar() {
        if (disponible) {
            disponible = false;
            vecesPrestado++;
        }
    }

    public void devolver() {
        disponible = true;
    }

    public void marcarComoDisponible() {
        disponible = true;
    }

    public void marcarComoPrestado() {
        if (disponible) {
            disponible = false;
            vecesPrestado++;
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Autor: %s | Cat: %s | Año: %d | %s | Prestado: %d veces",
                codigo, titulo, autor, categoria, anioPublicacion,
                disponible ? "Disponible" : "Prestado", vecesPrestado);
    }

    public boolean contienePalabra(String palabra) {
        String textoCompleto = (codigo + " " + titulo + " " + autor + " " + categoria).toLowerCase();
        return textoCompleto.contains(palabra.toLowerCase());
    }
}