package model;

// Clase que junta un cultivo con una de sus tareas.
// La uso para el calendario y la agenda
public class TareaCultivo {

    private final Cultivo cultivo;
    private final Tarea tarea;

    public TareaCultivo(Cultivo cultivo, Tarea tarea) {
        this.cultivo = cultivo;
        this.tarea = tarea;}

    public Cultivo getCultivo() { return cultivo; }
    public Tarea getTarea() { return tarea; }
}