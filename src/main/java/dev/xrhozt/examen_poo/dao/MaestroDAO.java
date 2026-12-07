package dev.xrhozt.examen_poo.dao;

import dev.xrhozt.examen_poo.model.MaestroGremio;

import java.util.List;

public interface MaestroDAO {

    List<MaestroGremio> obtenerTodos() throws PersistenciaException;

    void insertar(MaestroGremio maestro) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
