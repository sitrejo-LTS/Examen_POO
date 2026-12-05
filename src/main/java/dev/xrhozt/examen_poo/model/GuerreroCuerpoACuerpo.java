package dev.xrhozt.examen_poo.model;

public class GuerreroCuerpoACuerpo extends Aventurero {

    public static final String TIPO = "Cuerpo a Cuerpo";

    public static final String ARMADURA_COMUN = "COMUN";
    public static final String ARMADURA_RARA = "RARA";
    public static final String ARMADURA_EPICA = "EPICA";
    public static final String ARMADURA_LEGENDARIA = "LEGENDARIA";
    public static final String[] ARMADURAS = {ARMADURA_COMUN, ARMADURA_RARA, ARMADURA_EPICA, ARMADURA_LEGENDARIA};
    private static final int RECOMPENSA_BASE = 1000;
    private static final int BONO_ARMADURA_EPICA = 500;
    private static final int BONO_ARMADURA_LEGENDARIA = 1000;
    private static final int BONO_POR_ANIO = 50;

    private String calidadArmadura;

    public GuerreroCuerpoACuerpo(String codigo, String nombre, String tier, int aniosExperiencia, int nivel,
                                 String estado, MaestroGremio maestro, String calidadArmadura) throws ValidacionException {
        super(codigo, nombre, tier, aniosExperiencia, nivel, estado, maestro);
        setCalidadArmadura(calidadArmadura);
    }

    public String getCalidadArmadura() {
        return calidadArmadura;
    }
    public void setCalidadArmadura(String calidadArmadura) throws ValidacionException {
        this.calidadArmadura = seleccionar("Calidad de armadura", ARMADURAS, calidadArmadura);
    }

    @Override
    public int calcularRecompensaBase() {
        int recompensa = RECOMPENSA_BASE + getAniosExperiencia() * BONO_POR_ANIO;
        if (ARMADURA_EPICA.equals(calidadArmadura)) {
            recompensa += BONO_ARMADURA_EPICA;
        } else if (ARMADURA_LEGENDARIA.equals(calidadArmadura)) {
            recompensa += BONO_ARMADURA_LEGENDARIA;
        }
        return recompensa;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }
    @Override
    protected String motivoRechazo(int nivelMinimo) {
        String motivo = super.motivoRechazo(nivelMinimo);
        if (motivo == null && nivelMinimo >= 50 && ARMADURA_COMUN.equals(calidadArmadura)) {
            return "las misiones de nivel 50 o más exigen armadura Rara o superior";
        }
        return motivo;
    }
}
