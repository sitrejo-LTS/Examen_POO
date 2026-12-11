package dev.xrhozt.examen_poo.dao;

import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.GuerreroADistancia;
import dev.xrhozt.examen_poo.model.GuerreroCuerpoACuerpo;
import dev.xrhozt.examen_poo.model.MaestroGremio;
import dev.xrhozt.examen_poo.model.ValidacionException;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

public class GeneralMapper {
    private static final MaestroDAO maestroMapper = new DBMaestroDAO();

    private GeneralMapper() {
    }

    public static Aventurero mapearAventurero(ResultSet rs) throws SQLException, ValidacionException {
        return mapearAventurero(rs, new HashMap<>());
    }

    public static Aventurero mapearAventurero(ResultSet rs, Map<String, MaestroGremio> maestros)
        throws SQLException, ValidacionException{

        String tipo = rs.getString("nombre_tipo");
        String codigo = rs.getString("codigo");
        String nombre  = rs.getString("nombre");
        String tier = rs.getString("tier");
        int aniosExperiencia = rs.getInt("anios_Experiencia");
        int nivel = rs.getInt("nivel");
        String estado = rs.getString("estado");
        String codMaestro = rs.getString("cod_maestro" );
        MaestroGremio maestro = maestros.get(codMaestro);
        if (maestro == null){
            maestro = maestroMapper.buscarPorCodigo((codMaestro));
            maestros.put(codMaestro, maestro);
        }

        switch (tipo) {
            case GuerreroCuerpoACuerpo.TIPO:
                return new GuerreroCuerpoACuerpo(codigo, nombre, tier, aniosExperiencia, nivel, estado,
                        maestro, rs.getString("calidad_armadura"));
            case GuerreroADistancia.TIPO:
                return new GuerreroADistancia(codigo, nombre, tier, aniosExperiencia, nivel, estado,
                        maestro, rs.getString("especializacion"), rs.getInt(" alcance_metros"));
            default:
                throw new ValidacionException("Tipo de aventurero desconocido en la base de datos: " + tipo);
        }
    }

        static void asignarDatosAventurero(Aventurero aventurero, PreparedStatement ps) throws SQLException {

            ps.setString(1, aventurero.getCodigo());
            ps.setString(2, aventurero.getNombre());
            ps.setString(3, aventurero.getTier());
            ps.setInt(4, aventurero.getAniosExperiencia());
            ps.setInt(5, aventurero.getNivel());
            ps.setString(6, aventurero.getEstado());
            ps.setString(7, aventurero.getTipo());
            ps.setString(8, aventurero.getMaestro().getCodigo());
            asignarDatosPropios(aventurero, ps, 9);
        }

        static void asignarDatosActualizar(Aventurero aventurero, PreparedStatement ps) throws  SQLException{
            ps.setString(1, aventurero.getNombre());
            ps.setString(2, aventurero.getTier());
            ps.setInt(3, aventurero.getAniosExperiencia());
            ps.setInt(4, aventurero.getNivel());
            ps.setString(5, aventurero.getEstado());
            ps.setString(6, aventurero.getTipo());
            ps.setString(7, aventurero.getMaestro().getCodigo());
            asignarDatosPropios(aventurero, ps, 8);
            ps.setString(11, aventurero.getCodigo());
        }

    private static void asignarDatosPropios(Aventurero aventurero, PreparedStatement ps, int i) throws SQLException {
        if (aventurero instanceof GuerreroCuerpoACuerpo cuerpo) {
            ps.setString(i, cuerpo.getCalidadArmadura());
            ps.setNull(i + 1, Types.VARCHAR);
            ps.setNull(i + 2, Types.INTEGER);
        } else if (aventurero instanceof GuerreroADistancia distancia) {
            ps.setNull(i, Types.VARCHAR);
            ps.setString(i + 1, distancia.getEspecializacion());
            ps.setInt(i + 2, distancia.getAlcanceMetros());
        } else {
            throw new SQLException("Tipo de aventurero no válido: " + aventurero.getTipo());
        }
    }

        public static MaestroGremio mapearMaestro(ResultSet rs) throws SQLException, ValidacionException{
            String codigo  =  rs.getString("codigo");
            String  nombre = rs.getString("nombre");
            String  rango = rs.getString("rango");
            int aniosServicio  =  rs.getInt("anios_servicio");
            return new MaestroGremio(codigo, nombre, rango, aniosServicio);
        }

        static void asignarDatosMaestro(MaestroGremio maestroGremio, PreparedStatement ps) throws SQLException{
            ps.setString(1, maestroGremio.getCodigo());
            ps.setString(2, maestroGremio.getNombre());
            ps.setString(3,maestroGremio.getRango());
            ps.setInt(4, maestroGremio.getAniosServicio());
        }
    }

