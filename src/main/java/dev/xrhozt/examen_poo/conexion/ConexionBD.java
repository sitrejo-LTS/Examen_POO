package dev.xrhozt.examen_poo.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "conexion.properties";

    private static Properties configuracion;

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        Properties datos = cargarConfiguracion();
        return DriverManager.getConnection(
                leer(datos, "db.url"),
                leer(datos, "db.usuario"),
                leer(datos, "db.clave"));
    }

    private static synchronized Properties cargarConfiguracion() throws SQLException {
        if (configuracion == null) {
            Path ruta = Path.of(ARCHIVO_CONFIGURACION);
            if (!Files.exists(ruta)) {
                throw new SQLException("No se encontró el archivo " + ARCHIVO_CONFIGURACION + " en "
                        + ruta.toAbsolutePath().getParent() + ". Copie conexion.properties.example como "
                        + ARCHIVO_CONFIGURACION + " y escriba la clave del usuario GREMIO.");
            }
            Properties leidas = new Properties();
            try (InputStream entrada = Files.newInputStream(ruta)) {
                leidas.load(entrada);
            } catch (IOException e) {
                throw new SQLException("No se pudo leer " + ARCHIVO_CONFIGURACION + ": " + e.getMessage(), e);
            }
            configuracion = leidas;
        }
        return configuracion;
    }

    private static String leer(Properties datos, String clave) throws SQLException {
        String valor = datos.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            throw new SQLException("Falta completar \"" + clave + "\" en " + ARCHIVO_CONFIGURACION + ".");
        }
        return valor.trim();
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }

    public static void revertir(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo revertir la transacción: " + e.getMessage());
            }
        }
    }
}
