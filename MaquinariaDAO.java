import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MaquinariaDAO {

    public int guardarMaquinaria(Maquinaria maquinaria) throws SQLException {
        String sql = "INSERT INTO maquinarias (tipo, marca, modelo) VALUES (?, ?, ?)";

        Connection conexion = ConexionBD.conectar();

        PreparedStatement consulta = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
        consulta.setString(1, maquinaria.getTipo());
        consulta.setString(2, maquinaria.getMarca());
        consulta.setString(3, maquinaria.getModelo());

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