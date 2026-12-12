package cl.duoc.AnimeLista.dao;

import cl.duoc.AnimeLista.conexion.ConexionBD;
import cl.duoc.AnimeLista.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDaoImplementada implements UsuarioDao{

    private static final String SQL_INICIAR_SESION =
            "SELECT id, alias, contrasena, limite_minutos "
                    + "FROM usuario WHERE alias = ? AND contrasena = ?";

    @Override
    public Usuario iniciarSesion(String alias, String contrasena) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INICIAR_SESION)) {

            ps.setString(1, alias);
            ps.setString(2, contrasena);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setId(rs.getInt("id"));
                    usuario.setAlias(rs.getString("alias"));
                    usuario.setContrasena(rs.getString("contrasena"));
                    usuario.setLimiteMinutos(rs.getDouble("limite_minutos"));

                    // Cuando tengas ObraDao listo, aquí cargas su lista:
                    // usuario.setObras(obraDao.obtenerPorUsuario(usuario.getId()));
                    return usuario;
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible validar el inicio de sesion.", e);
        }
    }







}
