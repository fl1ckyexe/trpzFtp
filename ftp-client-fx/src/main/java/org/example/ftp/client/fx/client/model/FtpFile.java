package org.example.ftp.client.fx.client.model;

public class FtpFile {

    private final String name;
    private final boolean directory;

    public FtpFile(String name, boolean directory) {
        this.name = name;
        this.directory = directory;
    }

    public String getName() {
        return name;
    }

    public boolean isDirectory() {
        return directory;
    }

    public String getType() {
        return directory ? "DIR" : "FILE";
    }
}
