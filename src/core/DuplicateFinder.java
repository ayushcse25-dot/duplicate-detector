package core;

import model.FileInfo;
import model.DuplicateGroup;

import java.io.InputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class DuplicateFinder {

    public List<DuplicateGroup> findDuplicates(List<FileInfo> files)
            throws IOException, NoSuchAlgorithmException {

        Map<Long, List<FileInfo>> sizeGroups = new HashMap<>();

        // Group files by size
        for (FileInfo file : files) {

            sizeGroups.computeIfAbsent(
                file.getFileSize(),
                k -> new ArrayList<>()
            ).add(file);
        }

        List<DuplicateGroup> duplicates = new ArrayList<>();

        // Compare hashes of files having equal sizes
        for (List<FileInfo> group : sizeGroups.values()) {

            if (group.size() < 2) {
                continue;
            }

            Map<String, List<FileInfo>> hashGroups = new HashMap<>();

            for (FileInfo file : group) {

                String hash = calculateHash(file);

                hashGroups.computeIfAbsent(
                    hash,
                    k -> new ArrayList<>()
                ).add(file);
            }

            for (List<FileInfo> matchingFiles : hashGroups.values()) {

                if (matchingFiles.size() > 1) {
                    duplicates.add(new DuplicateGroup(matchingFiles));
                }
            }
        }

        return duplicates;
    }

    private String calculateHash(FileInfo file)
            throws IOException, NoSuchAlgorithmException {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        try (InputStream input =
                Files.newInputStream(file.getFilePath())) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = input.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        byte[] hashBytes = digest.digest();

        StringBuilder result = new StringBuilder();

        for (byte b : hashBytes) {
            result.append(String.format("%02x", b & 0xff));
        }

        return result.toString();
    }
}
