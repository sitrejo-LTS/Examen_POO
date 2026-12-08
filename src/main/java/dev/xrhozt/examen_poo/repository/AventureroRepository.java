package dev.xrhozt.examen_poo.repository;

import dev.xrhozt.examen_poo.dao.AventureroDAO;
import dev.xrhozt.examen_poo.dao.DBAventureroDAO;
import dev.xrhozt.examen_poo.dao.DBMaestroDAO;
import dev.xrhozt.examen_poo.dao.MaestroDAO;

public class AventureroRepository {

    private final MaestroDAO maestroDAO = new DBMaestroDAO();
    private final AventureroDAO aventureroDAO = new DBAventureroDAO();

    listarTodos()

    listarMaestros()

    registrar()

    actualizar()

}
