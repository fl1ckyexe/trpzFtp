package org.example.ftp.client.fx.login;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.ftp.client.fx.net.FtpClient;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    public void onLogin() {

        errorLabel.setText("Connecting...");
        errorLabel.setTextFill(javafx.scene.paint.Color.BLACK);

        Task<FtpClient> task = new Task<>() {
            @Override
            protected FtpClient call() throws Exception {

                FtpClient client = new FtpClient("127.0.0.1", 2121);
                client.connect();

                if (!client.login(
                        loginField.getText(),
                        passwordField.getText()
                )) {
                    throw new IllegalStateException("Invalid credentials");
                }

                return client;
            }
        };

        task.setOnSucceeded(e -> {
            FtpClient client = task.getValue();

            open(
                    client.isAdmin()
                            ? "/org/example/ftp/client/fx/admin/AdminView.fxml"
                            : "/org/example/ftp/client/fx/client/ClientView.fxml",
                    client.isAdmin() ? "Admin Panel" : "FTP Client",
                    client
            );
        });

        task.setOnFailed(e -> {
            errorLabel.setText(task.getException().getMessage());
            errorLabel.setTextFill(javafx.scene.paint.Color.RED);
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void open(String fxml, String title, FtpClient client) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(title);

            loader.getController()
                    .getClass()
                    .getMethod("setClient", FtpClient.class)
                    .invoke(loader.getController(), client);

            stage.show();
            ((Stage) loginField.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Failed to open window");
        }
    }
}
