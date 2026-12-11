package view;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;


import es.usal.progiii.tools.Esdia;
import model.Cultivo;
import model.Familia;
import model.ResultadoImportacion;
import model.Tarea;
import model.TipoTarea;
import model.TareaCultivo;

public class InteractiveView extends BaseView {

    // Me guardo el formato aquí para no tener que escribirlo cada vez que pido o muestro una fecha
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private boolean modoAscii;
    public InteractiveView(boolean modoAscii) {
        this.modoAscii = modoAscii;
    }

    @Override
    public void iniciar() {
        System.out.println("=====================================");
        System.out.println("   GERMINA - Gestor de huertos");
        System.out.println("=====================================");

        int opcion;

// Bucle principal del menú, de aquí no salgo hasta que pulse el 0
        do {
            System.out.println("\n--- MENÚ PRINCIPAL ---");
            System.out.println("1. Nuevo cultivo");
            System.out.println("2. Listar todos los cultivos");
            System.out.println("3. Listar cultivos por bancal");
            System.out.println("4. Exportar / importar (JSON)");
            System.out.println("5. Agenda (próximos 7 días)");
            System.out.println("6. Calendario");
            System.out.println("0. Salir");

            opcion = Esdia.readInt("Opción: ", 0, 6);

            switch (opcion) {
                case 1:
                    nuevoCultivo();
                    break;
                case 2:
                    listarTodos();
                    break;
                case 3:
                    listarPorBancal();
                    break;
                case 4:
                    menuExportarImportar();
                    break;
                case 5:
                    agenda();
                    break;
                case 6:
                    // lo creo aquí porque el controlador se asigna después de crear la vista
                    new CalendarMenu(controlador, this, modoAscii).ejecutar();
                    break;
                case 0:
                    finalizar();
                    break;}
        } while (opcion != 0);
    }
        
 @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);}

    @Override
    public void mostrarError(String mensaje) {
        // Uso las constantes de Esdia para que los errores salgan en rojo y se vean bien
        System.out.println(Esdia.ANSI_RED + "ERROR: " + mensaje + Esdia.ANSI_RESET);}

    @Override
    public void finalizar() {
        // Aviso al controlador antes de cerrar para que guarde los datos en el fichero
        controlador.finalizar();
        System.out.println("¡Hasta pronto!");}

    //  Utilidades de entrada 
    // Pido una fecha hasta que se escriba bien

    private LocalDate leerFecha(String prompt) {
        while (true) {
            String texto = Esdia.readString_ne(prompt + " (dd/mm/aaaa): ");
            try {
                return LocalDate.parse(texto.trim(), FORMATO_FECHA);
            } catch (DateTimeParseException e) {
                // Si el formato falla, salto al catch y vuelvo a empezar el bucle
                mostrarError("Fecha no válida, prueba otra vez");}}}

