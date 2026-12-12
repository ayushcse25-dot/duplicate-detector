package core;

import interfaces.Scannable;
import model.FileInfo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class FileScanner implements Scannable {

    @Override
    public List<FileInfo> scan(File directory) throws IOException {

        List<FileInfo> files = new ArrayList<>();

        if (!directory.exists() || !directory.isDirectory()) {
            throw new IOException("Invalid directory selected.");
        }

        try (Stream<Path> paths = Files.walk(directory.toPath())) {

            paths.filter(Files::isRegularFile)
                 .forEach(path -> files.add(new FileInfo(path)));
        }

        return files;
    }
}
