package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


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
        if (bancal == null || bancal.trim().isEmpty()) {throw new HuertoException("El bancal no puede estar vacío");}
        if (fechaSiembra == null) {throw new HuertoException("Hay que indicar la fecha de siembra");}
        if (diasHastaCosecha < 1 || diasHastaCosecha > 730) {throw new HuertoException("Los días hasta la cosecha deben estar entre 1 y 730");}
        if (riegoCadaDias < 1 || riegoCadaDias > diasHastaCosecha) {throw new HuertoException("El riego debe ser cada 1 día como mínimo y no más que los días hasta la cosecha");
        }
    }

    private void validarTarea(TipoTarea tipo, LocalDate fecha, String descripcion) throws HuertoException {
        if (tipo == null) {throw new HuertoException("Hay que indicar el tipo de tarea");}
        if (fecha == null) {throw new HuertoException("Hay que indicar la fecha de la tarea");}
        if (descripcion == null || descripcion.trim().isEmpty()) {throw new HuertoException("La descripción de la tarea no puede estar vacía");}}

    // compruebo que la tarea pertenezca a ese cultivo
    private void comprobarPertenece(Cultivo c, Tarea t) throws HuertoException {
        if (c == null || t == null || !c.getTareas().contains(t)) {
            throw new HuertoException("La tarea no pertenece a este cultivo");
        }}

    // el cultivo está cosechado si tiene alguna tarea de cosecha completada
    private void recalcularCosechado(Cultivo c) {
        boolean cosechado = false;
        for (Tarea t : c.getTareas()) {
            if (t.getTipo() == TipoTarea.COSECHA && t.isCompletada()) {
                cosechado = true;
            }}
        c.setCosechado(cosechado);}

    // comprueba si ya hay una tarea generada y completada de este tipo
    private boolean existeGeneradaCompletada(Cultivo c, TipoTarea tipo) {
        for (Tarea t : c.getTareas()) {
            if (t.isGenerada() && t.isCompletada() && t.getTipo() == tipo) {
                return true;
            }}
            return false;}

    // comprueba si ya hay un riego completado ese día
    private boolean hayRiegoCompletado(Cultivo c, LocalDate fecha) {
        for (Tarea t : c.getTareas()) {
            if (t.getTipo() == TipoTarea.RIEGO && t.isCompletada() && t.getFecha().equals(fecha)) {
                return true;
            }}
        return false;}



    // genera las tareas automáticas que falten en el cultivo
    private void generarTareas(Cultivo c) {
        List<Tarea> tareas = c.getTareas();
        LocalDate siembra = c.getFechaSiembra();
        int dias = c.getDiasHastaCosecha();
        int cada = c.getRiegoCadaDias();
        String especie = c.getEspecie();

        if (!existeGeneradaCompletada(c, TipoTarea.SIEMBRA)) {
            tareas.add(new Tarea(TipoTarea.SIEMBRA, siembra, "Sembrar " + especie, true));
        }

        // riegos: ni el día de siembra ni el de cosecha
        for (int d = cada; d < dias; d += cada) {
            LocalDate fecha = siembra.plusDays(d);
            if (!hayRiegoCompletado(c, fecha)) {
                tareas.add(new Tarea(TipoTarea.RIEGO, fecha, "Regar " + especie, true));
            }}

        if (!existeGeneradaCompletada(c, TipoTarea.ABONADO)) {
            tareas.add(new Tarea(TipoTarea.ABONADO, siembra.plusDays(dias / 2), "Abonar " + especie, true));
        }

        if (!existeGeneradaCompletada(c, TipoTarea.COSECHA)) {
            tareas.add(new Tarea(TipoTarea.COSECHA, siembra.plusDays(dias), "Cosechar " + especie, true));
        }}

        

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra,
            int diasHastaCosecha, int riegoCadaDias) throws HuertoException, RepositoryException {

        validarDatos(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);

        Cultivo c = new Cultivo(especie.trim(), familia, normalizarBancal(bancal),
                fechaSiembra, diasHastaCosecha, riegoCadaDias);

        generarTareas(c);

        repositorio.agregarCultivo(c);
        guardarSiProcede();
        return c;}


    public void modificarCultivo(Cultivo c, String especie, Familia familia, String bancal,
            LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias)
            throws HuertoException, RepositoryException {

        validarDatos(especie, familia, bancal, fechaSiembra, diasHastaCosecha, riegoCadaDias);

        // solo regenero si cambian parámetros que afectan a fechas o descripción
        boolean regenerar = !c.getEspecie().equals(especie.trim()) || !c.getFechaSiembra().equals(fechaSiembra) || c.getDiasHastaCosecha() != diasHastaCosecha
                || c.getRiegoCadaDias() != riegoCadaDias;

        c.setEspecie(especie.trim());
        c.setFamilia(familia);
        c.setBancal(normalizarBancal(bancal));
        c.setFechaSiembra(fechaSiembra);
        c.setDiasHastaCosecha(diasHastaCosecha);
        c.setRiegoCadaDias(riegoCadaDias);

        if (regenerar) {             // borro las generadas pendientes; las completadas y manuales se conservan
            c.getTareas().removeIf(t -> t.isGenerada() && !t.isCompletada());
            generarTareas(c);}

        recalcularCosechado(c);
        repositorio.modificarCultivo(c);
        guardarSiProcede();
    }

    public void eliminarCultivo(Cultivo c) throws RepositoryException {
        repositorio.eliminarCultivo(c);
        guardarSiProcede();}


