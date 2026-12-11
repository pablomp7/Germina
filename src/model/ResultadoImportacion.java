package model;

import java.util.List;

// Para devolver a la vista qué se ha importado y cuántos se han saltado
public class ResultadoImportacion {

    private final List<Cultivo> importados;
    private final int omitidos;
    public ResultadoImportacion(List<Cultivo> importados, int omitidos) {
        this.importados = importados;
        this.omitidos = omitidos;}

    public List<Cultivo> getImportados() { return importados; }
    public int getOmitidos() { return omitidos; }}