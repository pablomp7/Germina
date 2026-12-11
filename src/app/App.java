package app;

import controller.Controller;
import model.BinaryRepository;
import model.IBackupIO;
import model.IRepository;
import model.Model;
import view.BaseView;
import view.InteractiveView;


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
            }
        }}}
