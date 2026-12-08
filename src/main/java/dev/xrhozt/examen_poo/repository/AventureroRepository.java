package dev.xrhozt.examen_poo.repository;

import dev.xrhozt.examen_poo.dao.*;
import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.MaestroGremio;
import dev.xrhozt.examen_poo.model.ValidacionException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AventureroRepository {

    private final MaestroDAO maestroDAO = new DBMaestroDAO();
    private final AventureroDAO aventureroDAO = new DBAventureroDAO();

    public List<Aventurero> listarAventureros() throws PersistenciaException{
        return aventureroDAO.obtenerTodos();
    }

    public List<MaestroGremio> listarMaestros() throws PersistenciaException{
        return maestroDAO.obtenerTodos();
    }

    public List<Object> listarTodos() throws PersistenciaException{
        List<Object> combinado = new ArrayList<>();
        combinado.addAll(aventureroDAO.obtenerTodos());
        combinado.addAll(maestroDAO.obtenerTodos());
        return combinado;
    }

    private boolean buscarCodigoAventurero(String codigo) throws PersistenciaException {
        for (Aventurero aventurero : aventureroDAO.obtenerTodos()){
            if (aventurero.getCodigo().equalsIgnoreCase(codigo)){
                return true;
            }
        }
        return false;
    }
    private void checkMaestro(MaestroGremio maestro, boolean esNuevo) throws PersistenciaException, ValidacionException {
        if (maestro == null){ throw new ValidacionException("Debe asignar maestro de gremio");}
        MaestroGremio existe = maestroDAO.buscarPorCodigo(maestro.getCodigo());
        if (esNuevo){
            if (existe != null){
                throw  new ValidacionException("Ya existe un Maestro con codigo " + maestro.getCodigo() + ".");}
                maestroDAO.insertar(maestro);}
            else {
                if (existe == null){
                    throw new ValidacionException("El maestro seleccionado no existe en la base de datos");}}
        }

    public void registrar(Aventurero aventurero, boolean isNuevo) throws PersistenciaException, ValidacionException{
        if (aventurero == null){throw new ValidacionException("Aventurero no puede ser nulo");}
        if (buscarCodigoAventurero(aventurero.getCodigo())){
            throw new ValidacionException("Ya Existe un aventurero con ese codigo");
        }
        checkMaestro(aventurero.getMaestro(), isNuevo);
        aventureroDAO.insertar(aventurero);
    }

    public void actualizar( Aventurero aventurero, boolean isNuevo) throws PersistenciaException,ValidacionException{
        if(aventurero == null){
            throw new ValidacionException("El Aventurero no puede ser nulo");
        }
        if (buscarCodigoAventurero(aventurero.getCodigo())){
            throw new ValidacionException("No se encontro un aventurero registrado con el codigo: " + aventurero.getCodigo() );
        }
        checkMaestro(aventurero.getMaestro(), isNuevo);
        aventureroDAO.actualizar(aventurero);
    }
    public void eliminar(){}

    public List<Aventurero> obtenerConsulta( List<Aventurero> completa,String consulta){
        if (completa == null){
            return new ArrayList<>();}
        if (consulta == null || consulta.trim().isEmpty()){
            return new ArrayList<>(completa);
        }
        String consultaFormateada = consulta.trim().toLowerCase();
        List<Aventurero> cumplen = new ArrayList<>();
        for (Aventurero revisado: completa) {
            boolean esCodigoAventurero = revisado.getCodigo() != null && revisado.getCodigo().toLowerCase().contains(consultaFormateada);
            boolean esNombreAventurero = revisado.getNombre() != null && revisado.getNombre().toLowerCase().contains(consultaFormateada);
            boolean esNombreMaestro = revisado.getMaestro() != null && revisado.getMaestro().getNombre()
                    != null && revisado.getMaestro().getNombre().contains(consultaFormateada);
            if (esCodigoAventurero|| esNombreAventurero|| esNombreMaestro){
                cumplen.add(revisado);
            }
        }
        return cumplen;

    }

}
