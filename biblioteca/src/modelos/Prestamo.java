package modelos;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public class Prestamo implements Serializable {
    private String id;
    private Libro libro;
    private Usuario usuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaVencimiento;
    private LocalDate fechaDevolucion;
    private boolean devuelto;
    private double multa;
    private boolean multaPagada;

    public static final int DIAS_PRESTAMO = 15;
    public static final double MULTA_POR_DIA = 5.0;

    public Prestamo(Libro libro, Usuario usuario) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.libro = libro;
        this.usuario = usuario;
        this.fechaPrestamo = LocalDate.now();
        this.fechaVencimiento = fechaPrestamo.plusDays(DIAS_PRESTAMO);
        this.devuelto = false;
        this.multa = 0.0;
        this.multaPagada = false;
    }

    public Prestamo(String id, Libro libro, Usuario usuario, LocalDate fechaPrestamo,
                    LocalDate fechaVencimiento, LocalDate fechaDevolucion,
                    boolean devuelto, double multa, boolean multaPagada) {
        this.id = id;
        this.libro = libro;
        this.usuario = usuario;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaVencimiento = fechaVencimiento;
        this.fechaDevolucion = fechaDevolucion;
        this.devuelto = devuelto;
        this.multa = multa;
        this.multaPagada = multaPagada;
    }

    public String getId() { return id; }
    public Libro getLibro() { return libro; }
    public Usuario getUsuario() { return usuario; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public boolean isDevuelto() { return devuelto; }
    public double getMulta() { return multa; }
    public boolean isMultaPagada() { return multaPagada; }

    public int getDiasRetraso() {
        if (devuelto && fechaDevolucion != null) {
            if (fechaDevolucion.isAfter(fechaVencimiento)) {
                return (int) ChronoUnit.DAYS.between(fechaVencimiento, fechaDevolucion);
            }
        } else if (!devuelto && LocalDate.now().isAfter(fechaVencimiento)) {
            return (int) ChronoUnit.DAYS.between(fechaVencimiento, LocalDate.now());
        }
        return 0;
    }

    public void calcularMulta() {
        int diasRetraso = getDiasRetraso();
        if (diasRetraso > 0) {
            this.multa = diasRetraso * MULTA_POR_DIA;
        }
    }

    public void devolver() {
        if (!devuelto) {
            this.devuelto = true;
            this.fechaDevolucion = LocalDate.now();
            calcularMulta();
            libro.devolver();

            if (multa > 0) {
                System.out.printf("¡ATENCIÓN! Multa generada: $%.2f por %d días de retraso%n",
                        multa, getDiasRetraso());
            }
        }
    }

    public void pagarMulta() {
        if (multa > 0 && !multaPagada) {
            multaPagada = true;
            System.out.printf("Multa de $%.2f pagada exitosamente.%n", multa);
        }
    }

    public boolean estaVencido() {
        return !devuelto && LocalDate.now().isAfter(fechaVencimiento);
    }

    public String getEstado() {
        if (devuelto) {
            return multa > 0 ? "DEVUELTO CON MULTA" : "DEVUELTO";
        } else if (estaVencido()) {
            return "VENCIDO";
        } else {
            return "ACTIVO";
        }
    }

    @Override
    public String toString() {
        String estado = getEstado();
        return String.format("Préstamo[ID:%s | Libro:%s | Usuario:%s | Fecha:%s | Vence:%s | Estado:%s | Multa:$%.2f]",
                id, libro.getTitulo(), usuario.getNombre(),
                fechaPrestamo, fechaVencimiento, estado, multa);
    }

    public String infoCorta() {
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
        String vencimiento = devuelto ? "Devuelto" :
                (diasRestantes >= 0 ? String.format("Vence en %d días", diasRestantes) : "VENCIDO");

        return String.format("%s -> %s (%s)",
                libro.getCodigo(), usuario.getNombre(), vencimiento);
    }
}