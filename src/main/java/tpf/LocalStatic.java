// code by jph
package tpf;

import java.io.File;

import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.tensor.ext.HomeDirectory;

public enum LocalStatic {
  INSTANCE;

  public final File userdocs = HomeDirectory.Documents(ThePirateFugues.class.getSimpleName());
  public final ResourceLocator resourceLocator = new ResourceLocator(new File(userdocs, "properties"));

  private LocalStatic() {
    userdocs.mkdir();
  }

  public File getBranch(String string) {
    File file = new File(userdocs, string);
    file.mkdir();
    return file;
  }
}
