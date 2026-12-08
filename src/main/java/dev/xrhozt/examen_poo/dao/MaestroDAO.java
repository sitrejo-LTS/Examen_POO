package dev.xrhozt.examen_poo.dao;

import dev.xrhozt.examen_poo.model.MaestroGremio;

import java.util.List;

public interface MaestroDAO {

    List<MaestroGremio> obtenerTodos() throws PersistenciaException;

    MaestroGremio buscarPorCodigo(String codigo) throws PersistenciaException;

    MaestroGremio buscarPorNombre(String codigo) throws PersistenciaException;

    void insertar(MaestroGremio maestro) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
