// code by jph
package tpf.dat.can;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ch.alpine.tensor.ext.PathName;
import sys.dat.Manager;
import sys.io.FileUtils;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;

/** a canon is a collection of {@link Musedata} */
public class Canon {
  private static File root = LocalStatic.INSTANCE.getBranch("canons");
  private static final Pattern prefixPattern = Pattern.compile("[A-Z][a-z]+");

  public static List<Canon> allValues() {
    List<Canon> list = new ArrayList<>();
    for (Path filename : FileUtils.listFiles(root.toPath(), "properties")) {
      Canon canon = new Canon(PathName.of(filename).title());
      if (canon.musedataSet.isEmpty())
        canon.delete();
      else
        list.add(canon);
    }
    return list;
  }

  public static File getFile(String string) {
    return new File(root, string + ".properties");
  }

  public static Canon load(String string) {
    return new Canon(string);
  }

  public static File delete(String string) {
    File file = getFile(string);
    System.out.println("deleting file " + file);
    file.delete();
    return file;
  }

  // ---
  public final String string;
  private final Manager manager;
  public final SortedSet<Musedata> musedataSet = new TreeSet<>();
  public boolean isSynthetic = false;

  public Canon(String string) {
    this.string = string;
    manager = new Manager(getFile(string).toPath());
    List<String> list = manager.getListString("Musedata.Set", "", ",");
    isSynthetic = manager.getBoolean("isSynthetic", isSynthetic);
    musedataSet.addAll(Musedatas.valuesOf(list));
    if (musedataSet.size() != list.size()) {
      System.out.println("update canon " + string);
      manifest();
    }
  }

  public void manifest() {
    manager.clear();
    manager.setProperty("Musedata.Set", musedataSet.toString());
    manager.setProperty("isSynthetic", "" + isSynthetic);
    manager.manifest();
  }

  public void delete() {
    musedataSet.clear(); // exaggerated
    manifest();
    delete(string);
  }

  public String getPrefix() {
    Matcher matcher = prefixPattern.matcher(string);
    return matcher.find() ? matcher.group() : "";
  }

  @Override
  public boolean equals(Object object) {
    return string.equalsIgnoreCase(((Canon) object).string);
  }

  @Override
  public int hashCode() {
    return string.toLowerCase().hashCode();
  }

  @Override
  public String toString() {
    return isSynthetic ? "[" + string + "]" : string;
  }
}
