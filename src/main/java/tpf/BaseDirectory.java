// code by jph
package tpf;

import java.io.File;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
public class BaseDirectory {
  public File directory = HomeDirectory.file();

  public boolean isValid() {
    return new File(directory, "index.properties").isFile();
  }
}
