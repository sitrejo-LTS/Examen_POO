package dev.xrhozt.examen_poo.dao;

import dev.xrhozt.examen_poo.model.*;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class GeneralMapper {
    private static final MaestroDAO maestroMapper = new DBMaestroDAO();
    private GeneralMapper() {};

    public static Aventurero mapearAventurero(ResultSet rs) throws SQLException, ValidacionException {
        String tipo = rs.getString("nombre_tipo");
        String codigo = rs.getString("codigo");
        String nombre  = rs.getString("nombre");
        String tier = rs.getString("tier");
        int aniosExperiencia = rs.getInt("anios_Experiencia");
        int nivel = rs.getInt("nivel");
        String estado = rs.getString("estado");
        String codMaestro = rs.getString("cod_maestro" );
        MaestroGremio maestro =  maestroMapper.buscarPorCodigo(codMaestro);

        Aventurero aventurero;

        switch (tipo){
            case "Cuerpo a Cuerpo":
            { Aventurero cuerpoACuerpo = new GuerreroCuerpoACuerpo( codigo, nombre, tier, aniosExperiencia, nivel,
                estado,  maestro, rs.getString("calidad_armadura"));
            aventurero = cuerpoACuerpo;
            break;}
            case "A Distancia":{
                aventurero = new GuerreroADistancia(codigo, nombre, tier, aniosExperiencia, nivel,
                estado, maestro, rs.getString( "especializacion"), rs.getInt(" alcance_metros"));
                break;
            }
            default:
            {throw new ValidacionException("Datos ingresados no validos");}
        }
            return aventurero;
        }

        static void asignarDatosAventurero(Aventurero aventurero, PreparedStatement ps) throws SQLException{

            ps.setString(1, aventurero.getCodigo());
            ps.setString(2, aventurero.getNombre());
            ps.setString(3, aventurero.getTier());
            ps.setInt(4, aventurero.getAniosExperiencia());
            ps.setInt(5, aventurero.getNivel());
            ps.setString(6, aventurero.getEstado());
            ps.setString(8, aventurero.getMaestro().getCodigo());

            if(aventurero instanceof  GuerreroCuerpoACuerpo guerrero){
                ps.setString(7, "Cuerpo a Cuerpo");
                ps.setString(9, guerrero.getCalidadArmadura());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.INTEGER);
            } else if (aventurero instanceof  GuerreroADistancia aDistancia) {
                ps.setString(7, "A Distacia");
                ps.setNull(9, Types.VARCHAR);
                ps.setString(10, aDistancia.getEspecializacion());
                ps.setInt(11, aDistancia.getAlcanceMetros());

            } else {throw new SQLException("Tipo de aventurero no valido" + aventurero.getTipo());}
        }

        public static MaestroGremio mapearMaestro(ResultSet rs) throws SQLException, ValidacionException{

            String codigo  =  rs.getString("codigo");
            String  nombre = rs.getString("nombre");
            String  rango = rs.getString("rango");
            int aniosServicio  =  rs.getInt("anios_servicio");

            MaestroGremio maestroGremio = new MaestroGremio(codigo, nombre, rango, aniosServicio);

            return maestroGremio;

        }
        static void asignarDatosMaestro(MaestroGremio maestroGremio, PreparedStatement ps) throws SQLException{

            ps.setString(1, maestroGremio.getCodigo());
            ps.setString(2, maestroGremio.getNombre());
            ps.setString(3,maestroGremio.getRango());
            ps.setInt(4, maestroGremio.getAniosServicio());

        }
    }

