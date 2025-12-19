package org.example.ftp.client.fx.client;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.ftp.client.fx.client.model.FtpFile;
import org.example.ftp.client.fx.net.FtpClient;

public class ClientController {

    @FXML private TableView<FtpFile> table;
    @FXML private TableColumn<FtpFile, String> nameCol;
    @FXML private TableColumn<FtpFile, String> typeCol;
    @FXML private Label pathLabel;
    @FXML private Label userLabel;
    @FXML private Label serverLabel;
    @FXML private TextArea logArea;


    private final ObservableList<FtpFile> files = FXCollections.observableArrayList();
    private FtpClient client;

    // ================== INIT (ТОЛЬКО UI) ==================
    @FXML
    public void initialize() {
        nameCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getName())
        );
        typeCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getType())
        );
        table.setItems(files);

        // 👉 ДВОЙНОЙ КЛИК ПО ПАПКЕ
        table.setRowFactory(tv -> {
            TableRow<FtpFile> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    FtpFile file = row.getItem();
                    if (file.isDirectory()) {
                        changeDirectory(file.getName());
                    }
                }
            });
            return row;
        });
    }

    // ================== ВЫЗЫВАЕТ LOGIN ==================
    public void setClient(FtpClient client) {
        this.client = client;

        userLabel.setText(client.getUsername());
        serverLabel.setText(client.getHost() + ":" + client.getPort());

        loadDirectory();
    }
    @FXML
    public void onRefreshLogs() {

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                String resp = client.sendAndRead("LOGS");
                return resp.substring(4);
            }
        };

        task.setOnSucceeded(e -> logArea.setText(task.getValue()));
        task.setOnFailed(e -> task.getException().printStackTrace());

        new Thread(task).start();
    }






    // ================== LIST (В ФОНЕ) ==================
    private void loadDirectory() {

        Task<ObservableList<FtpFile>> task = new Task<>() {
            @Override
            protected ObservableList<FtpFile> call() throws Exception {

                ObservableList<FtpFile> result = FXCollections.observableArrayList();

                for (String name : client.list()) {
                    boolean isDir = !name.contains(".");
                    result.add(new FtpFile(name, isDir));
                }

                return result;
            }

        };

        task.setOnSucceeded(e -> {
            files.setAll(task.getValue());
            try {
                pathLabel.setText(client.pwd());
            } catch (Exception ignored) {}
        });

        task.setOnFailed(e -> task.getException().printStackTrace());

        new Thread(task).start();
    }

    // ================== CWD (В ФОНЕ) ==================
    private void changeDirectory(String dir) {

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                client.cwd(dir);
                return null;
            }
        };

        task.setOnSucceeded(e -> loadDirectory());
        task.setOnFailed(e -> task.getException().printStackTrace());

        new Thread(task).start();
    }
    @FXML
    public void onUp() {
        changeDirectory("..");
    }


    // ================== КНОПКИ (ПОКА ЗАГЛУШКИ) ==================
    @FXML public void onUpload() {}
    @FXML public void onDownload() {}
    @FXML public void onDelete() {}


}
