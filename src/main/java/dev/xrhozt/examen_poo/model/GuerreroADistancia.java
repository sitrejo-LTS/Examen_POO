package dev.xrhozt.examen_poo.model;

public class GuerreroADistancia extends Aventurero {

        public static final String TIPO = "A Distancia";
        public static final String ARQUERO = "ARQUERO";
        public static final String MAGO = "MAGO";
        public static final String[] ESPECIALIZACIONES = {ARQUERO, MAGO};
        private static final int RECOMPENSA_BASE = 1200;
        private static final int BONO_ARQUERO = 500;
        private static final int BONO_MAGO = 700;
        private static final int ALCANCE_SIN_BONO = 100;
        private static final int BONO_POR_METRO = 30;
        private static final int ALCANCE_MINIMO_MISION = 50;

        private String especializacion;
        private int alcanceMetros;

        public GuerreroADistancia (String codigo, String nombre, String tier, int aniosExperiencia, int nivel,
                                  String estado, MaestroGremio maestro, String especializacion, int alcanceMetros)
                throws ValidacionException {
            super(codigo, nombre, tier, aniosExperiencia, nivel, estado, maestro);
            setEspecializacion(especializacion);
            setAlcanceMetros(alcanceMetros);
        }

        public String getEspecializacion() {
            return especializacion;
        }
        public void setEspecializacion(String especializacion) throws ValidacionException {
            this.especializacion = seleccionar("Especialización", ESPECIALIZACIONES, especializacion);
        }

        public int getAlcanceMetros() {
            return alcanceMetros;
        }
        public void setAlcanceMetros(int alcanceMetros) throws ValidacionException {
            if (alcanceMetros < 10 || alcanceMetros > 200) {
                throw ValidacionException.rangoInvalido("Alcance de ataque (m)", 10, 200);
            }
            this.alcanceMetros = alcanceMetros;
        }

        @Override
        public int calcularRecompensaBase() {
            int recompensa = RECOMPENSA_BASE;
            recompensa += ARQUERO.equals(especializacion) ? BONO_ARQUERO : BONO_MAGO;
            if (alcanceMetros > ALCANCE_SIN_BONO) {
                recompensa += (alcanceMetros - ALCANCE_SIN_BONO) * BONO_POR_METRO;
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
            if (motivo == null && alcanceMetros < ALCANCE_MINIMO_MISION) {
                return "su alcance (" + alcanceMetros + " m) es menor al mínimo de " + ALCANCE_MINIMO_MISION + " m";
            }
            return motivo;
        }

}
