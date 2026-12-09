package dev.xrhozt.examen_poo.dao;

import dev.xrhozt.examen_poo.conexion.ConexionBD;
import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.ValidacionException;
import java.sql.Connection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBAventureroDAO implements AventureroDAO {
    private static final String ORACLE_AVENTURERO_SELECT_TODOS =
            "SELECT * FROM AVENTURERO ORDER BY codigo";
    private static final String ORACLE_AVENTURERO_SELECT_CODIGO = " SELECT codigo, nombre, tier, anios_experiencia, nivel, estado, nombre_tipo, cod_maestro, " +
            "calidad_armadura, especializacion, alcance_metros FROM AVENTURERO WHERE codigo = ?";
    private static final String ORACLE_AVENTURERO_SELECT_NOMBRE = " SELECT codigo, nombre, tier, anios_experiencia, nivel, estado, nombre_tipo, cod_maestro, " +
            "calidad_armadura, especializacion, alcance_metros FROM AVENTURERO WHERE nombre = ?";
    private static final String ORACLE_AVENTURERO_INSERT =
            "INSERT INTO AVENTURERO (codigo, nombre, tier, anios_experiencia, nivel, estado, nombre_tipo, cod_maestro, " +
                    "calidad_armadura, especializacion, alcance_metros) VALUES (?, ?, ?, ?, ?, ?, ?, ?,?,?,?)";
    private static final String ORACLE_AVENTURERO_UPDATE = "UPDATE AVENTURERO SET nombre = ?, tier = ?, anios_experiencia = ?," +
            " nivel = ?, estado = ?, nombre_tipo = ?, cod_maestro = ?, calidad_armadura = ?, especializacion = ?, alcance_metros = ?" +
            "WHERE codigo = ?";
    private static final String ORACLE_AVENTURERO_DELETE = "DELETE FROM AVENTURERO WHERE codigo = ?";

    @Override
    public List<Aventurero> obtenerTodos() throws PersistenciaException {
        ArrayList<Aventurero> todos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(ORACLE_AVENTURERO_SELECT_TODOS)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                todos.add(GeneralMapper.mapearAventurero(rs));
            }

        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error en la obtencion de archivos " + e.getMessage(), e);
        }
        return todos;
    }

    @Override
    public void insertar(Aventurero aventurero) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(ORACLE_AVENTURERO_INSERT)) {
                GeneralMapper.asignarDatosAventurero(aventurero, ps);
                ps.executeUpdate();
                con.commit();
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            ConexionBD.revertir(con);
            throw new PersistenciaException("Ya existe aventurero con codigo" + aventurero.getCodigo() + "o el maestro" +
                    "no es valido", e);
        } catch (SQLException e) {
            ConexionBD.revertir(con);
            throw new PersistenciaException("No se pudo insertar aventurero " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }


    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(ORACLE_AVENTURERO_DELETE)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar aventurero, no existe" +
                        "un aventrurero con codigo " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar dato " + e.getMessage(), e);
        }

    }

    @Override
    public void actualizar(Aventurero aventurero) throws PersistenciaException {
        Connection con = null;
        try {con = ConexionBD.getConnection();
             con.setAutoCommit(false);
        try (PreparedStatement ps = con.prepareStatement(ORACLE_AVENTURERO_UPDATE)) {
            GeneralMapper.asignarDatosAventurero(aventurero, ps);
            ps.executeUpdate();
            con.commit();
            if (ps.executeUpdate() == 0) {
                ConexionBD.revertir(con);
                throw new PersistenciaException("No se puede actualizar el aventurero: no " +
                        "existe un aventurero con codigo " + aventurero.getCodigo() + ".");
            }}
        } catch (SQLException e) {
            ConexionBD.revertir(con);
            throw new PersistenciaException("No se pudo actualizar la tabla" + e.getMessage(), e);
        }finally {
            ConexionBD.cerrar(con);
        }
    }


    @Override
    public Aventurero buscarPorNombre(String nombre) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(ORACLE_AVENTURERO_SELECT_NOMBRE)) {
            ps.setString(2, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return GeneralMapper.mapearAventurero(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se puede buscar nombre " + nombre + ": " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay datos invalidos en la busqueda " + e.getMessage(), e);
        }
        return null;
    }


    @Override
    public Aventurero buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(ORACLE_AVENTURERO_SELECT_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return GeneralMapper.mapearAventurero(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se puede buscar nombre " + codigo + ": " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay datos invalidos en la busqueda " + e.getMessage(), e);
        }
        return null;
    }
}


