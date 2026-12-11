package model;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;





public class JSONBackupIO implements IBackupIO {

    private final Gson gson;

    public JSONBackupIO() {
        // nullSafe() para que no se pete con fechas nulas
        gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter().nullSafe())
                .create();}

    // El fichero siempre va al home del usuario. No dejo meter rutas (ni / ni \ ni ..)
    // para que no escriba por ahí fuera
    private Path resolverRuta(String nombreFichero) throws BackupIOException {
        if (nombreFichero == null || nombreFichero.trim().isEmpty()) {
            throw new BackupIOException("El nombre del fichero no puede estar vacío");
        }
        String nombre = nombreFichero.trim();
        if (nombre.contains("/") || nombre.contains("\\") || nombre.contains("..")) {
            throw new BackupIOException("Escribe solo el nombre del fichero, sin rutas (se usa tu carpeta personal)");}
        return Paths.get(System.getProperty("user.home"), nombre);}

    @Override
    public void exportarCultivos(List<Cultivo> cultivos, String nombreFichero) throws BackupIOException {
        Path ruta = resolverRuta(nombreFichero);
        Type tipo = new TypeToken<List<Cultivo>>() {}.getType();

        try (Writer escritor = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8)) {
            gson.toJson(cultivos, tipo, escritor);} catch (IOException | JsonParseException e) {
            throw new BackupIOException("No se ha podido exportar a " + ruta, e);}
    }

    @Override
    public List<Cultivo> importarCultivos(String nombreFichero) throws BackupIOException {
        Path ruta = resolverRuta(nombreFichero);
        if (!Files.exists(ruta)) {
            throw new BackupIOException("No existe el fichero " + ruta);}
        Type tipo = new TypeToken<List<Cultivo>>() {}.getType();

        try (Reader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            List<Cultivo> cultivos = gson.fromJson(lector, tipo);
            if (cultivos == null) {
                // fichero vacío: Gson devuelve null en vez de lanzar excepción
                throw new BackupIOException("El fichero está vacío");}
            return cultivos;
        } catch (IOException | JsonParseException | DateTimeParseException e) {
            // DateTimeParseException por si hay una fecha mal escrita en el JSON
            throw new BackupIOException("El fichero no tiene un formato JSON válido: " + e.getMessage(), e);
        }}

    @Override
    public String getDescripcion() {
        return "JSON (Gson)";
    }
}