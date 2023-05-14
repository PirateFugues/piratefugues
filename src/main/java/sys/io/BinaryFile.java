package sys.io;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@Deprecated
public enum BinaryFile {
  ;
  public static byte[] read(File file) throws IOException {
    return Files.readAllBytes(file.toPath());
  }

  public static void write(File file, byte[] data) throws IOException {
    Files.write(file.toPath(), data);
  }
}
