package cl.duoc.AnimeLista.controller;

import cl.duoc.AnimeLista.dao.PersistenciaException;
import cl.duoc.AnimeLista.dao.UsuarioDao;
import cl.duoc.AnimeLista.dao.UsuarioDaoImplementada;
import cl.duoc.AnimeLista.model.Usuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class LoginController {

    private static final String VISTA_MAIN = "/cl/duoc/AnimeLista/main-view.fxml";
    private static final String CSS = "/cl/duoc/AnimeLista/estilos.css";

    @FXML
    private TextField txtAlias;

    @FXML
    private PasswordField txtContrasena;

    @FXML
    private Label lblMensaje;

    private final UsuarioDao usuarioDao = new UsuarioDaoImplementada();

    @FXML
    private void onIngresar() {
        String alias = txtAlias.getText().trim();
        String contrasena = txtContrasena.getText().trim();

        if (alias.isEmpty() || contrasena.isEmpty()) {
            lblMensaje.setText("Ingresa tu alias y contraseña.");
            return;
        }

        try {
            Usuario usuario = usuarioDao.iniciarSesion(alias, contrasena);
            if (usuario == null) {
                lblMensaje.setText("Alias o contraseña incorrectos.");
                return;
            }
            abrirVentanaPrincipal(usuario);
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        } catch (IOException e) {
            lblMensaje.setText("No fue posible cargar la ventana principal.");
        }
    }

    private void abrirVentanaPrincipal(Usuario usuario) throws IOException {
        URL urlVista = getClass().getResource(VISTA_MAIN);
        if (urlVista == null) {
            throw new IOException("No se encontró la vista: " + VISTA_MAIN);
        }

        FXMLLoader loader = new FXMLLoader(urlVista);
        Parent raiz = loader.load();

        MainController mainController = loader.getController();
        mainController.setUsuario(usuario);

        Scene escena = new Scene(raiz);
        URL urlCss = getClass().getResource(CSS);
        if (urlCss != null) {
            escena.getStylesheets().add(urlCss.toExternalForm());
        }

        Stage stage = (Stage) txtAlias.getScene().getWindow();
        stage.setTitle("AniTrack - " + usuario.getAlias());
        stage.setScene(escena);
        stage.centerOnScreen();
    }
}