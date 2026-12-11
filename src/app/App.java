package app;

import controller.Controller;
import model.BinaryRepository;
import model.IBackupIO;
import model.IRepository;
import model.Model;
import view.BaseView;
import view.InteractiveView;
import model.JSONBackupIO;


public class App {
       public static void main(String[] args) {

       boolean guardarCadaOperacion = false;
        boolean ascii = false;


        // recorro los argumentos a mano

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--save")) {
       
              // el valor tiene que estar justo después

                if (i + 1 >= args.length) {mostrarUso();
                    return;}
                String valor = args[i + 1];
                if (valor.equals("each")) { guardarCadaOperacion = true;
                } else if (valor.equals("exit")) { guardarCadaOperacion = false;
                } else { mostrarUso();
                    return;}

                i++; // me salto el valor
            } else if (args[i].equals("--ascii")) {ascii = true;

            } else {mostrarUso();
                return;
            }}

// ahora hago el MVC con los tipos abstractos
        IRepository repositorio = new BinaryRepository();
        IBackupIO exportador = new JSONBackupIO();
        Model modelo = new Model(repositorio, exportador, guardarCadaOperacion);

        BaseView vista = new InteractiveView(ascii);
        Controller controlador = new Controller(modelo, vista);
        controlador.iniciar();}

    private static void mostrarUso() {
        System.out.println("Uso: java -jar germina.jar [--save each|exit] [--ascii]");
        System.out.println("  --save each   guarda tras cada operación");
        System.out.println("  --save exit   guarda solo al salir (por defecto)");
        System.out.println("  --ascii       calendario solo con caracteres ASCII");
    }}