package model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.nio.file.StandardCopyOption;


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
            return;}

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(ruta))) {
    cultivos = (ArrayList<Cultivo>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RepositoryException("No se han podido cargar los datos de " + ruta, e);
        }}



    @Override
    public void guardar() throws RepositoryException {
        // guardo primero en un temporal y luego reemplazo el original por si falla a mitad
        Path temporal = Paths.get(System.getProperty("user.home"), "germina.bin.tmp");
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(temporal))) {
                oos.writeObject(cultivos);
            }
            Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RepositoryException("No se han podido guardar los datos en " + ruta, e);}}


    @Override
    public Cultivo agregarCultivo(Cultivo c) throws RepositoryException {
        if (cultivos.contains(c)) {
            throw new RepositoryException("Ya existe un cultivo con ese identificador");
        }
        cultivos.add(c);
        return c;}

    @Override
    public void eliminarCultivo(Cultivo c) throws RepositoryException {
        if (!cultivos.remove(c)) {
            throw new RepositoryException("El cultivo que se quiere eliminar no existe");}
    }



    @Override
    public void modificarCultivo(Cultivo c) throws RepositoryException {
        int pos = cultivos.indexOf(c);
        if (pos == -1) {
            throw new RepositoryException("El cultivo que se quiere modificar no existe");}
        cultivos.set(pos, c);
    }

    

    @Override
    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
        return cultivos;
    }
}