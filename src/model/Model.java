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

    public void guardarDatos() throws RepositoryException {
        repositorio.guardar();}

    // lo llamo después de cada operación que modifica datos
    private void guardarSiProcede() throws RepositoryException {
        if (guardarCadaOperacion) {
            repositorio.guardar();}}

    public LocalDate hoy() {
        return LocalDate.now();}

    // el bancal se normaliza: sin espacios sobrantes y en mayúsculas
    private String normalizarBancal(String bancal) {
        return bancal.trim().toUpperCase();}

    // Validaciones de las reglas de negocio

    private void validarDatos(String especie, Familia familia, String bancal, LocalDate fechaSiembra,
           
        int diasHastaCosecha, int riegoCadaDias) throws HuertoException {

        if (especie == null || especie.trim().isEmpty()) {throw new HuertoException("La especie no puede estar vacía");}
        if (familia == null) {throw new HuertoException("Hay que indicar una familia");}
        if (bancal.trim().isEmpty()) {throw new HuertoException("El bancal no puede estar vacío");}
        if (fechaSiembra == null) {throw new HuertoException("Hay que indicar la fecha de siembra");}
        if (diasHastaCosecha < 1 || diasHastaCosecha > 730) {throw new HuertoException("Los días hasta la cosecha deben estar entre 1 y 730");}
        if (riegoCadaDias < 1 || riegoCadaDias > diasHastaCosecha) {throw new HuertoException("El riego debe ser cada 1 día como mínimo y no más que los días hasta la cosecha");
        }
    }

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra,
            int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException {

        validarDatos(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);

        Cultivo c = new Cultivo(especie.trim(), familia, normalizarBancal(bancal),
                fechaSiembra, diasHastaCosecha, riegoCadaDias);

        repositorio.agregarCultivo(c);
        guardarSiProcede();
        return c;
    }
}