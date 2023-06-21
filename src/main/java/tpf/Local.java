package tpf;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.DeleteDirectory;

@ReflectionMarker
public class Local {
  public static final Local GLOBAL = ThePirateFugues.RESOURCE_LOCATOR.tryLoad(new Local());
  // ---
  public File database;
  public File user;
  public File scores;
  public File _transient;
  public File git;
  public File lilypond;
  public File pianoteq;
  public File lame;

  public File getBranch(File localItem, String string) {
    File myFile = new File(localItem, string);
    myFile.mkdir();
    return myFile;
  }

  public File getExportBranch(String string) {
    File myFile = new File(getBranch(_transient, "export"), string);
    myFile.mkdir();
    return myFile;
  }

  public Manager getUserManager(String string) {
    return new Manager(new File(getBranch(user, "properties"), string + ".properties"));
  }

  public Manager getUserManager(Class<?> cls) {
    return new Manager(getBranch(user, "properties"), cls);
  }

  public File getProcessFile(Class<?> cls) {
    String myString = String.format("%08x_%s.all", System.nanoTime(), cls.getCanonicalName());
    File myFile = new File(getBranch(_transient, "process"), myString);
    myFile.deleteOnExit();
    return myFile;
  }

  public List<File> getDataRoots() {
    return Arrays.asList(database, scores);
  }

  // ---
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
    File myFile = new File(getBranch(_transient, "dump"), cls.getSimpleName());
    try {
      System.out.println("deleted " + DeleteDirectory.of(myFile, 1, max).fileCount());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    myFile.mkdir();
    return myFile;
  }
}
