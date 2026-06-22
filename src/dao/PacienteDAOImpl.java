package dao;

import modelo.Paciente;
import util.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAOImpl implements PacienteDAO {

    //  INSERT
    @Override
    public void insertar(Paciente p) throws SQLException {
        String sql = "INSERT INTO pacientes "
                   + "(cedula, nombres, apellidos, fecha_nac, genero, telefono, "
                   + " email, tipo_sangre, alergias, activo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString (1, p.getCedula());
            ps.setString (2, p.getNombres());
            ps.setString (3, p.getApellidos());
            ps.setDate   (4, Date.valueOf(p.getFechaNac()));
            ps.setString (5, p.getGenero());
            ps.setString (6, p.getTelefono());
            ps.setString (7, p.getEmail());
            ps.setString (8, p.getTipoSangre());
            ps.setString (9, p.getAlergias());
            ps.setBoolean(10, p.isActivo());

            ps.executeUpdate();
        }
    }

    //  SELECT
    @Override
    public List<Paciente> listar() throws SQLException {
        String sql = "SELECT * FROM pacientes ORDER BY apellidos";
        List<Paciente> lista = new ArrayList<>();

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    //  UPDATE
    @Override
    public void actualizar(Paciente p) throws SQLException {
        String sql = "UPDATE pacientes SET "
                   + "nombres=?, apellidos=?, fecha_nac=?, genero=?, telefono=?, "
                   + "email=?, tipo_sangre=?, alergias=?, activo=? "
                   + "WHERE cedula=?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString (1, p.getNombres());
            ps.setString (2, p.getApellidos());
            ps.setDate   (3, Date.valueOf(p.getFechaNac()));
            ps.setString (4, p.getGenero());
            ps.setString (5, p.getTelefono());
            ps.setString (6, p.getEmail());
            ps.setString (7, p.getTipoSangre());
            ps.setString (8, p.getAlergias());
            ps.setBoolean(9, p.isActivo());
            ps.setString (10, p.getCedula());

            ps.executeUpdate();
        }
    }

    //  DELETE
    @Override
    public void eliminar(String cedula) throws SQLException {
        String sql = "DELETE FROM pacientes WHERE cedula=?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cedula);
            ps.executeUpdate();
        }
    }

    //  SELECT por cédula
    @Override
    public Paciente buscarPorCedula(String cedula) throws SQLException {
        String sql = "SELECT * FROM pacientes WHERE cedula=?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    private Paciente mapear(ResultSet rs) throws SQLException {
        LocalDate fecha = rs.getDate("fecha_nac") != null
                          ? rs.getDate("fecha_nac").toLocalDate()
                          : null;
        return new Paciente(
            rs.getString("cedula"),
            rs.getString("nombres"),
            rs.getString("apellidos"),
            fecha,
            rs.getString("genero"),
            rs.getString("telefono"),
            rs.getString("email"),
            rs.getString("tipo_sangre"),
            rs.getString("alergias"),
            rs.getBoolean("activo")
        );
    }
}
