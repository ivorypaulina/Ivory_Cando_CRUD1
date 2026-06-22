package dao;

import modelo.Paciente;
import java.sql.SQLException;
import java.util.List;

public interface PacienteDAO {

    void insertar(Paciente p) throws SQLException;
    List<Paciente> listar() throws SQLException;

    void actualizar(Paciente p) throws SQLException;

    void eliminar(String cedula) throws SQLException;

    Paciente buscarPorCedula(String cedula) throws SQLException;
}
