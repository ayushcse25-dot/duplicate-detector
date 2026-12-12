package model;

import java.util.List;

public class DuplicateGroup {

    private List<FileInfo> files;

    public DuplicateGroup(List<FileInfo> files) {
        this.files = files;
    }

    public List<FileInfo> getFiles() {
        return files;
    }

    public long getRecoverableSpace() {

        long totalSize = 0;

        for (int i = 1; i < files.size(); i++) {
            totalSize += files.get(i).getFileSize();
        }

        return totalSize;
    }
}
