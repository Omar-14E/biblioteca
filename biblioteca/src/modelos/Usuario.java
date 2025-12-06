package modelos;

import estructuras.ListaPrestamos;
import estructuras.PilaHistorial;

public class Usuario {
    private String dni;
    private String nombre;
    private String email;
    private String telefono;
    private boolean activo;
    private ListaPrestamos prestamos;
    private PilaHistorial historial;

    public Usuario(String dni, String nombre) {
        this(dni, nombre, "", "");
    }

    public Usuario(String dni, String nombre, String email, String telefono) {
        this.dni = dni;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.activo = true;
        this.prestamos = new ListaPrestamos();
        this.historial = new PilaHistorial();
        this.historial.agregar("Usuario creado: " + nombre);
    }

    // Getters
    public String getDni() { return dni; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public boolean isActivo() { return activo; }
    public ListaPrestamos getPrestamos() { return prestamos; }
    public PilaHistorial getHistorial() { return historial; }

    // Setters
    public void setNombre(String nombre) {
        this.nombre = nombre;
        historial.agregar("Nombre actualizado: " + nombre);
    }
    public void setEmail(String email) {
        this.email = email;
        historial.agregar("Email actualizado: " + email);
    }
    public void setTelefono(String telefono) {
        this.telefono = telefono;
        historial.agregar("Teléfono actualizado: " + telefono);
    }

    public void desactivar() {
        this.activo = false;
        historial.agregar("Usuario desactivado");
    }

    public void activar() {
        this.activo = true;
        historial.agregar("Usuario activado");
    }

    public boolean puedePrestar() {
        // Verificar que no tenga más de 3 préstamos activos
        if (prestamos == null) {
            prestamos = new ListaPrestamos();
        }
        return activo && prestamos.obtenerPrestamosActivosUsuario(dni).size() < 3;
    }

    @Override
    public String toString() {
        String estado = activo ? "ACTIVO" : "INACTIVO";
        return String.format("DNI: %s | Nombre: %s | Email: %s | Tel: %s | Estado: %s",
                dni, nombre, email, telefono, estado);
    }

    // Información resumida
    public String infoResumida() {
        if (prestamos == null) {
            prestamos = new ListaPrestamos();
        }
        int prestamosActivos = prestamos.obtenerPrestamosActivosUsuario(dni).size();
        return String.format("%s (%s) - %d préstamo(s) activo(s)", nombre, dni, prestamosActivos);
    }

    // Método para inicializar estructuras si son nulas
    public void inicializarEstructuras() {
        if (prestamos == null) {
            prestamos = new ListaPrestamos();
        }
        if (historial == null) {
            historial = new PilaHistorial();
            historial.agregar("Estructuras inicializadas para usuario: " + nombre);
        }
    }
}