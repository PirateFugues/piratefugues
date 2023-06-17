// code by jph
package tpf.dat;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sys.Filename;
import sys.Filenames;
import tpf.Local;
import tpf.LocalItem;
import tpf.Manager;

/** a canon is a collection of {@link Musedata} */
public class Canon {
  private static File root = Local.getInstance().getBranch(LocalItem.USER, "canons");
  private static final Pattern prefixPattern = Pattern.compile("[A-Z][a-z]+");

  public static List<Canon> values() {
    List<Canon> list = new ArrayList<>();
    for (Filename filename : Filenames.listFiles(root, Arrays.asList("properties"))) {
      Canon canon = new Canon(filename.title());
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
  public SortedSet<Musedata> musedataSet = new TreeSet<>();
  public boolean isSynthetic = false;

  public Canon(String string) {
    this.string = string;
    manager = new Manager(getFile(string));
    List<String> list = manager.getListString("Musedata.Set", "", ",");
    isSynthetic = manager.getBoolean("isSynthetic", isSynthetic);
    musedataSet.addAll(Musedata.valuesOf(list));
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
    Matcher myMatcher = prefixPattern.matcher(string);
    return myMatcher.find() ? myMatcher.group() : "";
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
