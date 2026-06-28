import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductorDAO {

    public int guardarProductor(Productor productor) throws SQLException {
        String sql = "INSERT INTO productores (nombre, telefono, email) VALUES (?, ?, ?)";

        Connection conexion = ConexionBD.conectar();

        PreparedStatement consulta = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
        consulta.setString(1, productor.getNombre());
        consulta.setString(2, productor.getTelefono());
        consulta.setString(3, productor.getEmail());

        consulta.executeUpdate();

        ResultSet claves = consulta.getGeneratedKeys();

        int idGenerado = 0;

        if (claves.next()) {
            idGenerado = claves.getInt(1);
        }

        claves.close();
        consulta.close();
        conexion.close();

        return idGenerado;
    }
}