// pa modificar. si pulsa intro sin escribir nada se queda con el valor que tenía
    private String leerTextoOpcional(String nombre, String actual) {
        String texto = Esdia.readString(nombre + " [" + actual + "] (intro = igual): ").trim();
        return texto.isEmpty() ? actual : texto;}

    private LocalDate leerFechaOpcional(String nombre, LocalDate actual) {
        while (true) {
            String texto = Esdia.readString(nombre + " [" + actual.format(FORMATO_FECHA) + "] (intro = igual): ").trim();
            if (texto.isEmpty()) {return actual;}
            try {return LocalDate.parse(texto, FORMATO_FECHA);
            } catch (DateTimeParseException e) {mostrarError("Fecha no válida (dd/mm/aaaa)");}}}

    private int leerEnteroOpcional(String nombre, int actual, int min, int max) {
        while (true) {
            String texto = Esdia.readString(nombre + " [" + actual + "] (intro = igual): ").trim();
            if (texto.isEmpty()) {
                return actual;}
            try {
                int n = Integer.parseInt(texto);
                if (n >= min && n <= max) {
                    return n;}
                mostrarError("Tiene que estar entre " + min + " y " + max);
            } catch (NumberFormatException e) {mostrarError("Número no válido");}}}

    private Familia leerFamilia() {
        // Saco todos los valores del enum para pintarlos numerados desde el 1
        Familia[] familias = Familia.values();
        System.out.println("Familias disponibles:");
        for (int i = 0; i < familias.length; i++) {
            System.out.println((i + 1) + ". " + familias[i] + " (" + familias[i].getEjemplos() + ")");}
        int n = Esdia.readInt("Elige la familia: ", 1, familias.length);
        // Resto 1 porque al usuario le muestro desde el 1 pero el array empieza en 0
        return familias[n - 1];}

    private Familia leerFamiliaOpcional(Familia actual) {
        Familia[] familias = Familia.values();
        for (int i = 0; i < familias.length; i++) {
            System.out.println((i + 1) + ". " + familias[i] + " (" + familias[i].getEjemplos() + ")");}
        int n = Esdia.readInt("Familia [" + actual + "] (0 = igual): ", 0, familias.length);
        return n == 0 ? actual : familias[n - 1];}

    private TipoTarea leerTipoTarea() {
        TipoTarea[] tipos = TipoTarea.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);}
        int n = Esdia.readInt("Tipo de tarea: ", 1, tipos.length);return tipos[n - 1];}

    private TipoTarea leerTipoTareaOpcional(TipoTarea actual) {
        TipoTarea[] tipos = TipoTarea.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i]);}
        int n = Esdia.readInt("Tipo [" + actual + "] (0 = igual): ", 0, tipos.length); return n == 0 ? actual : tipos[n - 1];}



    private String leerBancal() {
        try {
            // Le enseño al usuario los bancales que ya existen por si quiere reutilizar uno
            List<String> bancales = controlador.getBancales();
            if (bancales.isEmpty()) {
                System.out.println("Todavía no hay bancales, escribe uno nuevo.");
            } else {
                System.out.println("Bancales existentes: " + String.join(", ", bancales));}
        } catch (Exception e) {
            mostrarError(e.getMessage());}
        return Esdia.readString_ne("Bancal (puedes escribir uno nuevo): ");}


          // Opciones del menú

    private void nuevoCultivo() {
        System.out.println("\n--- NUEVO CULTIVO ---");

        String especie = Esdia.readString_ne("Especie: ");
        Familia familia = leerFamilia();
        String bancal = leerBancal();
        LocalDate fecha = leerFecha("Fecha de siembra");
        int dias = Esdia.readInt("Días hasta la cosecha (1-730): ", 1, 730);
        // El máximo de días entre riegos lo limito a los días que tarda en cosecharse
        int riego = Esdia.readInt("Regar cada cuántos días: ", 1, dias);
        // aviso de rotación antes de crear el cultivo
        if (!confirmarRotacion(familia, bancal, fecha, null)) {
            mostrarMensaje("Operación cancelada.");
            return;}

        try {
            // Se lo mando al controlador y que él se encargue de validarlo y guardarlo
            Cultivo c = controlador.agregarCultivo(especie, familia, bancal, fecha, dias, riego);
            mostrarMensaje("Cultivo creado: " + c);
        


        } catch (Exception e) {
            // Si el modelo lanza HuertoException o falla el guardado, lo pillo aquí para que no pete el programa
            mostrarError(e.getMessage());
        }}

    
        private void listarTodos() {
        try {
            mostrarListado(controlador.getCultivosPorFechaSiembra());
        } catch (Exception e) {
            mostrarError(e.getMessage());}}





    
            private void listarPorBancal() {
        try {
            List<String> bancales = controlador.getBancales();
            if (bancales.isEmpty()) {
                mostrarMensaje("No hay bancales todavía.");
                return;}

            // Muestro la lista numerada para elegir uno sin tener que escribirlo a mano
            for (int i = 0; i < bancales.size(); i++) {
                System.out.println((i + 1) + ". " + bancales.get(i));
            }
            int n = Esdia.readInt("Elige bancal: ", 1, bancales.size());


            mostrarListado(controlador.getCultivosPorBancal(bancales.get(n - 1)));
        } catch (Exception e) {
            mostrarError(e.getMessage());}}

    


    // sirve para los dos listados; al final deja elegir uno para abrir el detalle
    private void mostrarListado(List<Cultivo> cultivos) {
        if (cultivos.isEmpty()) {
            mostrarMensaje("No hay cultivos que mostrar.");
            return;}

        for (int i = 0; i < cultivos.size(); i++) {
            Cultivo c = cultivos.get(i);
            System.out.println((i + 1) + ". " + c.getEspecie() + " | " + c.getBancal()
                    + " | siembra: " + c.getFechaSiembra().format(FORMATO_FECHA)
                    + (c.isCosechado() ? " | COSECHADO" : ""));}

        int n = Esdia.readInt("Número de cultivo para ver el detalle (0 = volver): ", 0, cultivos.size());
        if (n != 0) {
            mostrarDetalle(cultivos.get(n - 1));}}

    // Submenú del cultivo seleccionado
    private void mostrarDetalle(Cultivo c) {
        boolean seguir = true;

        while (seguir) {
            
            pintarDetalle(c);

            System.out.println("\n1. Modificar cultivo");
            System.out.println("2. Añadir tarea manual");
            System.out.println("3. Gestionar una tarea");
            System.out.println("4. Eliminar cultivo");
            System.out.println("0. Volver");

            int opcion = Esdia.readInt("Opción: ", 0, 4);

            switch (opcion) {
                case 1:
                    modificarCultivo(c);
                    break;
                case 2:
                    anadirTarea(c);
                    break;
                case 3:
                    gestionarTarea(c);
                    break;
                case 4:
                    // si lo borro salgo del bucle porque el cultivo ya no existe
                    if (eliminarCultivo(c)) {
                        seguir = false;}
                    break;
                case 0:
                    seguir = false;
                    break;}
                }}
    
    private void pintarDetalle(Cultivo c) {
        System.out.println("\n--- DETALLE DEL CULTIVO ---");
        System.out.println("Especie: " + c.getEspecie());
        System.out.println("Familia: " + c.getFamilia());
        System.out.println("Bancal: " + c.getBancal());
        System.out.println("Fecha de siembra: " + c.getFechaSiembra().format(FORMATO_FECHA));
        System.out.println("Días hasta la cosecha: " + c.getDiasHastaCosecha());
        System.out.println("Fecha prevista de cosecha: " + c.getFechaCosecha().format(FORMATO_FECHA));
        System.out.println("Riego cada " + c.getRiegoCadaDias() + " días");
        System.out.println("Estado: " + (c.isCosechado() ? "cosechado" : "en cultivo"));

        List<Tarea> tareas = controlador.getTareasOrdenadas(c);
        System.out.println("\nTareas (" + tareas.size() + "):");
        if (tareas.isEmpty()) {
            System.out.println("  (ninguna)");}
        for (int i = 0; i < tareas.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + describirTarea(tareas.get(i)));}}

    // [x] hecha, [ ] pendiente; avisa si está atrasada o si la metimos a mano
    private String describirTarea(Tarea t) {
        String estado = t.isCompletada() ? "[x]" : "[ ]";
        String extra = "";
        if (controlador.isAtrasada(t)) {
            extra += " ¡ATRASADA!";}
        if (!t.isGenerada()) {
            extra += " (manual)";}
        return estado + " " + t.getFecha().format(FORMATO_FECHA) + " " + t.getTipo()
                + " - " + t.getDescripcion() + extra;}

    private void modificarCultivo(Cultivo c) {
        System.out.println("\n--- MODIFICAR CULTIVO (intro para dejar igual) ---");

        String especie = leerTextoOpcional("Especie", c.getEspecie());
        Familia familia = leerFamiliaOpcional(c.getFamilia());
        String bancal = leerTextoOpcional("Bancal", c.getBancal());
        LocalDate fecha = leerFechaOpcional("Fecha de siembra", c.getFechaSiembra());
        int dias = leerEnteroOpcional("Días hasta la cosecha", c.getDiasHastaCosecha(), 1, 730);
        int riego = leerEnteroOpcional("Riego cada (días)", c.getRiegoCadaDias(), 1, dias);
    // paso "c" para que no choque consigo mismo al editar
        if (!confirmarRotacion(familia, bancal, fecha, c)) {
            mostrarMensaje("Modificación cancelada.");
            return;}

        try {
            controlador.modificarCultivo(c, especie, familia, bancal, fecha, dias, riego);
            mostrarMensaje("Cultivo modificado.");
        } catch (Exception e) {
            mostrarError(e.getMessage());}}

    private boolean eliminarCultivo(Cultivo c) {
        boolean seguro = Esdia.siOno("¿Seguro que quieres eliminar el cultivo y todas sus tareas?");
        if (!seguro) {
            return false;}
        try {
            controlador.eliminarCultivo(c);
            mostrarMensaje("Cultivo eliminado.");
            return true;
        } catch (Exception e) {
            mostrarError(e.getMessage());
            return false;}}

        // Alta y gestión de tareas del cultivo
        private void anadirTarea(Cultivo c) {
        System.out.println("\n--- NUEVA TAREA MANUAL ---");

        TipoTarea tipo = leerTipoTarea();
        LocalDate fecha = leerFecha("Fecha de la tarea");
        String descripcion = Esdia.readString_ne("Descripción: ");

        try {
            controlador.agregarTareaManual(c, tipo, fecha, descripcion);
            mostrarMensaje("Tarea añadida.");
        } catch (Exception e) {mostrarError(e.getMessage());}}

        private void gestionarTarea(Cultivo c) {
        List<Tarea> tareas = controlador.getTareasOrdenadas(c);
        if (tareas.isEmpty()) {
            mostrarMensaje("Este cultivo no tiene tareas.");
            return;}

        // pinto la lista numerada para que elija cuál tocar
        for (int i = 0; i < tareas.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + describirTarea(tareas.get(i)));}
        int n = Esdia.readInt("Número de tarea (0 = cancelar): ", 0, tareas.size());
        if (n == 0) {
            return;}
        Tarea t = tareas.get(n - 1);

        System.out.println("1. Marcar como completada / pendiente");
        System.out.println("2. Modificar");
        System.out.println("3. Eliminar");
        System.out.println("0. Cancelar");
        int opcion = Esdia.readInt("Opción: ", 0, 3);

        try {
            switch (opcion) {
                case 1:
                    controlador.marcarCompletada(c, t, !t.isCompletada());
                    mostrarMensaje(t.isCompletada() ? "Tarea completada." : "Tarea pendiente otra vez.");
                    break;
                case 2:
                    TipoTarea tipo = leerTipoTareaOpcional(t.getTipo());
                    LocalDate fecha = leerFechaOpcional("Fecha", t.getFecha());
                    String descripcion = leerTextoOpcional("Descripción", t.getDescripcion());
                    controlador.modificarTarea(c, t, tipo, fecha, descripcion);
                    mostrarMensaje("Tarea modificada.");
                    break;
                case 3:
                    if (Esdia.siOno("¿Eliminar la tarea?")) {
                        controlador.eliminarTarea(c, t);
                        mostrarMensaje("Tarea eliminada.");}
                    break;
                case 0:
                    break;}
        } catch (Exception e) {mostrarError(e.getMessage());}}
    


        //Exportar e importar el menu

    private void menuExportarImportar() {
        System.out.println("\n--- EXPORTAR / IMPORTAR ---");
        System.out.println("1. Exportar cultivos a un fichero JSON");
        System.out.println("2. Importar cultivos desde un fichero JSON");
        System.out.println("0. Volver");

        int opcion = Esdia.readInt("Opción: ", 0, 2);

        try {
            switch (opcion) {
                case 1:
                    String destino = Esdia.readString_ne("Nombre del fichero (en tu carpeta personal, ej. huerto.json): ");
                    controlador.exportarCultivos(destino);
                    mostrarMensaje("Cultivos exportados a " + destino.trim());
                    break;
                case 2:
                    String origen = Esdia.readString_ne("Nombre del fichero a importar (en tu carpeta personal): ");
                    ResultadoImportacion r = controlador.importarCultivos(origen);

                    mostrarMensaje("Cultivos importados: " + r.getImportados().size());
                    for (Cultivo c : r.getImportados()) {
                        System.out.println("  - " + c);}
                    if (r.getOmitidos() > 0) {
                        mostrarMensaje("Omitidos (id repetido o datos no válidos): " + r.getOmitidos());}
                    break;
                case 0:
                    break;
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }}

        // Comprueba rotación y pregunta si seguir en caso de conflicto
    private boolean confirmarRotacion(Familia familia, String bancal, LocalDate fecha, Cultivo excluir) {
        try {
            List<Cultivo> conflictos = controlador.getConflictosRotacion(familia, bancal, fecha, excluir);
            if (conflictos.isEmpty()) {
                return true;}

            System.out.println("\n¡AVISO DE ROTACIÓN! En el bancal " + bancal.trim().toUpperCase()
                    + " hay cultivos de la misma familia (" + familia + ") a menos de 3 años:");
            for (Cultivo otro : conflictos) {
                System.out.println("  - " + otro.getEspecie() + ", sembrado el "
                        + otro.getFechaSiembra().format(FORMATO_FECHA));}
            return Esdia.siOno("¿Quieres continuar de todas formas?");
        } catch (Exception e) {
            mostrarError(e.getMessage());
            return false;}}

    // Agenda de tareas pendientes en los próximos 7 días o atrasadas
    private void agenda() {
        boolean seguir = true;

        // recargo la lista en cada vuelta para que desaparezcan las que voy marcando
        while (seguir) {
            try {
                List<TareaCultivo> pendientes = controlador.getAgenda();

                System.out.println("\n--- AGENDA (próximos 7 días y atrasadas) ---");
                if (pendientes.isEmpty()) {
                    mostrarMensaje("No hay tareas pendientes en los próximos 7 días.");
                    return;}

                for (int i = 0; i < pendientes.size(); i++) {
                    TareaCultivo tc = pendientes.get(i);
                    Tarea t = tc.getTarea();
                    System.out.println((i + 1) + ". " + t.getFecha().format(FORMATO_FECHA)
                            + " " + t.getTipo() + " - " + tc.getCultivo().getEspecie()
                            + " (" + tc.getCultivo().getBancal() + ")"
                            + (controlador.isAtrasada(t) ? " ¡ATRASADA!" : ""));}

                int n = Esdia.readInt("Número de tarea para marcarla como completada (0 = volver): ",
                        0, pendientes.size());
                if (n == 0) {
                    seguir = false;
                } else {
                    TareaCultivo elegida = pendientes.get(n - 1);
                    controlador.marcarCompletada(elegida.getCultivo(), elegida.getTarea(), true);
                    mostrarMensaje("Tarea completada.");}
            } catch (Exception e) {
                mostrarError(e.getMessage());
                seguir = false;}
            }
        }}