package dev.xrhozt.examen_poo.dao;

import dev.xrhozt.examen_poo.conexion.ConexionBD;
import dev.xrhozt.examen_poo.model.ValidacionException;
import dev.xrhozt.examen_poo.model.MaestroGremio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DBMaestroDAO implements MaestroDAO {

    private static final String SQL_SELECT_TODOS =
            "SELECT codigo, nombre, rango, anios_servicio FROM MAESTRO_GREMIO ORDER BY codigo";
    private static final String SQL_INSERT =
            "INSERT INTO MAESTRO_GREMIO (codigo, nombre, rango, anios_servicio) VALUES (?, ?, ?, ?)";
    private static final String SQL_DELETE = "DELETE FROM MAESTRO_GREMIO WHERE codigo = ?";

    private static final String ORACLE_SELECT_POR_CODIGO = "SELECT codigo, nombre, rango, anios_servicio FROM " +
            "MAESTRO_GREMIO WHERE codigo = ? ";
    private static final String ORACLE_SELECT_POR_NOMBRE = "SELECT codigo, nombre, rango, anios_servicio FROM " +
            "MAESTRO_GREMIO WHERE nombre = ? ";


    @Override
    public List<MaestroGremio> obtenerTodos() throws PersistenciaException {
        List<MaestroGremio> maestros = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                maestros.add( GeneralMapper.mapearMaestro(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener los maestros: " + e.getMessage(), e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay datos inválidos en MAESTRO_GREMIO: " + e.getMessage(), e);
        }
        return maestros;
    }

    @Override
    public void insertar(MaestroGremio maestro) throws PersistenciaException {
        Connection conexion = null;
        try {
            conexion = ConexionBD.getConnection();
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
                GeneralMapper.asignarDatosMaestro(maestro, ps);
                ps.executeUpdate();}
            conexion.commit();

        } catch (SQLException e) {
            ConexionBD.revertir(conexion);
            throw new PersistenciaException("No se pudo insertar el maestro: " + e.getMessage(), e);
        }finally {
            ConexionBD.cerrar(conexion);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar el maestro: no existe un "
                        + "maestro con código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el maestro: " + e.getMessage(), e);
        }
    }
    @Override
    public MaestroGremio buscarPorCodigo(String codigo) throws PersistenciaException{
       try (Connection conexion = ConexionBD.getConnection();
       PreparedStatement ps = conexion.prepareStatement(ORACLE_SELECT_POR_CODIGO)){
           ps.setString(1, codigo);
           try(ResultSet rs = ps.executeQuery()) {
               if (rs.next()) {
                   return GeneralMapper.mapearMaestro(rs);
               }
           }}catch (SQLException e){
               throw new PersistenciaException("No se puede buscar codigo " + codigo + ": " + e.getMessage(), e );
           } catch ( ValidacionException e){
               throw new PersistenciaException("Hay datos invalidos en la busqueda " + e.getMessage(), e);
           }
       return null;
           }

    @Override
    public MaestroGremio buscarPorNombre(String nombre) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(ORACLE_SELECT_POR_NOMBRE)){
            ps.setString(2, nombre);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return GeneralMapper.mapearMaestro(rs);
                }
            }}catch (SQLException e){
            throw new PersistenciaException("No se puede buscar nombre " + nombre + ": " + e.getMessage(), e );
        } catch ( ValidacionException e){
            throw new PersistenciaException("Hay datos invalidos en la busqueda " + e.getMessage(), e);
        }
        return null;
    }
}
