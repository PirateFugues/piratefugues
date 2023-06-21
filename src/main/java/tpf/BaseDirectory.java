// code by jph
package tpf;

import java.io.File;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.DeleteDirectory;

@ReflectionMarker
public class BaseDirectory {
  public File directory;

  public File getBranch(String string) {
    File file = new File(directory, string);
    file.mkdir();
    return file;
  }

  public File getExportBranch(String string) {
    File file = new File(getBranch("export"), string);
    file.mkdir();
    return file;
  }

  public Manager getUserManager(String string) {
    return new Manager(new File(getBranch("properties"), string + ".properties"));
  }

  public Manager getUserManager(Class<?> cls) {
    return new Manager(getBranch("properties"), cls);
  }

  public File getProcessFile(Class<?> cls) {
    String myString = String.format("%08x_%s.all", System.nanoTime(), cls.getCanonicalName());
    File myFile = new File(getBranch("process"), myString);
    myFile.deleteOnExit();
    return myFile;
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
    File myFile = new File(getBranch("dump"), cls.getSimpleName());
    try {
      System.out.println("deleted " + DeleteDirectory.of(myFile, 1, max).fileCount());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    myFile.mkdir();
    return myFile;
  }
}
