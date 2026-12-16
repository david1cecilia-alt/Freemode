package com.freemode.controladores;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Ventana principal de prueba: de momento solo abre la pantalla de informes. */
public class PrincipalController {

    @FXML
    private void abrirInformes() throws IOException {
        Parent raiz = FXMLLoader.load(getClass().getResource("/vistas/informe.fxml"));
        Stage ventana = new Stage();
        ventana.setTitle("Freemode · Informes");
        ventana.setScene(new Scene(raiz));
        ventana.show();
    }
}
