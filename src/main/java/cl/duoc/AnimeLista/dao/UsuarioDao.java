package cl.duoc.AnimeLista.dao;

import cl.duoc.AnimeLista.model.Usuario;

public interface UsuarioDao {
    Usuario iniciarSesion(String alias, String contrasena) throws PersistenciaException;
}
