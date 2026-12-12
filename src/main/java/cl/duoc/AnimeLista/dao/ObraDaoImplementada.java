package cl.duoc.AnimeLista.dao;

import cl.duoc.AnimeLista.conexion.ConexionBD;
import cl.duoc.AnimeLista.model.Anime;
import cl.duoc.AnimeLista.model.Obra;
import cl.duoc.AnimeLista.model.Pelicula;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObraDaoImplementada implements ObraDao{
    private static final int TIPO_ANIME = 1;
    private static final int TIPO_PELICULA = 2;

    private static final String SQL_OBTENER_POR_USUARIO =
            "SELECT id, id_usuario, id_tipo, codigo, nombre, genero, "
                    + "calificacion, estado, episodios, emision_finalizada, "
                    + "duracion, anio "
                    + "FROM obra WHERE id_usuario = ? ORDER BY id";

    private static final String SQL_AGREGAR =
            "INSERT INTO obra (id_usuario, id_tipo, codigo, nombre, genero, "
                    + "calificacion, estado, episodios, emision_finalizada, "
                    + "duracion, anio) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE obra SET codigo = ?, nombre = ?, genero = ?, calificacion = ?, "
                    + "estado = ?, episodios = ?, emision_finalizada = ?, "
                    + "duracion = ?, anio = ? "
                    + "WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM obra WHERE id = ?";

    @Override
    public List<Obra> obtenerPorUsuario(int idUsuario) throws PersistenciaException {
        List<Obra> obras = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_POR_USUARIO)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    obras.add(crearDesdeFila(rs));
                }
            }
            return obras;
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible obtener las obras del usuario. "
                            + "Verifica la conexion con la base de datos.", e);
        }
    }

    /** Reconstruye una fila del ResultSet como Anime o Pelicula, con su id. */
    private Obra crearDesdeFila(ResultSet rs) throws SQLException {
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String genero = rs.getString("genero");
        double calificacion = rs.getDouble("calificacion");
        String estado = rs.getString("estado");

        Obra obra;
        if (idTipo == TIPO_ANIME) {
            obra = new Anime(
                    codigo,
                    nombre,
                    genero,
                    calificacion,
                    estado,
                    rs.getInt("episodios"),
                    rs.getBoolean("emision_finalizada")
            );
        } else if (idTipo == TIPO_PELICULA) {
            obra = new Pelicula(
                    codigo,
                    nombre,
                    genero,
                    calificacion,
                    estado,
                    rs.getInt("duracion"),
                    rs.getInt("anio")
            );
        } else {
            throw new SQLException("Tipo de obra desconocido: " + idTipo);
        }

        obra.setId(rs.getInt("id"));
        return obra;
    }

    @Override
    public void agregar(Obra obra, int idUsuario) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_AGREGAR)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idTipoDe(obra));
            asignarDatos(ps, obra, 3); // parametros 3 al 11
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar la obra " + obra.getCodigo() + ".", e);
        }
    }


    private int idTipoDe(Obra obra) {
        return (obra instanceof Anime) ? TIPO_ANIME : TIPO_PELICULA;
    }


    private void asignarDatos(PreparedStatement ps, Obra o, int inicio) throws SQLException {
        ps.setString(inicio, o.getCodigo());
        ps.setString(inicio + 1, o.getNombre());
        ps.setString(inicio + 2, o.getGenero());
        ps.setDouble(inicio + 3, o.getCalificacion());
        ps.setString(inicio + 4, o.getEstado());

        if (o instanceof Anime anime) {
            ps.setInt(inicio + 5, anime.getEpisodios());
            ps.setBoolean(inicio + 6, anime.isEmisionFinalizada());
            ps.setNull(inicio + 7, Types.INTEGER);
            ps.setNull(inicio + 8, Types.INTEGER);
        } else if (o instanceof Pelicula pelicula) {
            ps.setNull(inicio + 5, Types.INTEGER);
            ps.setNull(inicio + 6, Types.BOOLEAN);
            ps.setInt(inicio + 7, pelicula.getDuracion());
            ps.setInt(inicio + 8, pelicula.getAnio());
        }
    }

    @Override
    public void actualizar(Obra obra) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {

            asignarDatos(ps, obra, 1); // parametros 1 al 9
            ps.setInt(10, obra.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No fue posible actualizar la obra: ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible actualizar la obra " + obra.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la obra.", e);
        }
    }











}
