package sys.io;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.HomeDirectory;

class FileUtilsTest {
  @Test
  void testSome() throws Exception {
    File src = HomeDirectory.file("album_in.jpg");
    File dst = HomeDirectory.file("album_in2.jpg");
    Files.copy(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
  }
}
