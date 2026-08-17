package com.example.ciphervault;

import com.example.ciphervault.crypto.AesEncryptor;
import com.example.ciphervault.util.FileUtil;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;

public class CipherVaultApp extends Application {

    private File selectedFile;

    @Override
    public void start(Stage primaryStage) {
        Label dropZoneLabel = new Label("Drag a file here, or click Browse");
        dropZoneLabel.setStyle("-fx-border-color: gray; -fx-border-style: dashed; -fx-padding: 40;");

        dropZoneLabel.setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
        });

        dropZoneLabel.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            if (db.hasFiles()) {
                selectedFile = db.getFiles().get(0);
                dropZoneLabel.setText("Selected: " + selectedFile.getName());
            }
            event.setDropCompleted(true);
            event.consume();
        });

        Button browseButton = new Button("Browse");
        browseButton.setOnAction(event -> {
            FileChooser fileChooser = new FileChooser();
            File chosen = fileChooser.showOpenDialog(primaryStage);
            if (chosen != null) {
                selectedFile = chosen;
                dropZoneLabel.setText("Selected: " + selectedFile.getName());
            }
        });

        // your part: build the rest — password field, encrypt/decrypt buttons,
        // and the VBox/Scene/primaryStage wiring, same pattern as study-tracker
    }

    public static void main(String[] args) {
        launch(args);
    }
}