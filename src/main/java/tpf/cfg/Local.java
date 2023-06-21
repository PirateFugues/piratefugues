package tpf.cfg;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.tensor.ext.DeleteDirectory;
import tpf.Manager;

@ReflectionMarker
public class Local {
  public static final Local GLOBAL = LocalStatic.resourceLocator().tryLoad(new Local());
  // ---
  public final ScoreDirectory database = new ScoreDirectory();
  public final ScoreDirectory scores = new ScoreDirectory();
  // ---
  public File git;
  public File lilypond;
  public File pianoteq;
  public File lame;

  public boolean isValid() {
    return database.isValid() //
        && scores.isValid(); //
  }

  public List<File> getDataRoots() {
    return Arrays.asList(database.directory, scores.directory);
  }

  public Manager getUserManager(String string) {
    return new Manager(new File(LocalStatic.getBranch("properties"), string + ".properties"));
  }

  public Manager getUserManager(Class<?> cls) {
    return new Manager(LocalStatic.getBranch("properties"), cls);
  }

  public File getExportBranch(String string) {
    File file = new File(LocalStatic.getBranch("export"), string);
    file.mkdir();
    return file;
  }

  public File getProcessFile(Class<?> cls) {
    String myString = String.format("%08x_%s.all", System.nanoTime(), cls.getCanonicalName());
    File myFile = new File(LocalStatic.getBranch("process"), myString);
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

  private static File dumpOfMax(Class<?> cls, final int max) {
    File myFile = new File(LocalStatic.getBranch("dump"), cls.getSimpleName());
    try {
      System.out.println("deleted " + DeleteDirectory.of(myFile, 1, max).fileCount());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    myFile.mkdir();
    return myFile;
  }

  public static boolean check() {
    if (!GLOBAL.isValid())
      DialogFieldsEditor.show(null, GLOBAL, null, true, LocalStatic.resourceLocator()::trySave);
    return GLOBAL.isValid();
  }
}
