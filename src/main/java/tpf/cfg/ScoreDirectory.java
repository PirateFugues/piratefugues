// code by jph
package tpf.cfg;

import java.io.File;

import ch.alpine.bridge.ref.ann.FieldExistingDirectory;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
public class ScoreDirectory {
  @FieldExistingDirectory
  public File directory = HomeDirectory.Database.resolve().toFile();

  public boolean isValid() {
    return new File(directory, "index.properties").isFile();
  }
}
