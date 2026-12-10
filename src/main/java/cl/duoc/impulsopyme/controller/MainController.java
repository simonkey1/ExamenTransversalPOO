package cl.duoc.impulsopyme.controller;

import cl.duoc.impulsopyme.dao.InscripcionDAO;
import cl.duoc.impulsopyme.dao.InscripcionDAOImpl;
import cl.duoc.impulsopyme.dao.ParticipanteDAO;
import cl.duoc.impulsopyme.dao.ParticipanteDAOImpl;
import cl.duoc.impulsopyme.dao.PersistenciaException;
import cl.duoc.impulsopyme.model.Facturable;
import cl.duoc.impulsopyme.model.Inscripcion;
import cl.duoc.impulsopyme.model.InscripcionCurso;
import cl.duoc.impulsopyme.model.InscripcionTaller;
import cl.duoc.impulsopyme.model.Participante;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.Locale;
import java.util.Optional;

/**
 * Controlador principal de la ventana JavaFX de Academia Impulso Pyme.
 */
public class MainController {

    private static final int MAX_INSCRIPCIONES_POR_PARTICIPANTE = 3;
    private static final int MAX_CURSOS_ACTIVOS = 15;
    private static final int MAX_TALLERES_ACTIVOS = 10;

    private static final String OPCION_SI = "Si";
    private static final String OPCION_NO = "No";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final ParticipanteDAO participanteDAO = new ParticipanteDAOImpl();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAOImpl();
    private final ObservableList<Inscripcion> listaInscripciones = FXCollections.observableArrayList();
    private final ObservableList<Participante> listaParticipantes = FXCollections.observableArrayList();

    private Inscripcion inscripcionEnEdicion;
    private Participante participanteEnEdicion;

    @FXML
    private Label lblCupos;
    @FXML
    private Label lblTituloFormInscripcion;
    @FXML
    private ComboBox<String> cbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombreActividad;
    @FXML
    private TextField txtHorasTotales;
    @FXML
    private ComboBox<Participante> cbParticipante;
    @FXML
    private VBox paneCurso;
    @FXML
    private TextField txtCantidadModulos;
    @FXML
    private ComboBox<String> cbModalidad;
    @FXML
    private VBox paneTaller;
    @FXML
    private ComboBox<String> cbNivel;
    @FXML
    private ComboBox<String> cbIncluyeMateriales;
    @FXML
    private Button btnLimpiarInscripcion;
    @FXML
    private Button btnGuardarInscripcion;

    @FXML
    private TableView<Inscripcion> tblInscripciones;
    @FXML
    private TableColumn<Inscripcion, String> colCodigo;
    @FXML
    private TableColumn<Inscripcion, String> colTipo;
    @FXML
    private TableColumn<Inscripcion, String> colActividad;
    @FXML
    private TableColumn<Inscripcion, String> colParticipante;
    @FXML
    private TableColumn<Inscripcion, Integer> colHoras;
    @FXML
    private TableColumn<Inscripcion, String> colEstado;
    @FXML
    private TableColumn<Inscripcion, String> colDetalle;
    @FXML
    private TableColumn<Inscripcion, String> colArancel;

    @FXML
    private Label lblTituloFormParticipante;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombreParticipante;
    @FXML
    private TextField txtCorreo;
    @FXML
    private TextField txtTelefono;
    @FXML
    private Button btnGuardarParticipante;

    @FXML
    private TableView<Participante> tblParticipantes;
    @FXML
    private TableColumn<Participante, String> colRut;
    @FXML
    private TableColumn<Participante, String> colNombreParticipante;
    @FXML
    private TableColumn<Participante, String> colCorreo;
    @FXML
    private TableColumn<Participante, String> colTelefono;

