package view;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;


import es.usal.progiii.tools.Esdia;
import model.Cultivo;
import model.Familia;

public class InteractiveView extends BaseView {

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

        do {
            System.out.println("\n--- MENÚ PRINCIPAL ---");
            System.out.println("1. Nuevo cultivo");
            System.out.println("2. Listar todos los cultivos");
            System.out.println("3. Listar cultivos por bancal");
            System.out.println("0. Salir");

            opcion = Esdia.readInt("Opción: ", 0, 3);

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
                case 0:
                    finalizar();
                    break;}
        } while (opcion != 0);}

        
 @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);}

    @Override
    public void mostrarError(String mensaje) {
        System.out.println(Esdia.ANSI_RED + "ERROR: " + mensaje + Esdia.ANSI_RESET);}

    @Override
    public void finalizar() {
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
                mostrarError("Fecha no válida, prueba otra vez");}}}

    private Familia leerFamilia() {
        Familia[] familias = Familia.values();
        System.out.println("Familias disponibles:");
        for (int i = 0; i < familias.length; i++) {
            System.out.println((i + 1) + ". " + familias[i] + " (" + familias[i].getEjemplos() + ")");}
        int n = Esdia.readInt("Elige la familia: ", 1, familias.length);
        return familias[n - 1];}

    private String leerBancal() {
        try {
            List<String> bancales = controlador.getBancales();
            if (bancales.isEmpty()) {
                System.out.println("Todavía no hay bancales, escribe uno nuevo.");
            } else {
                System.out.println("Bancales existentes: " + String.join(", ", bancales));}
        } catch (Exception e) {
            mostrarError(e.getMessage());}
        return Esdia.readString_ne("Bancal (puedes escribir uno nuevo): ");}