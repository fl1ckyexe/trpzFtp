package org.example.ftp.client.fx.admin;

import javafx.fxml.FXML;
import org.example.ftp.client.fx.net.FtpClient;

public class AdminController {

    private FtpClient client;

    public void setClient(FtpClient client) {
        this.client = client;
    }

    @FXML
    public void onShutdown() {
        client.disconnect();
        System.exit(0);
    }

}
