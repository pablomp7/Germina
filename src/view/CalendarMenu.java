package view;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.List;




import controller.Controller;
import es.usal.progiii.calendar.ConsoleCalendar;
import es.usal.progiii.calendar.EventStyle;
import es.usal.progiii.tools.Esdia;
import model.HuertoException;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;

// Submenú del calendario con su propio bucle, fecha de referencia y filtros
public class CalendarMenu {




    private enum Modo { MENSUAL, SEMANAL }

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");



    private final Controller controlador;
    private final BaseView vista;
    private final boolean modoAscii;
    private final ConsoleCalendar calendario;

    private Modo modo = Modo.MENSUAL;
    private LocalDate referencia;
    private String filtroBancal = null;      // null = todos
    private TipoTarea filtroTipo = null;     // null = todos

    public CalendarMenu(Controller controlador, BaseView vista, boolean modoAscii) {
        this.controlador = controlador;
        this.vista = vista;
        this.modoAscii = modoAscii;


        this.calendario = new ConsoleCalendar();
        this.calendario.setModoAscii(modoAscii);




        // uso la fecha hoy del modelo para que todo el programa vaya sincronizado
        this.referencia = controlador.hoy();
        this.calendario.setHoy(controlador.hoy());}

    public void ejecutar() {
        int opcion;
        do {dibujar();
            pintarOpciones();

            opcion = Esdia.readInt("Opción: ", 0, 9);

            switch (opcion) {


                case 1:
                    modo = Modo.MENSUAL;break;
                case 2:
                    modo = Modo.SEMANAL;break;
                case 3:
                    mover(-1);break;
                case 4:
                    mover(1);break;
                case 5:
                    referencia = leerFecha();break;
                case 6:
                    referencia = controlador.hoy();break;
                case 7:
                    filtrarPorBancal();break;
                case 8:
                    filtrarPorTipo();break;
                case 9:
                    filtroBancal = null;
                    filtroTipo = null;
                    break;
                case 0:
                    break;}


        } while (opcion != 0);}



    private void pintarOpciones() {
        System.out.println("\n--- CALENDARIO ---");
        System.out.println("1. Vista mensual      2. Vista semanal");
        System.out.println("3. Anterior           4. Siguiente");
        System.out.println("5. Ir a una fecha     6. Volver a hoy");
        System.out.println("7. Filtrar por bancal 8. Filtrar por tipo de tarea");
        System.out.println("9. Quitar filtros     0. Volver al menú principal");}


        
    private void dibujar() {
        try {
            LocalDate desde;
            LocalDate hasta;
            if (modo == Modo.MENSUAL) {
                YearMonth mes = YearMonth.from(referencia);
                desde = mes.atDay(1);
                hasta = mes.atEndOfMonth();
            } else {
                // la semana empieza en lunes y acaba en domingo
                desde = referencia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                hasta = desde.plusDays(6);}

            List<TareaCultivo> tareas = controlador.getTareas(desde, hasta, filtroBancal, filtroTipo);

            calendario.limpiarEventos();
            calendario.setSubtitulo(subtitulo());

            for (TareaCultivo tc : tareas) {
                Tarea t = tc.getTarea();
                calendario.agregarEvento(t.getFecha(), textoEvento(tc), estilo(t));}

            if (modo == Modo.MENSUAL) {
                calendario.imprimirMes(YearMonth.from(referencia));
            } else {calendario.imprimirSemana(referencia);}
        } catch (HuertoException | RepositoryException e) {vista.mostrarError(e.getMessage());}}




    private String subtitulo() {
        String bancal = (filtroBancal == null) ? "todos" : filtroBancal;
        String tipo = (filtroTipo == null) ? "todos" : filtroTipo.toString();
        return "Bancal: " + bancal + " | Tipo: " + tipo;}



    private String textoEvento(TareaCultivo tc) {
        String separador = modoAscii ? " - " : " · ";
        return tc.getTarea().getTipo() + separador + tc.getCultivo().getEspecie()
                + " (" + tc.getCultivo().getBancal() + ")";}



    private EventStyle estilo(Tarea t) {
        if (t.isCompletada()) {return EventStyle.COMPLETADO;}
        if (controlador.isAtrasada(t)) {return EventStyle.ATRASADO;}
        return EventStyle.NORMAL;}




    private void mover(int cantidad) {
        if (modo == Modo.MENSUAL) {referencia = referencia.plusMonths(cantidad);
        } else {referencia = referencia.plusWeeks(cantidad);}}




    private LocalDate leerFecha() {
        while (true) {
            String texto = Esdia.readString_ne("Fecha (dd/mm/aaaa): ");
            try {return LocalDate.parse(texto.trim(), FORMATO_FECHA);
            } catch (DateTimeParseException e) {vista.mostrarError("Fecha no válida, prueba otra vez");}}}




    private void filtrarPorBancal() {
        try {
            List<String> bancales = controlador.getBancales();
            if (bancales.isEmpty()) {
                vista.mostrarMensaje("Todavía no hay bancales.");
                return;}
            for (int i = 0; i < bancales.size(); i++) {System.out.println((i + 1) + ". " + bancales.get(i));}
            int n = Esdia.readInt("Elige bancal: ", 1, bancales.size());
            filtroBancal = bancales.get(n - 1);
        } catch (RepositoryException e) {vista.mostrarError(e.getMessage());}}



    private void filtrarPorTipo() {
        TipoTarea[] tipos = TipoTarea.values();
        for (int i = 0; i < tipos.length; i++) {System.out.println((i + 1) + ". " + tipos[i]);}
        int n = Esdia.readInt("Elige tipo de tarea: ", 1, tipos.length);
        filtroTipo = tipos[n - 1];}}