package dev.xrhozt.examen_poo.model;

import java.util.regex.Pattern;

public abstract class Aventurero implements ParticipanteMision {

    public static final int UMBRAL_DESCUENTO = 3;
    public static final int PORCENTAJE_DESCUENTO = 10;
    public static final int CAPACIDAD_MAXIMA = 15;
    public static final String[] TIERS = {"C", "B", "A", "S", "SS"};
    public static final String ESTADO_REGISTRADO = "REGISTRADO";
    public static final String ESTADO_DISPONIBLE = "DISPONIBLE";
    public static final String ESTADO_EN_MISION = "EN_MISION";
    public static final String ESTADO_RETIRADO = "RETIRADO";
    public static final String[] ESTADOS = {ESTADO_REGISTRADO, ESTADO_DISPONIBLE, ESTADO_EN_MISION, ESTADO_RETIRADO};
    private static final Pattern PATRON_CODIGO =
            Pattern.compile("^DMG-[A-Z]{4}-(00[1-9]|0[1-9]\\d|[1-9]\\d{2})$");

    private final String codigo;
    private String nombre;
    private String tier;
    private int aniosExperiencia;
    private int nivel;
    private String estado;
    private MaestroGremio maestro;

    protected Aventurero(String codigo, String nombre, String tier, int aniosExperiencia, int nivel,
                         String estado, MaestroGremio maestro) throws ValidacionException {
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setTier(tier);
        setAniosExperiencia(aniosExperiencia);
        setNivel(nivel);
        setEstado(estado);
        setMaestro(maestro);
    }

    private static String validarCodigo(String codigo) throws ValidacionException {
        if (codigo == null || codigo.isBlank()) {
            throw ValidacionException.campoVacio("Código de aventurero");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw ValidacionException.formatoInvalido("Código de aventurero",
                    "Use el formato DMG-AAAA-999 (por ejemplo DMG-KNGT-125): cuatro letras y un número de 001 a 999.");
        }
        return limpio;
    }

    public abstract int calcularRecompensaBase();

    public abstract String getTipo();

    public double getRecompensaFinal() {
        int cantidad = (maestro == null) ? 0 : maestro.getCantidadAventureros();
        return getRecompensaFinal(cantidad);
    }

    public double getRecompensaFinal(int cantidadDelMaestro) {
        int base = calcularRecompensaBase();
        if (cantidadDelMaestro >= UMBRAL_DESCUENTO) {
            return base * (100 - PORCENTAJE_DESCUENTO) / 100.0;
        }
        return base;
    }

    protected String motivoRechazo(int nivelMinimo) {
        if (!ESTADO_DISPONIBLE.equals(estado)) {
            return "su estado es \"" + estado + "\" y debe estar \"" + ESTADO_DISPONIBLE + "\"";
        }
        if (nivel < nivelMinimo) {
            return "su nivel (" + nivel + ") es menor al mínimo de la misión (" + nivelMinimo + ")";
        }
        return null;
    }

    @Override
    public boolean cumpleRequisito(int nivelMinimo) {
        return motivoRechazo(nivelMinimo) == null;
    }

    @Override
    public String describirParticipacion(int nivelMinimo) {
        String motivo = motivoRechazo(nivelMinimo);
        if (motivo == null) {
            return nombre + " (" + getTipo() + ") PUEDE participar en la misión de nivel " + nivelMinimo + ".";
        }
        return nombre + " (" + getTipo() + ") NO puede participar: " + motivo + ".";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.isBlank()) {
            throw ValidacionException.campoVacio("Nombre");
        }
        String limpio = nombre.trim();
        if (limpio.length() < 3 || limpio.length() > 50) {
            throw ValidacionException.rangoInvalido("Nombre (largo en caracteres)", 3, 50);
        }
        this.nombre = limpio;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) throws ValidacionException {
        this.tier = seleccionar("Tier", TIERS, tier);
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }
    public void setAniosExperiencia(int aniosExperiencia) throws ValidacionException {
        if (aniosExperiencia < 0 || aniosExperiencia > 50) {
            throw ValidacionException.rangoInvalido("Años de experiencia", 0, 50);
        }
        this.aniosExperiencia = aniosExperiencia;
    }

    public int getNivel() {
        return nivel;
    }
    public void setNivel(int nivel) throws ValidacionException {
        if (nivel < 1 || nivel > 100) {
            throw ValidacionException.rangoInvalido("Nivel", 1, 100);
        }
        this.nivel = nivel;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) throws ValidacionException {
        this.estado = seleccionar("Estado", ESTADOS, estado);
    }

    public boolean isActivo() {
        return !ESTADO_RETIRADO.equals(estado);
    }

    public MaestroGremio getMaestro() {
        return maestro;
    }

    public void setMaestro(MaestroGremio maestro) throws ValidacionException {
        if (maestro == null) {
            throw ValidacionException.campoVacio("Maestro de gremio");
        }
        this.maestro = maestro;
    }

    protected static String seleccionar(String campo, String[] opciones, String valor) throws ValidacionException {
        if (valor == null) {
            throw ValidacionException.campoVacio(campo);
        }
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return valor;
            }
        }
        throw ValidacionException.formatoInvalido(campo, "Elija una de las opciones disponibles.");
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
