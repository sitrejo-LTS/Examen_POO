package dev.xrhozt.examen_poo.repository;

import dev.xrhozt.examen_poo.dao.AventureroDAO;
import dev.xrhozt.examen_poo.dao.MaestroDAO;
import dev.xrhozt.examen_poo.dao.PersistenciaException;
import dev.xrhozt.examen_poo.model.Aventurero;
import dev.xrhozt.examen_poo.model.MaestroGremio;
import dev.xrhozt.examen_poo.model.ValidacionException;

import java.util.ArrayList;
import java.util.List;

public class AventureroRepository {

    private final MaestroDAO maestroDAO;
    private final AventureroDAO aventureroDAO;
    private List<Aventurero> cargados = new ArrayList<>();

    public AventureroRepository(AventureroDAO aventureroDAO, MaestroDAO maestroDAO) {
        this.aventureroDAO = aventureroDAO;
        this.maestroDAO = maestroDAO;
    }

    public List<Aventurero> listarAventureros() throws PersistenciaException{
        cargados = aventureroDAO.obtenerTodos();
        return new ArrayList<>(cargados);
    }

    public List<MaestroGremio> listarMaestros() throws PersistenciaException{
        return maestroDAO.obtenerTodos();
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
        if (maestro == null) {
            throw new ValidacionException("Debe asignar maestro de gremio");
        }
        MaestroGremio existe = maestroDAO.buscarPorCodigo(maestro.getCodigo());
        if (esNuevo) {
            if (existe != null) {
                throw new ValidacionException("Ya existe un Maestro con codigo " + maestro.getCodigo() + ".");
            }
            maestroDAO.insertar(maestro);
        }
        else if (existe == null) {
            throw new ValidacionException("El maestro seleccionado no existe en la base de datos");
        }
    }

    private void deshacerMaestro(MaestroGremio maestro) {
        try {
            maestroDAO.eliminar(maestro.getCodigo());
        } catch (PersistenciaException e) {
            System.err.println("No se pudo deshacer el maestro " + maestro.getCodigo() + ": " + e.getMessage());
        }
    }

    public void registrar(Aventurero aventurero, boolean isNuevo) throws PersistenciaException, ValidacionException{
        if (aventurero == null){throw new ValidacionException("Aventurero no puede ser nulo");}
        if (buscarCodigoAventurero(aventurero.getCodigo())){
            throw new ValidacionException("Ya Existe un aventurero con ese codigo");
        }
        checkMaestro(aventurero.getMaestro(), isNuevo);
        try {
            aventureroDAO.insertar(aventurero);
        } catch (PersistenciaException e) {
            if (isNuevo) {
                deshacerMaestro(aventurero.getMaestro());
            }
            throw e;
        }
    }

    public void actualizar( Aventurero aventurero, boolean isNuevo) throws PersistenciaException, ValidacionException {
        if (aventurero == null) {
            throw new ValidacionException("El Aventurero no puede ser nulo");
        }
        if (!buscarCodigoAventurero(aventurero.getCodigo())) {
            throw new ValidacionException("No se encontro un aventurero registrado con el codigo: " + aventurero.getCodigo());
        }
        checkMaestro(aventurero.getMaestro(), isNuevo);
        try {
            aventureroDAO.actualizar(aventurero);
        } catch (PersistenciaException e) {
            if (isNuevo) {
                deshacerMaestro(aventurero.getMaestro());
            }
            throw e;
        }
    }

    public void eliminarAventurero(String codigoAventurero) throws PersistenciaException{
        if(codigoAventurero == null || codigoAventurero.trim().isEmpty()){
            throw new PersistenciaException( "El Codigo de aventurero no puede estar vacio ni nulo");
        }
        aventureroDAO.eliminar(codigoAventurero.trim());
        cargados.removeIf(aventurero -> aventurero.getCodigo().equals(codigoAventurero.trim()));
    }

    public int obtenerTotalAventureros(){
        return cargados.size();
    }
    public double obtenerSumaRecompensas(){
        double suma = 0;
        for (Aventurero porPagar: cargados){
            suma += porPagar.getRecompensaFinal();
        }
        return suma;
    }

    public List<Aventurero> obtenerConsulta(String consulta){
        if (consulta == null || consulta.trim().isEmpty()){
            return new ArrayList<>(cargados);
        }
        String buscado = consulta.trim().toLowerCase();
        List<Aventurero> cumplen = new ArrayList<>();
        for (Aventurero revisado: cargados) {
            boolean esCodigoAventurero = revisado.getCodigo().toLowerCase().contains(buscado);
            boolean esCodigoMaestro = revisado.getMaestro().getCodigo().toLowerCase().contains(buscado);
            boolean esNombreMaestro = revisado.getMaestro().getNombre().toLowerCase().contains(buscado);
            if (esCodigoAventurero|| esCodigoMaestro|| esNombreMaestro){
                cumplen.add(revisado);
            }
        }
        return cumplen;
    }
}
