package controller;

import java.time.LocalDate;
import java.util.List;

import model.Cultivo;
import model.Familia;
import model.HuertoException;
import model.Model;
import model.RepositoryException;
import view.BaseView;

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
                vista.mostrarMensaje("No hay datos previos (o el fichero está vacío). Parece la primera ejecución.");
            }
        } catch (RepositoryException e) {
            vista.mostrarError("Error al cargar los datos: " + e.getMessage());}

        vista.iniciar();
    }

}