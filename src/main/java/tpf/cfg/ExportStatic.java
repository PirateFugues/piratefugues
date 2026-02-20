// code by jph
package tpf.cfg;

import java.io.File;

import ch.alpine.bridge.io.DeleteDirectory;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.tensor.ext.HomeDirectory;

public enum ExportStatic {
  INSTANCE;

  ResourceLocator resourceLocator = new ResourceLocator(HomeDirectory.Ephemeral.mk_dirs("PirateFugues"));

  public ResourceLocator resourceLocator() {
    return resourceLocator;
  }

  public File getExportBranch(String string) {
    return resourceLocator.sub(string).resolve("").toFile();
  }

  /** max number of files to be deleted for normal dump */
  private static final int dumpOf_normal = 2000;
  /** max number of files to be deleted for massive dump */
  private static final int dumpOf_massive = 10000;

  /** @param cls
   * @return empty directory */
  public File dumpOf(Class<?> cls) {
    return dumpOfMax(cls, dumpOf_normal);
  }

  public File massiveDumpOf(Class<?> cls) {
    return dumpOfMax(cls, dumpOf_massive);
  }

  private File dumpOfMax(Class<?> cls, final int max) {
    File myFile = resourceLocator.sub("dump").resolve(cls.getSimpleName()).toFile();
    try {
      System.out.println("deleted " + DeleteDirectory.of(myFile.toPath(), 1, max).fileCount());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    myFile.mkdir();
    return myFile;
  }
}