// Gestión de tareas
// añado una tarea manual (false porque no es de las automáticas)
    public void agregarTareaManual(Cultivo c, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {

        validarTarea(tipo, fecha, descripcion);
        c.getTareas().add(new Tarea(tipo, fecha, descripcion.trim(), false));

        // por si justo añaden una de cosecha ya hecha o algo así
        recalcularCosechado(c);
        repositorio.modificarCultivo(c);
        guardarSiProcede();}


    public void modificarTarea(Cultivo c, Tarea t, TipoTarea tipo, LocalDate fecha, String descripcion)
            throws HuertoException, RepositoryException {

        comprobarPertenece(c, t);
        validarTarea(tipo, fecha, descripcion);

        t.setTipo(tipo);
        t.setFecha(fecha);
        t.setDescripcion(descripcion.trim());


        // recalculo por si le han cambiado el tipo a COSECHA o se lo han quitado
        recalcularCosechado(c);
        repositorio.modificarCultivo(c);
        guardarSiProcede();}


    public void eliminarTarea(Cultivo c, Tarea t) throws HuertoException, RepositoryException {
        comprobarPertenece(c, t);
        c.getTareas().remove(t);

        // si borramos la de cosecha completada, el cultivo deja de estar cosechado
        recalcularCosechado(c);
        repositorio.modificarCultivo(c);
        guardarSiProcede();}

    // marca o desmarca la tarea como hecha
    public void marcarCompletada(Cultivo c, Tarea t, boolean completada)
            throws HuertoException, RepositoryException {

        comprobarPertenece(c, t);
        t.setCompletada(completada);

        // si es la de cosecha, actualiza el estado del cultivo
        recalcularCosechado(c);
        repositorio.modificarCultivo(c);
        guardarSiProcede();}

    // tareas del cultivo ordenadas por fecha y tipo
    public List<Tarea> getTareasOrdenadas(Cultivo c) {
        List<Tarea> lista = new ArrayList<>(c.getTareas());
        lista.sort(Comparator.comparing(Tarea::getFecha).thenComparing(Tarea::getTipo));
        return lista;}


    public boolean isAtrasada(Tarea t) {
        return t.isAtrasada(hoy());}


    // Listado completo, más recientes primero
        public List<Cultivo> getCultivosPorFechaSiembra() throws RepositoryException {
        List<Cultivo> lista = new ArrayList<>(repositorio.getTodosLosCultivos());
        lista.sort(Comparator.comparing(Cultivo::getFechaSiembra).reversed());
        return lista;
    }

        public List<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        String normalizado = normalizarBancal(bancal);
        List<Cultivo> resultado = new ArrayList<>();

        for (Cultivo c : getCultivosPorFechaSiembra()) {
            if (c.getBancal().equals(normalizado)) {
                resultado.add(c);}}
        return resultado;}

    // Los bancales salen de los cultivos que existen. Uso TreeSet para que salgan ordenados y sin repetir
    public List<String> getBancales() throws RepositoryException {
        TreeSet<String> bancales = new TreeSet<>();
        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            bancales.add(c.getBancal());}
        return new ArrayList<>(bancales);}

    // Exportación e importación de cultivos
    public void exportarCultivos(String nombreFichero) throws BackupIOException, RepositoryException {
        exportador.exportarCultivos(repositorio.getTodosLosCultivos(), nombreFichero);}

    // compruebo que el cultivo leído del JSON tiene los campos obligatorios bien
    private boolean esCultivoValido(Cultivo c) {
        if (c == null || c.getId() == null) {return false;}
        try {
            validarDatos(c.getEspecie(), c.getFamilia(), c.getBancal(), c.getFechaSiembra(), c.getDiasHastaCosecha(), c.getRiegoCadaDias());
        } catch (HuertoException e) {
            return false;}
        if (c.getTareas() == null) {
            c.setTareas(new ArrayList<>());}
        for (Tarea t : c.getTareas()) {
            if (t == null || t.getId() == null || t.getTipo() == null || t.getFecha() == null) {
                return false;}}
        return true;}

    // si el cultivo no es válido o ya existe otro con su mismo id (en memoria o repetido en el fichero), lo omito
    public ResultadoImportacion importarCultivos(String nombreFichero)
            throws BackupIOException, RepositoryException {

        List<Cultivo> leidos = exportador.importarCultivos(nombreFichero);

        Set<UUID> idsExistentes = new HashSet<>();
        for (Cultivo existente : repositorio.getTodosLosCultivos()) {
            idsExistentes.add(existente.getId());}

        List<Cultivo> importados = new ArrayList<>();
        int omitidos = 0;

        for (Cultivo c : leidos) {
            if (!esCultivoValido(c) || idsExistentes.contains(c.getId())) {
                omitidos++;
                continue;}
            c.setEspecie(c.getEspecie().trim());
            c.setBancal(normalizarBancal(c.getBancal()));
            recalcularCosechado(c);

            repositorio.agregarCultivo(c);
            idsExistentes.add(c.getId());
            importados.add(c);}

        if (!importados.isEmpty()) {
            guardarSiProcede();}
        return new ResultadoImportacion(importados, omitidos);}

    // Rotación de cultivos
    // hay conflicto si en el mismo bancal hay otro cultivo de la misma familia (salvo OTRAS) a menos de 3 años
    public List<Cultivo> getConflictosRotacion(Familia familia, String bancal, LocalDate fechaSiembra,
            Cultivo excluir) throws RepositoryException {

        List<Cultivo> conflictos = new ArrayList<>();

        if (familia == null || bancal == null || fechaSiembra == null || familia == Familia.OTRAS) {
            return conflictos;}

        String bancalNormalizado = normalizarBancal(bancal);
        LocalDate desde = fechaSiembra.minusYears(3);
        LocalDate hasta = fechaSiembra.plusYears(3);

        for (Cultivo otro : repositorio.getTodosLosCultivos()) {
            // al modificar un cultivo lo excluyo para que no choque consigo mismo
            if (otro.equals(excluir)) {continue;}
            if (otro.getFamilia() == familia
                    && otro.getBancal().equals(bancalNormalizado)
                    && otro.getFechaSiembra().isAfter(desde)
                    && otro.getFechaSiembra().isBefore(hasta)) {conflictos.add(otro);}}
        return conflictos;}

    // Agenda: tareas pendientes hasta dentro de 7 días (incluye las atrasadas)
    public List<TareaCultivo> getAgenda() throws RepositoryException {
        LocalDate limite = hoy().plusDays(7);
        List<TareaCultivo> agenda = new ArrayList<>();

        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            for (Tarea t : c.getTareas()) {if (!t.isCompletada() && !t.getFecha().isAfter(limite)) {
                    agenda.add(new TareaCultivo(c, t));}}}
        ordenarTareas(agenda);
        return agenda;}

    // ordeno por fecha y, si coinciden, por especie
    private void ordenarTareas(List<TareaCultivo> lista) {
        lista.sort(Comparator.comparing((TareaCultivo tc) -> tc.getTarea().getFecha())
                .thenComparing(tc -> tc.getCultivo().getEspecie()));}
   
    // Consulta filtrada para el calendario (bancal y tipo a null significa "todos")
    public List<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea tipo)
            throws HuertoException, RepositoryException {

        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new HuertoException("El rango de fechas no es válido");}

        String bancalNormalizado = (bancal == null) ? null : normalizarBancal(bancal);
        List<TareaCultivo> resultado = new ArrayList<>();

        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            if (bancalNormalizado != null && !c.getBancal().equals(bancalNormalizado)) {
                continue;}
            for (Tarea t : c.getTareas()) {
                boolean dentro = !t.getFecha().isBefore(desde) && !t.getFecha().isAfter(hasta);
                boolean tipoOk = (tipo == null) || t.getTipo() == tipo;
                if (dentro && tipoOk) {
                    resultado.add(new TareaCultivo(c, t));}}}

        ordenarTareas(resultado);
        return resultado;}
    
    
    
            }