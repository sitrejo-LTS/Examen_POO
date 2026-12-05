package dev.xrhozt.examen_poo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MaestroGremio {


    public static final String RANGO_VETERANO = "VETERANO";
    public static final String RANGO_ELITE = "ELITE";
    public static final String RANGO_MAESTRO_SUPREMO = "MAESTRO_SUPREMO";
    public static final String[] RANGOS = {RANGO_VETERANO, RANGO_ELITE, RANGO_MAESTRO_SUPREMO};
    private static final Pattern PATRON_CODIGO = Pattern.compile("^MST-(00[1-9]|0[1-9]\\d|[1-9]\\d{2})$");

    private final String codigo;
    private String nombre;
    private String rango;
    private int aniosServicio;
    private final List<Aventurero> aventureros = new ArrayList<>();

    public MaestroGremio(String codigo, String nombre, String rango, int aniosServicio)
            throws ValidacionException {
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setRango(rango);
        setAniosServicio(aniosServicio);
    }

    private static String validarCodigo(String codigo) throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw ValidacionException.campoVacio("Código de maestro");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw ValidacionException.formatoInvalido("Código de maestro",
                    "Use el formato MST-999 (por ejemplo MST-001): número de 001 a 999.");
        }
        return limpio;
    }
//se usará luego en DAO, usa ñ = ni pls xd

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.isBlank()) {
            throw ValidacionException.campoVacio("Nombre del maestro");
        }
        String limpio = nombre.trim();
        if (limpio.length() < 3 || limpio.length() > 50) {
            throw ValidacionException.rangoInvalido("Nombre del maestro (largo en caracteres)", 3, 50);
        }
        this.nombre = limpio;
    }

    public String getRango() {
        return rango;
    }
    public void setRango(String rango) throws ValidacionException {
        if (rango == null) {
            throw ValidacionException.campoVacio("Rango del maestro");
        }
        for (String opcion : RANGOS) {
            if (opcion.equals(rango)) {
                this.rango = rango;
                return;
            }
        }
        throw ValidacionException.formatoInvalido("Rango del maestro", "Elija una de las opciones disponibles.");
    }

    public int getAniosServicio() {
        return aniosServicio;
    }
    public void setAniosServicio(int aniosServicio) throws ValidacionException {
        if (aniosServicio < 1 || aniosServicio > 100) {
            throw ValidacionException.rangoInvalido("Años de servicio", 1, 100);
        }
        this.aniosServicio = aniosServicio;
    }

    public int getCantidadAventureros() {
        return aventureros.size();
    }

    public void agregarAventurero(Aventurero aventurero) {
        aventureros.add(aventurero);
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof MaestroGremio m && codigo.equals(m.codigo);
    }
    @Override
    public int hashCode() {
        return codigo.hashCode();
    }
    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + rango + ")";
    }
}
