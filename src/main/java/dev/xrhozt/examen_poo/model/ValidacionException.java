package dev.xrhozt.examen_poo.model;

public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public static ValidacionException campoVacio(String campo) {
        return new ValidacionException("El campo \"" + campo + "\" es obligatorio. Complételo para continuar.");
    }
    public static ValidacionException formatoInvalido(String campo, String formatoEsperado) {
        return new ValidacionException("El campo \"" + campo + "\" tiene un formato incorrecto. " + formatoEsperado);
    }
    public static ValidacionException rangoInvalido(String campo, int minimo, int maximo) {
        return new ValidacionException("El campo \"" + campo + "\" debe estar entre " + minimo + " y " + maximo + ".");
    }

}

