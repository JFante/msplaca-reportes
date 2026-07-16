package imss.msplaca.reportes.utils;

public enum Mensajes {
    MSG001("Por favor, completa todos los campos obligatorios."),
   
    ;

    private final String mensaje;

    Mensajes(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return this.mensaje;
    }
}