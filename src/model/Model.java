package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;


public class Model {
    private IRepository repositorio;
    private IBackupIO exportador;
    private boolean guardarCadaOperacion;

    public Model(IRepository repositorio, IBackupIO exportador, boolean guardarCadaOperacion) {

        this.repositorio = repositorio;
        this.exportador = exportador;
        this.guardarCadaOperacion = guardarCadaOperacion;
    }

    // Carga los datos y devuelve cuántos cultivos hay
    public int cargarDatos() throws RepositoryException {
        repositorio.cargar();
        return repositorio.getTodosLosCultivos().size();}

}