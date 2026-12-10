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
        } while (opcion != 0);}}