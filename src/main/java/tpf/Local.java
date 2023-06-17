// code by jph
package tpf;

import java.io.File;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javax.swing.JOptionPane;

import ch.alpine.tensor.ext.DeleteDirectory;

/** The class provides absolute directory locations for important folders such as packet and parameter storage. */
public class Local {
  static final File properties = new File( //
      LocalStatics.user_home_documents_tpf(), //
      Local.class.getSimpleName() + ".properties");
  // ---
  private static Local instance = null;

  public static Local getInstance() {
    if (instance == null)
      instance = new Local();
    instance.check();
    return instance;
  }

  // ---
  private final Manager manager = new Manager(properties);

  private Local() {
    try {
      setItem(LocalItem.Database, new File("..", "database").getCanonicalFile().toString());
      setItem(LocalItem.USER, LocalStatics.user_home_documents_tpf().getCanonicalFile().toString());
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  void setItem(LocalItem localItem, String string) {
    System.out.println(localItem + "=" + string);
    manager.setProperty(localItem.toString(), string);
  }

  public File getFile(LocalItem localItem) {
    return new File(manager.getString(localItem.toString(), localItem.getDefault()));
  }

  /** @param localItem
   * @param string
   * @return directory */
  public File getBranch(LocalItem localItem, String string) {
    File myFile = new File(getFile(localItem), string);
    myFile.mkdir();
    return myFile;
  }

  public File getExportBranch(String string) {
    File myFile = new File(getBranch(LocalItem.Transient, "export"), string);
    myFile.mkdir();
    return myFile;
  }
  // public <T> T load(T object) {
  // ObjectProperties.load(object, properties);
  // return ObjectProperties.wrap(object).tryLoad(file(object));
  // }

  public Manager getUserManager(String string) {
    return new Manager(new File(getBranch(LocalItem.USER, "properties"), string + ".properties"));
  }

  public Manager getUserManager(Class<?> cls) {
    return new Manager(getBranch(LocalItem.USER, "properties"), cls);
  }

  public File getProcessFile(Class<?> cls) {
    String myString = String.format("%08x_%s.all", System.nanoTime(), cls.getCanonicalName());
    File myFile = new File(getBranch(LocalItem.Transient, "process"), myString);
    myFile.deleteOnExit();
    return myFile;
  }

  public List<File> getDataRoots() {
    return Arrays.asList( //
        getFile(LocalItem.Database), //
        getFile(LocalItem.Scores) //
    );
  }

  public boolean isAccepted() {
    boolean myBoolean = true;
    for (LocalItem myLocalItem : LocalItem.configurable)
      if (myLocalItem.isRequired())
        myBoolean &= myLocalItem.getFileFilter().accept(getFile(myLocalItem));
    return myBoolean;
  }

  public boolean isConsistent() {
    boolean myBoolean = true;
    for (LocalItem myLocalItem : LocalItem.configurable)
      myBoolean &= myLocalItem.getFileFilter().accept(getFile(myLocalItem));
    return myBoolean;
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
    File myFile = new File(getBranch(LocalItem.Transient, "dump"), cls.getSimpleName());
    try {
      System.out.println("deleted " + DeleteDirectory.of(myFile, 1, max).fileCount());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    myFile.mkdir();
    return myFile;
  }

  public void manifest() {
    Set<LocalItem> set = EnumSet.allOf(LocalItem.class);
    set.removeAll(LocalItem.configurable);
    for (LocalItem localItem : set)
      manager.remove(localItem.toString());
    manager.manifest();
  }

  private void check() {
    if (!isAccepted()) {
      new LocalizationDialog(this).showBlocking();
      if (isAccepted())
        JOptionPane.showMessageDialog(null, //
            "Please restart and enjoy\n\u3000" + ThePirateFugues.class.getSimpleName(), //
            "Success!", JOptionPane.INFORMATION_MESSAGE);
      else
        JOptionPane.showMessageDialog(null, //
            "Configuration error.", //
            "Failure", JOptionPane.ERROR_MESSAGE);
      System.exit(0);
    }
  }

  public static void main(String[] args) {
    new LocalizationDialog(getInstance()).showBlocking();
    // System.out.println(String.format("%08x", System.nanoTime()));
    // System.out.println(getInstance().getProcessFile(Local.class));
    // Properties myProperties = System.getProperties();
    // myProperties.list(System.out);
    // Musedata.official().forEach(System.out::println);
  }
}
