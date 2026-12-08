package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;


public class Tarea implements Serializable {
private static final long serialVersionUID = 1L;

    private UUID id;
    private TipoTarea tipo;
    private LocalDate fecha;
    private String descripcion;
    private boolean completada;
    private boolean generada; // true si la crea el modelo, false si es manual

    public Tarea(TipoTarea tipo, LocalDate fecha, String descripcion, boolean generada) {
        this.id = UUID.randomUUID();
        this.tipo = tipo;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.completada = false;
        this.generada = generada;
    }


    // Una tarea está atrasada si no está completada y su fecha es anterior a hoy.
    // Lo decido aquí en el modelo, la vista solo elige el estilo
    public boolean isAtrasada(LocalDate hoy) {
        return !completada && fecha.isBefore(hoy);}

    public UUID getId() { return id; }


    public TipoTarea getTipo() { return tipo; }
    public void setTipo(TipoTarea tipo) { this.tipo = tipo; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }



    public boolean isCompletada() { return completada; }
    public void setCompletada(boolean completada) { this.completada = completada; }

    public boolean isGenerada() { return generada; }



    // Dos tareas son la misma si tienen el mismo id
    @Override
    public int hashCode() {
        return Objects.hash(id);
}



    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tarea otra = (Tarea) obj;
        return Objects.equals(id, otra.id);}



    @Override
    public String toString() {
        return tipo + " " + fecha + " " + descripcion;}}