package controller;

import java.time.LocalDate;
import java.util.List;

import model.BackupIOException;
import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.Model;
import model.RepositoryException;
import model.ResultadoImportacion;
import view.BaseView;
import model.Tarea;
import model.TipoTarea;
import model.ResultadoImportacion;
import model.BackupIOException;
import model.TareaCultivo;

public class Controller {

    private Model modelo;
    private BaseView vista;

    public Controller(Model modelo, BaseView vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.vista.setControlador(this);
    }

    // Arranque: carga los datos, avisa a la vista y la inicia
    public void iniciar() {
        try {
            int total = modelo.cargarDatos();
            if (total > 0) {
                vista.mostrarMensaje("Se han cargado " + total + " cultivo(s) del fichero anterior.");
            } else {
                vista.mostrarMensaje("No hay datos previos (o el fichero está vacío). Parece la primera ejecución.");}
        } catch (RepositoryException e) {
            vista.mostrarError("Error al cargar los datos: " + e.getMessage());}

        vista.iniciar();
   
        }

    // Al salir guardo el estado y le digo a la vista cómo ha ido
    public void finalizar() {
        try {
            modelo.guardarDatos();
            vista.mostrarMensaje("Datos guardados correctamente.");
        } catch (RepositoryException e) {
            vista.mostrarError("No se han podido guardar los datos: " + e.getMessage());
        }}

    // Las excepciones del modelo las dejo subir hasta la vista, que es la que hace el try/catch
    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra,
            int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException {
        return modelo.agregarCultivo(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);}

    public void modificarCultivo(Cultivo c, String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias)
            throws HuertoException, RepositoryException {modelo.modificarCultivo(c, especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);}

    public void eliminarCultivo(Cultivo c) throws RepositoryException {
        modelo.eliminarCultivo(c);}

// métodos puente modelooo para las tareas
    public void agregarTareaManual(Cultivo c, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {modelo.agregarTareaManual(c, tipo, fecha, descripcion);}
    public void modificarTarea(Cultivo c, Tarea t, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {modelo.modificarTarea(c, t, tipo, fecha, descripcion);}
    public void eliminarTarea(Cultivo c, Tarea t) throws HuertoException, RepositoryException {modelo.eliminarTarea(c, t);}
    public void marcarCompletada(Cultivo c, Tarea t, boolean completada)
            throws HuertoException, RepositoryException {modelo.marcarCompletada(c, t, completada);}
    public List<Tarea> getTareasOrdenadas(Cultivo c) {return modelo.getTareasOrdenadas(c);}
    public boolean isAtrasada(Tarea t) {return modelo.isAtrasada(t);}

    public List<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea tipo)
            throws HuertoException, RepositoryException {
        return modelo.getTareas(desde, hasta, bancal, tipo);}

    public List<Cultivo> getCultivosPorFechaSiembra() throws RepositoryException {return modelo.getCultivosPorFechaSiembra();}

    public List<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {return modelo.getCultivosPorBancal(bancal);}

    public List<String> getBancales() throws RepositoryException {return modelo.getBancales();}

    public LocalDate hoy() {
        return modelo.hoy();}

    public void exportarCultivos(String nombreFichero) throws BackupIOException, RepositoryException {
        modelo.exportarCultivos(nombreFichero);
    }

    public ResultadoImportacion importarCultivos(String nombreFichero)
            throws BackupIOException, RepositoryException {
        return modelo.importarCultivos(nombreFichero);
    }

    public List<Cultivo> getConflictosRotacion(Familia familia, String bancal, LocalDate fechaSiembra,
            Cultivo excluir) throws RepositoryException {
        return modelo.getConflictosRotacion(familia, bancal, fechaSiembra, excluir);}

    public List<TareaCultivo> getAgenda() throws RepositoryException {
        return modelo.getAgenda();}}

