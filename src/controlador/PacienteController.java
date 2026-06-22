package controlador;

import dao.PacienteDAO;
import dao.PacienteDAOImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.Paciente;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

public class PacienteController implements Initializable {

    private final PacienteDAO dao = new PacienteDAOImpl();

    @FXML private TextField    txtCedula;
    @FXML private TextField    txtNombres;
    @FXML private TextField    txtApellidos;
    @FXML private DatePicker   dpFechaNac;
    @FXML private RadioButton  rbMasculino;
    @FXML private RadioButton  rbFemenino;
    @FXML private RadioButton  rbOtro;
    @FXML private ToggleGroup  tgGenero;
    @FXML private TextField    txtTelefono;
    @FXML private TextField    txtEmail;
    @FXML private ComboBox<String> cbTipoSangre;
    @FXML private TextArea     taAlergias;
    @FXML private CheckBox     chkActivo;
    @FXML private TextField    txtBusqueda;

    // Botones
    @FXML private Button btnGuardar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnEliminar;

    // TableView y columnas
    @FXML private TableView<Paciente>           tablaPacientes;
    @FXML private TableColumn<Paciente, String> colCedula;
    @FXML private TableColumn<Paciente, String> colNombres;
    @FXML private TableColumn<Paciente, String> colApellidos;
    @FXML private TableColumn<Paciente, String> colFechaNac;
    @FXML private TableColumn<Paciente, String> colGenero;
    @FXML private TableColumn<Paciente, String> colTelefono;
    @FXML private TableColumn<Paciente, String> colEmail;
    @FXML private TableColumn<Paciente, String> colTipoSangre;
    @FXML private TableColumn<Paciente, Boolean> colActivo;

    // Estado interno
    private boolean modoEdicion = false;

    // Patrones de validación
    private static final Pattern PATRON_CEDULA    = Pattern.compile("\\d{10}");
    private static final Pattern PATRON_LETRAS    = Pattern.compile("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]+");
    private static final Pattern PATRON_TELEFONO  = Pattern.compile("(09|02)\\d{8}");
    private static final Pattern PATRON_EMAIL     = Pattern.compile(
            "^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");


