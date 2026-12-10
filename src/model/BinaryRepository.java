package model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;



public class BinaryRepository implements IRepository {

    // fichero germina.bin en el home del usuario
    private final Path ruta = Paths.get(System.getProperty("user.home"), "germina.bin");
    // aquí mantengo los cultivos en memoria mientras corre el programa
    private ArrayList<Cultivo> cultivos = new ArrayList<>();

    @SuppressWarnings("unchecked")
    @Override
    public void cargar() throws RepositoryException {

     // si no existe el fichero es la primera ejecución, no es un error
        if (!Files.exists(ruta)) {
            cultivos = new ArrayList<>();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(ruta))) {
       cultivos = (ArrayList<Cultivo>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RepositoryException("No se han podido cargar los datos de " + ruta, e);}
    }

}