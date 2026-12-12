package interfaces;

import model.FileInfo;
import java.io.File;
import java.io.IOException;
import java.util.List;

public interface Scannable {

    List<FileInfo> scan(File directory) throws IOException;
}
