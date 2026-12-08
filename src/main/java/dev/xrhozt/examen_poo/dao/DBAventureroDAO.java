package dev.xrhozt.examen_poo.dao;

public class DBAventureroDAO {
    private static final String ORACLE_AVENTURERO_SELECT_TODOS =
            "SELECT * FROM AVENTURERO ORDER BY codigo";
    private static final String ORACLE_AVENTURERO_INSERT =
            "INSERT INTO AVENTURERO (codigo, nombre, tier, anios_experiencia, nivel, estado, tipo, cod_maestro, " +
                    "calidad_armadura, especializacion, alcance_metros) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String ORACLE_AVENTURERO_DELETE = "DELETE FROM MAESTRO_GREMIO WHERE codigo = ?";
}
