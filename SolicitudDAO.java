import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class SolicitudDAO {

    // Guarda una solicitud en MySQL
    public void guardarSolicitud(int idProductor, int idMaquinaria, Solicitud solicitud) throws SQLException {

        String sql = "INSERT INTO solicitudes (id_productor, id_maquinaria, problema, ubicacion, urgencia, estado) VALUES (?, ?, ?, ?, ?, ?)";

        Connection conexion = ConexionBD.conectar();

        PreparedStatement consulta = conexion.prepareStatement(sql);

        consulta.setInt(1, idProductor);
        consulta.setInt(2, idMaquinaria);
        consulta.setString(3, solicitud.getDescripcionProblema());
        consulta.setString(4, solicitud.getUbicacion());
        consulta.setString(5, solicitud.getUrgencia());
        consulta.setString(6, solicitud.getEstado());

        consulta.executeUpdate();

        consulta.close();
        conexion.close();
    }

    // Devuelve todas las solicitudes almacenadas en MySQL
    public ArrayList<Solicitud> listarSolicitudes() throws SQLException {

        ArrayList<Solicitud> solicitudes = new ArrayList<>();

        String sql =
                "SELECT s.id_solicitud, p.nombre, p.telefono, p.email, " +
                "m.tipo, m.marca, m.modelo, " +
                "s.problema, s.ubicacion, s.urgencia, s.estado " +
                "FROM solicitudes s " +
                "INNER JOIN productores p ON s.id_productor = p.id_productor " +
                "INNER JOIN maquinarias m ON s.id_maquinaria = m.id_maquinaria";

        Connection conexion = ConexionBD.conectar();

        PreparedStatement consulta = conexion.prepareStatement(sql);

        ResultSet resultado = consulta.executeQuery();

        while (resultado.next()) {

            Productor productor = new Productor(
                    1,
                    resultado.getString("nombre"),
                    resultado.getString("telefono"),
                    resultado.getString("email")
            );

            Maquinaria maquinaria = new Maquinaria(
                    1,
                    resultado.getString("tipo"),
                    resultado.getString("marca"),
                    resultado.getString("modelo")
            );

            Solicitud solicitud = new Solicitud(
                    resultado.getInt("id_solicitud"),
                    productor,
                    maquinaria,
                    resultado.getString("problema"),
                    resultado.getString("ubicacion"),
                    resultado.getString("urgencia")
            );

            // Si la solicitud en MySQL está aceptada, se refleja también en el objeto Java
            if (resultado.getString("estado").equals("Aceptada")) {
                solicitud.aceptarSolicitud(new Mecanico(1, "Mecánico asignado", "", "", "General"));
            }

            solicitudes.add(solicitud);
        }

        resultado.close();
        consulta.close();
        conexion.close();

        return solicitudes;
    }

    // Actualiza el estado de una solicitud en MySQL
    public boolean aceptarSolicitud(int idSolicitud) throws SQLException {

        String sql = "UPDATE solicitudes SET estado = 'Aceptada' WHERE id_solicitud = ? AND estado = 'Pendiente'";

        Connection conexion = ConexionBD.conectar();

        PreparedStatement consulta = conexion.prepareStatement(sql);
        consulta.setInt(1, idSolicitud);

        int filasActualizadas = consulta.executeUpdate();

        consulta.close();
        conexion.close();

        return filasActualizadas > 0;
    }
}