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

}