package com.example.ciphervault;

import java.io.File;

import com.example.ciphervault.crypto.AesEncryptor;
import com.example.ciphervault.util.FileUtil;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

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
        Label passwordLabel = new Label("Enter Password");
        PasswordField passwordField = new PasswordField();

        Button encryptButton = new Button("Encrypt");
        encryptButton.setOnAction(event -> {
            String password = passwordField.getText();

            if (selectedFile == null) {
                new Alert(Alert.AlertType.WARNING, "No file selected").showAndWait();
                return;
            }
            if (password.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Your Password is Empty").showAndWait();
                return;
            }

            try {
                byte[] plaintext = FileUtil.readFile(selectedFile.toPath());
                byte[] encrypted = AesEncryptor.encrypt(plaintext, password.toCharArray());

                File outputFile = new File(selectedFile.getAbsolutePath() + ".enc");
                FileUtil.writeFile(outputFile.toPath(), encrypted);

                new Alert(Alert.AlertType.INFORMATION, "Encrypted successfully: " + outputFile.getName()).showAndWait();
            } catch (RuntimeException e) {
                new Alert(Alert.AlertType.ERROR, "Encryption failed: " + e.getMessage()).showAndWait();
            }
        });
        // your part: build the rest — password field, encrypt/decrypt buttons,
        // and the VBox/Scene/primaryStage wiring, same pattern as study-tracker
        Button decryptButton = new Button("Decrypt");
        decryptButton.setOnAction(event -> {
            String password = passwordField.getText();

            // 1. same two validation checks as encrypt (selectedFile == null,
            // password.isBlank())
            // — show a WARNING alert and return for each
            if (selectedFile == null) {
                new Alert(Alert.AlertType.WARNING, "No file selected").showAndWait();
                return;
            }
            if (password.isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Your Password is Empty").showAndWait();
                return;
            }
            try {
                byte[] encryptedData = FileUtil.readFile(selectedFile.toPath());
                byte[] decrypted = AesEncryptor.decrypt(encryptedData, password.toCharArray());

                String originalName = selectedFile.getName();
                String outputName;
                if (originalName.endsWith(".enc")) {
                    outputName = originalName.substring(0, originalName.length() - 4);
                } else {
                    outputName = "decrypted_" + originalName;
                }

                File outputFile = new File(selectedFile.getParentFile(), outputName);
                FileUtil.writeFile(outputFile.toPath(), decrypted);

                new Alert(Alert.AlertType.INFORMATION, "Decrypted successfully: " + outputFile.getName()).showAndWait();
            } catch (RuntimeException e) {
                new Alert(Alert.AlertType.ERROR, "Decryption failed: " + e.getMessage()).showAndWait();
            }
            // 2. read the encrypted bytes: FileUtil.readFile(selectedFile.toPath())

            // 3. call AesEncryptor.decrypt(...) with those bytes and password.toCharArray()

            // 4. figure out an output filename — think about what makes sense:
            // if selectedFile's name ends with ".enc", strip that suffix off;
            // otherwise, prepend something like "decrypted_" to the name
            // (String has methods like .endsWith(...) and .substring(...) that'll help
            // here)

            // 5. write the decrypted bytes to that output file via FileUtil.writeFile(...)

            // 6. wrap steps 2-5 in try/catch(RuntimeException e) — success shows an
            // INFORMATION alert, failure shows an ERROR alert (remember: a wrong
            // password will land here, since AesEncryptor.decrypt throws in that case)
        });

        VBox encryptBox = new VBox(10, dropZoneLabel, browseButton, passwordLabel, passwordField, encryptButton);
        encryptBox.setPadding(new Insets(5));

        Scene scene = new Scene(encryptBox, 400, 300);
        primaryStage.setTitle("Encrypt");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}