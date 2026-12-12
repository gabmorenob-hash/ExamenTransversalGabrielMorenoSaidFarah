package cl.duoc.AnimeLista.dao;

import cl.duoc.AnimeLista.model.Obra;

import java.util.List;

public interface ObraDao {
    List<Obra> obtenerPorUsuario(int idUsuario) throws PersistenciaException;
    void agregar(Obra obra, int idUsuario) throws PersistenciaException;
    void actualizar(Obra obra) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;



}
