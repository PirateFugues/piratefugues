// code by jph
package tpf.cfg;

import java.io.File;

import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.io.DeleteDirectory;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.tensor.ext.HomeDirectory;
import sys.dat.Manager;
import tpf.ThePirateFugues;

public enum LocalStatic {
  ;
  private static enum LazyHolder {
    INSTANCE;

    public final File userdocs = HomeDirectory.Documents.resolve(ThePirateFugues.class.getSimpleName()).toFile();
    public final ResourceLocator resourceLocator = new ResourceLocator(new File(userdocs, "properties").toPath());
    public final ResourceLocator resource_windowBounds = resourceLocator.sub(WindowBounds.class.getSimpleName());
    public final ResourceLocator resource_properties = resourceLocator.sub("properties"); // TODO !? prop/prop !?

    private LazyHolder() {
      userdocs.mkdir();
    }
  }

  public static File getBranch(String string) {
    File file = new File(LazyHolder.INSTANCE.userdocs, string);
    file.mkdir();
    return file;
  }

  public static ResourceLocator resourceLocator() {
    return LazyHolder.INSTANCE.resourceLocator;
  }

  public static ResourceLocator resource_windowBounds() {
    return LazyHolder.INSTANCE.resource_windowBounds;
  }

  public static ResourceLocator resource_properties() {
    return LazyHolder.INSTANCE.resource_properties;
  }

  public static Manager getUserManager(String string) {
    return new Manager(LazyHolder.INSTANCE.resource_properties.properties(string));
  }

  public static Manager getUserManager(Class<?> cls) {
    return new Manager(LazyHolder.INSTANCE.resource_properties.properties(cls));
  }

  public static File getExportBranch(String string) {
    File file = new File(getBranch("export"), string);
    file.mkdir();
    return file;
  }

  public static File getProcessFile(Class<?> cls) {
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
  public static File dumpOf(Class<?> cls) {
    return dumpOfMax(cls, dumpOf_normal);
  }

  public static File massiveDumpOf(Class<?> cls) {
    return dumpOfMax(cls, dumpOf_massive);
  }

  private static File dumpOfMax(Class<?> cls, final int max) {
    File myFile = new File(getBranch("dump"), cls.getSimpleName());
    try {
      System.out.println("deleted " + DeleteDirectory.of(myFile.toPath(), 1, max).fileCount());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    myFile.mkdir();
    return myFile;
  }

  public static String getCredits() {
    return "code by jph, artwork and sound by mm";
  }

  public static String getYears() {
    return "2003, 2013, 2023";
  }

  public static String getLink() {
    // TODO TPF
    return "http://djtascha.de/the-pirate-fugues/";
  }
}
