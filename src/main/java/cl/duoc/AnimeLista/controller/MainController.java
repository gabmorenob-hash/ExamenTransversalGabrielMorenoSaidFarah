package cl.duoc.AnimeLista.controller;

import cl.duoc.AnimeLista.dao.*;
import cl.duoc.AnimeLista.model.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {

    private final ObraDao obraDao = new ObraDaoImplementada();
    private final UsuarioDao usuarioDao = new UsuarioDaoImplementada();

    @FXML private ComboBox<String> cbUsuario, cbTipo, cbGenero;
    @FXML private TextField txtCodigo, txtNombre, txtCalificacion, txtEpisodios, txtDuracion, txtAnio;
    @FXML private CheckBox chkEmision;
    @FXML private Button btnRegistrar, btnCancelar;
    @FXML private TableView<Obra> tabla;
    @FXML private TableColumn<Obra, Integer> colId;
    @FXML private TableColumn<Obra, String> colUsuario, colTipo, colCodigo, colNombre, colEstado, colDuracion, colDestacada;
    @FXML private Label lblMensaje;

    private Usuario usuario;
    private Obra enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Anime", "Pelicula"));
        cbGenero.setItems(FXCollections.observableArrayList("Acción", "Aventura", "Comedia", "Drama", "Fantasía", "Romance", "Terror"));
        cbTipo.valueProperty().addListener((obs, antes, actual) -> actualizarCampos());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colUsuario.setCellValueFactory(c -> new SimpleStringProperty(usuario.getAlias()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colDuracion.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f", c.getValue().calcularDuracion())));
        colDestacada.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Destacable d && d.esObraDestacada() ? "Sí" : "No"));

        limpiarFormulario();

        // hay que reemplazsar esto cuando hagamos la vista del login creo yo 💥💥💥⛔⛔⛔
        try {
            usuario = usuarioDao.iniciarSesion("sakura_demo", "demo12345");
            if (usuario == null) {
                mostrar("No se encontró el usuario de prueba.");
                return;
            }
            cbUsuario.setValue(usuario.getAlias());
            cbUsuario.setDisable(true);
            cargarTabla();
        } catch (PersistenciaException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        if (usuario == null) {
            mostrar("No hay un usuario conectado.");
            return;
        }
        try {
            Obra obra = crearDesdeFormulario();
            usuario.getObras().remove(enEdicion);
            if (!usuario.puedeAgregarObra(obra)) {
                mostrar("Se supera el límite de minutos del usuario.");
                cargarTabla();
                return;
            }
            if (enEdicion == null) {
                obraDao.agregar(obra, usuario.getId());
            } else {
                obra.setId(enEdicion.getId());
                obraDao.actualizar(obra);
            }
            cargarTabla();
            limpiarFormulario();
            mostrar("Obra guardada correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrar(e.getMessage());
            recargarSinFallar();
        }
    }

    @FXML
    private void onEditar() {
        Obra obra = seleccionada();
        if (obra == null) return;
        limpiarFormulario();
        enEdicion = obra;
        cbTipo.setValue(obra.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(obra.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(obra.getNombre());
        cbGenero.setValue(obra.getGenero());
        txtCalificacion.setText(String.valueOf(obra.getCalificacion()));
        if (obra instanceof Anime anime) {
            txtEpisodios.setText(String.valueOf(anime.getEpisodios()));
            chkEmision.setSelected(anime.isEmisionFinalizada());
        } else if (obra instanceof Pelicula pelicula) {
            txtDuracion.setText(String.valueOf(pelicula.getDuracion()));
            txtAnio.setText(String.valueOf(pelicula.getAnio()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrar("Edición cancelada.");
    }

    @FXML
    private void onAvanzarEstado() {
        Obra obra = seleccionada();
        if (obra == null) return;
        if ("Terminado".equals(obra.getEstado())) {
            mostrar("La obra ya está terminada.");
            return;
        }
        obra.setEstado("Por ver".equals(obra.getEstado()) ? "Viendo" : "Terminado");
        try {
            obraDao.actualizar(obra);
            cargarTabla();
            limpiarFormulario();
            mostrar("Estado actualizado.");
        } catch (PersistenciaException e) {
            mostrar(e.getMessage());
            recargarSinFallar();
        }
    }

    @FXML
    private void onEliminar() {
        Obra obra = seleccionada();
        if (obra == null) return;
        try {
            obraDao.eliminar(obra.getId());
            cargarTabla();
            limpiarFormulario();
            mostrar("Obra eliminada.");
        } catch (PersistenciaException e) {
            mostrar(e.getMessage());
        }
    }

    private Obra crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        String genero = cbGenero.getValue();
        double calificacion;
        try {
            calificacion = Double.parseDouble(txtCalificacion.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La calificación debe ser un número.");
        }
        String estado = enEdicion == null ? "Por ver" : enEdicion.getEstado();

        if ("Anime".equals(tipo)) {
            return new Anime(codigo, nombre, genero, calificacion, estado,
                    leerEntero(txtEpisodios, "Episodios"), chkEmision.isSelected());
        }
        return new Pelicula(codigo, nombre, genero, calificacion, estado,
                leerEntero(txtDuracion, "Duración"), leerEntero(txtAnio, "Año"));
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
    }

    private void cargarTabla() {
        usuario.setObras(new java.util.ArrayList<>(obraDao.obtenerPorUsuario(usuario.getId())));
        tabla.setItems(FXCollections.observableArrayList(usuario.getObras()));
    }

    private void recargarSinFallar() {
        try {
            cargarTabla();
        } catch (PersistenciaException e) {
            mostrar(e.getMessage());
        }
    }

    private Obra seleccionada() {
        Obra obra = tabla.getSelectionModel().getSelectedItem();
        if (obra == null) {
            mostrar("Selecciona una obra de la tabla.");
        }
        return obra;
    }

    private void actualizarCampos() {
        boolean anime = "Anime".equals(cbTipo.getValue());
        boolean pelicula = "Pelicula".equals(cbTipo.getValue());
        txtEpisodios.setDisable(!anime);
        chkEmision.setDisable(!anime);
        txtDuracion.setDisable(!pelicula);
        txtAnio.setDisable(!pelicula);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setValue(null);
        cbGenero.setValue(null);
        cbTipo.setDisable(false);
        txtCodigo.setDisable(false);
        for (TextField t : new TextField[]{txtCodigo, txtNombre, txtCalificacion, txtEpisodios, txtDuracion, txtAnio}) {
            t.clear();
        }
        chkEmision.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCampos();
    }

    private void mostrar(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}