    @FXML
    private Label lblMensaje;

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTablas();
        cargarDatosIniciales();
    }

    private void configurarCombos() {
        cbTipo.setItems(FXCollections.observableArrayList(InscripcionCurso.TIPO, InscripcionTaller.TIPO));
        cbTipo.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> actualizarPanelPorTipo());
        cbTipo.setValue(InscripcionCurso.TIPO);

        cbModalidad.setItems(FXCollections.observableArrayList(InscripcionCurso.MODALIDADES_VALIDAS));
        cbModalidad.setValue(InscripcionCurso.MODALIDAD_PRESENCIAL);

        cbNivel.setItems(FXCollections.observableArrayList(InscripcionTaller.NIVELES_VALIDOS));
        cbNivel.setValue(InscripcionTaller.NIVEL_BASICO);

        cbIncluyeMateriales.setItems(FXCollections.observableArrayList(OPCION_SI, OPCION_NO));
        cbIncluyeMateriales.setValue(OPCION_NO);

        cbParticipante.setItems(listaParticipantes);
    }

    private void configurarTablas() {
        tblInscripciones.setItems(listaInscripciones);
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colActividad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreActividad()));
        colParticipante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getParticipante().toString()));
        colHoras.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getHorasTotales()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(formatearDetalleTabla(c.getValue())));
        colArancel.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(LOCALE_CL, "$%,d", c.getValue().calcularArancel())));

        tblParticipantes.setItems(listaParticipantes);
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombreParticipante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
    }

    private void cargarDatosIniciales() {
        try {
            recargarListas();
            mostrarMensaje("Datos cargados correctamente.", TipoMensaje.INFO);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), TipoMensaje.ERROR);
        }
    }

    private void recargarListas() throws PersistenciaException {
        Participante seleccionado = cbParticipante.getValue();
        listaParticipantes.setAll(participanteDAO.obtenerTodos());
        if (seleccionado != null) {
            listaParticipantes.stream()
                    .filter(p -> p.getId() == seleccionado.getId())
                    .findFirst()
                    .ifPresent(cbParticipante::setValue);
        }
        listaInscripciones.setAll(inscripcionDAO.obtenerTodas());
        actualizarResumenCupos();
    }

    private void actualizarResumenCupos() {
        long cursosActivos = listaInscripciones.stream()
                .filter(i -> InscripcionCurso.TIPO.equals(i.getTipo()) && i.estaActiva())
                .count();
        long talleresActivos = listaInscripciones.stream()
                .filter(i -> InscripcionTaller.TIPO.equals(i.getTipo()) && i.estaActiva())
                .count();
        lblCupos.setText(String.format("Cupos activos — Cursos: %d/%d | Talleres: %d/%d",
                cursosActivos, MAX_CURSOS_ACTIVOS, talleresActivos, MAX_TALLERES_ACTIVOS));
    }

    private void actualizarPanelPorTipo() {
        boolean esCurso = InscripcionCurso.TIPO.equals(cbTipo.getValue());
        paneCurso.setVisible(esCurso);
        paneCurso.setManaged(esCurso);
        paneTaller.setVisible(!esCurso);
        paneTaller.setManaged(!esCurso);
    }

    @FXML
    private void guardarInscripcion() {
        try {
            Inscripcion inscripcion = construirInscripcionDesdeFormulario();
            if (inscripcionEnEdicion == null) {
                registrarInscripcion(inscripcion);
                recargarListas();
                limpiarFormularioInscripcion();
                mostrarMensaje("Inscripción " + inscripcion.getCodigo() + " registrada en estado Pendiente.",
                        TipoMensaje.EXITO);
            } else {
                inscripcion.setId(inscripcionEnEdicion.getId());
                actualizarInscripcion(inscripcion);
                recargarListas();
                limpiarFormularioInscripcion();
                mostrarMensaje("Inscripción " + inscripcion.getCodigo() + " actualizada correctamente.",
                        TipoMensaje.EXITO);
            }
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), TipoMensaje.ERROR);
        }
    }

    private void registrarInscripcion(Inscripcion inscripcion) throws PersistenciaException {
        Participante participante = inscripcion.getParticipante();
        if (participante == null || participante.getId() <= 0
                || participanteDAO.buscarPorId(participante.getId()) == null) {
            throw new IllegalStateException("El participante seleccionado no existe en el sistema.");
        }
        if (inscripcionDAO.existeCodigo(inscripcion.getCodigo())) {
            throw new IllegalStateException(
                    "Ya existe una inscripción registrada con el código " + inscripcion.getCodigo() + ".");
        }
        validarLimiteParticipante(participante.getId());
        validarCupoPorTipo(inscripcion.getTipo());
        inscripcionDAO.insertar(inscripcion);
    }

    private void actualizarInscripcion(Inscripcion inscripcion) throws PersistenciaException {
        Inscripcion actual = inscripcionDAO.buscarPorId(inscripcion.getId());
        if (actual == null) {
            throw new IllegalStateException("La inscripción seleccionada ya no existe.");
        }
        if (!actual.getCodigo().equals(inscripcion.getCodigo())) {
            throw new IllegalStateException("El código de la inscripción es inmutable y no puede modificarse.");
        }
        if (!actual.getTipo().equals(inscripcion.getTipo())) {
            throw new IllegalStateException("El tipo de inscripción no puede modificarse una vez creado.");
        }
        Participante participante = inscripcion.getParticipante();
        if (participante == null || participante.getId() <= 0
                || participanteDAO.buscarPorId(participante.getId()) == null) {
            throw new IllegalStateException("El participante seleccionado no existe en el sistema.");
        }
        if (actual.getParticipante().getId() != participante.getId()) {
            validarLimiteParticipante(participante.getId());
        }
        inscripcion.restaurarEstado(actual.getEstado());
        inscripcionDAO.actualizar(inscripcion);
    }

    private void validarLimiteParticipante(int idParticipante) throws PersistenciaException {
        if (inscripcionDAO.contarPorParticipante(idParticipante) >= MAX_INSCRIPCIONES_POR_PARTICIPANTE) {
            throw new IllegalStateException(
                    "Regla R2: el participante ya alcanzó el máximo de "
                            + MAX_INSCRIPCIONES_POR_PARTICIPANTE + " inscripciones.");
        }
    }

    private void validarCupoPorTipo(String tipo) throws PersistenciaException {
        int limite = InscripcionCurso.TIPO.equals(tipo) ? MAX_CURSOS_ACTIVOS : MAX_TALLERES_ACTIVOS;
        if (inscripcionDAO.contarActivasPorTipo(tipo) >= limite) {
            throw new IllegalStateException(
                    "Regla R3: se alcanzó el límite de " + limite
                            + " inscripciones activas para tipo " + tipo + ".");
        }
    }

    private Inscripcion construirInscripcionDesdeFormulario() {
        String tipo = cbTipo.getValue();
        String codigo = inscripcionEnEdicion == null ? txtCodigo.getText() : inscripcionEnEdicion.getCodigo();
        String nombreActividad = txtNombreActividad.getText();
        int horasTotales = parsearEntero(txtHorasTotales.getText(), "Horas totales");
        Participante participante = cbParticipante.getValue();

        if (InscripcionCurso.TIPO.equals(tipo)) {
            int modulos = parsearEntero(txtCantidadModulos.getText(), "Módulos");
            return new InscripcionCurso(codigo, nombreActividad, horasTotales, participante,
                    modulos, cbModalidad.getValue());
        }
        boolean incluyeMateriales = OPCION_SI.equals(cbIncluyeMateriales.getValue());
        return new InscripcionTaller(codigo, nombreActividad, horasTotales, participante,
                cbNivel.getValue(), incluyeMateriales);
    }

    @FXML
    private void editarInscripcionSeleccionada() {
        Inscripcion seleccionada = tblInscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una inscripción de la tabla para editar.", TipoMensaje.INFO);
            return;
        }
        inscripcionEnEdicion = seleccionada;
        lblTituloFormInscripcion.setText("Editando " + seleccionada.getCodigo());
        btnGuardarInscripcion.setText("Actualizar");

        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtCodigo.setDisable(true);
        txtNombreActividad.setText(seleccionada.getNombreActividad());
        txtHorasTotales.setText(String.valueOf(seleccionada.getHorasTotales()));

        listaParticipantes.stream()
                .filter(p -> p.getId() == seleccionada.getParticipante().getId())
                .findFirst()
                .ifPresent(cbParticipante::setValue);

        if (seleccionada instanceof InscripcionCurso curso) {
            txtCantidadModulos.setText(String.valueOf(curso.getCantidadModulos()));
            cbModalidad.setValue(curso.getModalidad());
        } else if (seleccionada instanceof InscripcionTaller taller) {
            cbNivel.setValue(taller.getNivel());
            cbIncluyeMateriales.setValue(taller.isIncluyeMateriales() ? OPCION_SI : OPCION_NO);
        }
        mostrarMensaje("Editando inscripción " + seleccionada.getCodigo() + " (código y tipo bloqueados).",
                TipoMensaje.INFO);
    }

    @FXML
    private void avanzarEstadoSeleccionado() {
        Inscripcion seleccionada = tblInscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una inscripción para avanzar su estado.", TipoMensaje.INFO);
            return;
        }
        try {
            seleccionada.avanzarEstado();
            inscripcionDAO.actualizar(seleccionada);
            recargarListas();
            mostrarMensaje("Inscripción " + seleccionada.getCodigo() + " avanzó a estado: " + seleccionada.getEstado() + ".",
                    TipoMensaje.EXITO);
        } catch (IllegalStateException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), TipoMensaje.ERROR);
        }
    }

    @FXML
    private void verResumenCobroSeleccionado() {
        Inscripcion seleccionada = tblInscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una inscripción para ver su resumen de cobro.", TipoMensaje.INFO);
            return;
        }
        Facturable facturable = seleccionada;
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resumen de cobro — " + seleccionada.getCodigo());
        alert.setHeaderText("Detalle de arancel calculado");
        alert.setContentText(facturable.generarResumenCobro());
        alert.showAndWait();
        mostrarMensaje("Resumen de cobro generado para " + seleccionada.getCodigo() + ".", TipoMensaje.INFO);
    }

    @FXML
    private void eliminarInscripcionSeleccionada() {
        Inscripcion seleccionada = tblInscripciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una inscripción para eliminar.", TipoMensaje.INFO);
            return;
        }
        if (!confirmarEliminacion("¿Eliminar la inscripción " + seleccionada.getCodigo() + "?")) {
            return;
        }
        try {
            inscripcionDAO.eliminar(seleccionada.getId());
            if (inscripcionEnEdicion != null && inscripcionEnEdicion.getId() == seleccionada.getId()) {
                limpiarFormularioInscripcion();
            }
            recargarListas();
            mostrarMensaje("Inscripción " + seleccionada.getCodigo() + " eliminada.", TipoMensaje.EXITO);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), TipoMensaje.ERROR);
        }
    }

    @FXML
    private void limpiarFormularioInscripcion() {
        inscripcionEnEdicion = null;
        lblTituloFormInscripcion.setText("Nueva inscripción");
        btnGuardarInscripcion.setText("Registrar");
        cbTipo.setDisable(false);
        cbTipo.setValue(InscripcionCurso.TIPO);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtNombreActividad.clear();
        txtHorasTotales.clear();
        cbParticipante.setValue(null);
        txtCantidadModulos.clear();
        cbModalidad.setValue(InscripcionCurso.MODALIDAD_PRESENCIAL);
        cbNivel.setValue(InscripcionTaller.NIVEL_BASICO);
        cbIncluyeMateriales.setValue(OPCION_NO);
    }

    @FXML
    private void guardarParticipante() {
        try {
            Participante participante = new Participante(
                    txtRut.getText(),
                    txtNombreParticipante.getText(),
                    txtCorreo.getText(),
                    txtTelefono.getText()
            );
            if (participanteEnEdicion == null) {
                if (participanteDAO.buscarPorRut(participante.getRut()) != null) {
                    throw new IllegalStateException(
                            "Ya existe un participante registrado con el RUT " + participante.getRut() + ".");
                }
                participanteDAO.insertar(participante);
                recargarListas();
                limpiarFormularioParticipante();
                mostrarMensaje("Participante " + participante.getRut() + " registrado correctamente.",
                        TipoMensaje.EXITO);
            } else {
                participante.setId(participanteEnEdicion.getId());
                Participante existente = participanteDAO.buscarPorRut(participante.getRut());
                if (existente != null && existente.getId() != participante.getId()) {
                    throw new IllegalStateException(
                            "Ya existe otro participante registrado con el RUT " + participante.getRut() + ".");
                }
                participanteDAO.actualizar(participante);
                recargarListas();
                limpiarFormularioParticipante();
                mostrarMensaje("Participante " + participante.getRut() + " actualizado correctamente.",
                        TipoMensaje.EXITO);
            }
        } catch (IllegalArgumentException | IllegalStateException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), TipoMensaje.ERROR);
        }
    }

    @FXML
    private void editarParticipanteSeleccionado() {
        Participante seleccionado = tblParticipantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un participante de la tabla para editar.", TipoMensaje.INFO);
            return;
        }
        participanteEnEdicion = seleccionado;
        lblTituloFormParticipante.setText("Editando participante");
        btnGuardarParticipante.setText("Actualizar");
        txtRut.setText(seleccionado.getRut());
        txtNombreParticipante.setText(seleccionado.getNombreCompleto());
        txtCorreo.setText(seleccionado.getCorreo());
        txtTelefono.setText(seleccionado.getTelefono());
        mostrarMensaje("Editando participante " + seleccionado.getRut() + ".", TipoMensaje.INFO);
    }

    @FXML
    private void eliminarParticipanteSeleccionado() {
        Participante seleccionado = tblParticipantes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un participante para eliminar.", TipoMensaje.INFO);
            return;
        }
        if (!confirmarEliminacion("¿Eliminar al participante " + seleccionado.getNombreCompleto() + "?")) {
            return;
        }
        try {
            if (inscripcionDAO.contarPorParticipante(seleccionado.getId()) > 0) {
                throw new IllegalStateException(
                        "No es posible eliminar el participante porque tiene inscripciones asociadas.");
            }
            participanteDAO.eliminar(seleccionado.getId());
            if (participanteEnEdicion != null && participanteEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormularioParticipante();
            }
            recargarListas();
            mostrarMensaje("Participante " + seleccionado.getRut() + " eliminado.", TipoMensaje.EXITO);
        } catch (IllegalStateException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), TipoMensaje.ERROR);
        }
    }

    @FXML
    private void limpiarFormularioParticipante() {
        participanteEnEdicion = null;
        lblTituloFormParticipante.setText("Nuevo participante");
        btnGuardarParticipante.setText("Registrar");
        txtRut.clear();
        txtNombreParticipante.clear();
        txtCorreo.clear();
        txtTelefono.clear();
    }

    @FXML
    private void refrescarTodo() {
        try {
            recargarListas();
            mostrarMensaje("Listas actualizadas desde la base de datos.", TipoMensaje.INFO);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), TipoMensaje.ERROR);
        }
    }

    private int parsearEntero(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero válido.");
        }
    }

    private String formatearDetalleTabla(Inscripcion inscripcion) {
        if (inscripcion instanceof InscripcionCurso curso) {
            return curso.getCantidadModulos() + " mód. | " + curso.getModalidad();
        }
        if (inscripcion instanceof InscripcionTaller taller) {
            return taller.getNivel() + " | Mat: " + (taller.isIncluyeMateriales() ? OPCION_SI : OPCION_NO);
        }
        return "";
    }

    private boolean confirmarEliminacion(String pregunta) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(pregunta);
        Optional<ButtonType> resultado = confirmacion.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    private void mostrarMensaje(String texto, TipoMensaje tipo) {
        lblMensaje.setText(texto);
        switch (tipo) {
            case EXITO -> lblMensaje.setStyle(
                    "-fx-padding: 8 12 8 12; -fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-background-radius: 4;");
            case ERROR -> lblMensaje.setStyle(
                    "-fx-padding: 8 12 8 12; -fx-background-color: #fee2e2; -fx-text-fill: #991b1b; -fx-background-radius: 4;");
            case INFO -> lblMensaje.setStyle(
                    "-fx-padding: 8 12 8 12; -fx-background-color: #dbeafe; -fx-text-fill: #1e40af; -fx-background-radius: 4;");
        }
    }

    private enum TipoMensaje {
        EXITO, INFO, ERROR
    }
}
