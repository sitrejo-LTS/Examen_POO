package dev.xrhozt.examen_poo.dao;

import dev.xrhozt.examen_poo.model.Aventurero;
import java.util.List;

public interface AventureroDAO {
    List<Aventurero> obtenerTodos() throws PersistenciaException;

    void insertar(Aventurero aventurero) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    void actualizar(Aventurero aventurero) throws PersistenciaException;

    Aventurero buscarPorNombre(String nombre) throws PersistenciaException;

    Aventurero buscarPorCodigo(String codigo) throws PersistenciaException;

}
