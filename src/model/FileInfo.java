package model;

import java.nio.file.Path;

public class FileInfo {

    private String fileName;
    private Path filePath;
    private long fileSize;

    public FileInfo(Path filePath) {

        this.filePath = filePath;
        this.fileName = filePath.getFileName().toString();
        this.fileSize = filePath.toFile().length();
    }

    public String getFileName() {
        return fileName;
    }

    public Path getFilePath() {
        return filePath;
    }

    public long getFileSize() {
        return fileSize;
    }
}