    //  INICIALIZACIÓN
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarComboBox();
        configurarColumnas();
        configurarSeleccionTabla();
        configurarBusquedaTiempoReal();
        cargarPacientes();
    }

    private void configurarComboBox() {
        cbTipoSangre.setItems(FXCollections.observableArrayList(
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));
    }

    private void configurarColumnas() {
        colCedula    .setCellValueFactory(new PropertyValueFactory<>("cedula"));
        colNombres   .setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colApellidos .setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colGenero    .setCellValueFactory(new PropertyValueFactory<>("genero"));
        colTelefono  .setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail     .setCellValueFactory(new PropertyValueFactory<>("email"));
        colTipoSangre.setCellValueFactory(new PropertyValueFactory<>("tipoSangre"));
        colActivo    .setCellValueFactory(new PropertyValueFactory<>("activo"));

        // Fecha formateada
        colFechaNac.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getFechaNac() != null
                    ? data.getValue().getFechaNac().toString()
                    : ""));
    }

    private void configurarSeleccionTabla() {
        tablaPacientes.getSelectionModel().selectedItemProperty().addListener(
            (obs, anterior, seleccionado) -> {
                if (seleccionado != null) cargarEnFormulario(seleccionado);
            });
    }

    //  BÚSQUEDA EN TIEMPO REAL
    private ObservableList<Paciente> listaTodosLosPacientes = FXCollections.observableArrayList();

    private void configurarBusquedaTiempoReal() {
        if (txtBusqueda == null) return;
        txtBusqueda.textProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo == null || nuevo.isBlank()) {
                tablaPacientes.setItems(listaTodosLosPacientes);
            } else {
                String filtro = nuevo.toLowerCase();
                ObservableList<Paciente> filtrados = FXCollections.observableArrayList();
                for (Paciente p : listaTodosLosPacientes) {
                    if (p.getCedula().contains(filtro)
                        || p.getNombres().toLowerCase().contains(filtro)
                        || p.getApellidos().toLowerCase().contains(filtro)) {
                        filtrados.add(p);
                    }
                }
                tablaPacientes.setItems(filtrados);
            }
        });
    }

    //  CARGAR TABLA DESDE BD
    private void cargarPacientes() {
        try {
            List<Paciente> lista = dao.listar();
            listaTodosLosPacientes = FXCollections.observableArrayList(lista);
            tablaPacientes.setItems(listaTodosLosPacientes);
        } catch (SQLException e) {
            mostrarError("Error de base de datos", "No se pudo cargar la lista de pacientes:\n" + e.getMessage());
        }
    }

    //  GUARDAR
    @FXML
    private void guardar() {
        if (!validarCampos()) return;

        Paciente p = construirPaciente();

        try {
            if (modoEdicion) {
                dao.actualizar(p);
                mostrarInfo("Éxito", "Paciente actualizado correctamente.");
            } else {
                // Verificar cédula duplicada
                if (dao.buscarPorCedula(p.getCedula()) != null) {
                    mostrarAdvertencia("Cédula duplicada", "Ya existe un paciente con esa cédula.");
                    return;
                }
                dao.insertar(p);
                mostrarInfo("Éxito", "Paciente registrado correctamente.");
            }
            cargarPacientes();
            limpiarFormulario();
        } catch (SQLException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    //  ELIMINAR
    @FXML
    private void eliminar() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAdvertencia("Sin selección", "Debe seleccionar un paciente en la tabla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar al paciente " + seleccionado.getNombres()
                                   + " " + seleccionado.getApellidos() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                dao.eliminar(seleccionado.getCedula());
                cargarPacientes();
                limpiarFormulario();
                mostrarInfo("Eliminado", "El paciente fue eliminado correctamente.");
            } catch (SQLException e) {
                mostrarError("Error de base de datos", e.getMessage());
            }
        }
    }

    //  LIMPIAR FORMULARIO
    @FXML
    private void limpiarFormulario() {
        txtCedula.clear();
        txtCedula.setDisable(false);
        txtNombres.clear();
        txtApellidos.clear();
        dpFechaNac.setValue(null);
        if (tgGenero != null) tgGenero.selectToggle(null);
        txtTelefono.clear();
        txtEmail.clear();
        cbTipoSangre.getSelectionModel().clearSelection();
        taAlergias.clear();
        chkActivo.setSelected(true);
        tablaPacientes.getSelectionModel().clearSelection();
        modoEdicion = false;
        btnGuardar.setText("Guardar");
    }

    //  CARGAR DATOS DEL PACIENTE SELECCIONADO EN EL FORMULARIO
    private void cargarEnFormulario(Paciente p) {
        modoEdicion = true;
        btnGuardar.setText("Actualizar");

        txtCedula.setText(p.getCedula());
        txtCedula.setDisable(true);

        txtNombres.setText(p.getNombres());
        txtApellidos.setText(p.getApellidos());
        dpFechaNac.setValue(p.getFechaNac());

        // Género
        if ("Masculino".equals(p.getGenero()) && rbMasculino != null) rbMasculino.setSelected(true);
        else if ("Femenino".equals(p.getGenero()) && rbFemenino != null) rbFemenino.setSelected(true);
        else if (rbOtro != null) rbOtro.setSelected(true);

        txtTelefono.setText(p.getTelefono());
        txtEmail.setText(p.getEmail() != null ? p.getEmail() : "");
        cbTipoSangre.setValue(p.getTipoSangre());
        taAlergias.setText(p.getAlergias() != null ? p.getAlergias() : "");
        chkActivo.setSelected(p.isActivo());
    }

    //  CONSTRUIR OBJETO Paciente DESDE EL FORMULARIO
    private Paciente construirPaciente() {
        String genero = "";
        if (tgGenero != null && tgGenero.getSelectedToggle() != null) {
            RadioButton rb = (RadioButton) tgGenero.getSelectedToggle();
            genero = rb.getText();
        }
        return new Paciente(
            txtCedula.getText().trim(),
            txtNombres.getText().trim(),
            txtApellidos.getText().trim(),
            dpFechaNac.getValue(),
            genero,
            txtTelefono.getText().trim(),
            txtEmail.getText().trim(),
            cbTipoSangre.getValue(),
            taAlergias.getText().trim(),
            chkActivo.isSelected()
        );
    }

    //  VALIDACIONES
    private boolean validarCampos() {
        StringBuilder errores = new StringBuilder();

        // Cédula
        String cedula = txtCedula.getText().trim();
        if (!PATRON_CEDULA.matcher(cedula).matches()) {
            errores.append("• La cédula debe tener exactamente 10 dígitos.\n");
        }

        // Nombres
        String nombres = txtNombres.getText().trim();
        if (nombres.isEmpty() || !PATRON_LETRAS.matcher(nombres).matches()) {
            errores.append("• El nombre no puede estar vacío ni contener números.\n");
        }

        // Apellidos
        String apellidos = txtApellidos.getText().trim();
        if (apellidos.isEmpty() || !PATRON_LETRAS.matcher(apellidos).matches()) {
            errores.append("• El apellido no puede estar vacío ni contener números.\n");
        }

        // Fecha de nacimiento
        if (dpFechaNac.getValue() == null) {
            errores.append("• Debe ingresar la fecha de nacimiento.\n");
        } else if (dpFechaNac.getValue().isAfter(LocalDate.now())) {
            errores.append("• La fecha de nacimiento no puede ser futura.\n");
        }

        // Género
        if (tgGenero == null || tgGenero.getSelectedToggle() == null) {
            errores.append("• Debe seleccionar un género.\n");
        }

        // Teléfono
        String telefono = txtTelefono.getText().trim();
        if (!PATRON_TELEFONO.matcher(telefono).matches()) {
            errores.append("• El teléfono debe tener 10 dígitos y comenzar con 09 o 02.\n");
        }

        // E-mail (opcional pero con formato válido si se ingresa)
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !PATRON_EMAIL.matcher(email).matches()) {
            errores.append("• El correo electrónico no tiene un formato válido.\n");
        }

        // Tipo de sangre
        if (cbTipoSangre.getValue() == null || cbTipoSangre.getValue().isEmpty()) {
            errores.append("• Debe seleccionar el tipo de sangre.\n");
        }

        // Alergias (máx. 300 caracteres)
        if (taAlergias.getText().length() > 300) {
            errores.append("• El campo alergias no puede superar 300 caracteres.\n");
        }

        if (errores.length() > 0) {
            mostrarError("Errores de validación", errores.toString());
            return false;
        }
        return true;
    }

    //  HELPERS PARA ALERTS
    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
