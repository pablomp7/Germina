package model;

// Para las reglas de negocio que no se cumplen (datos no válidos...  )
public class HuertoException extends Exception {

    private static final long serialVersionUID = 1L;
    public HuertoException(String mensaje) {
        super(mensaje);}
}