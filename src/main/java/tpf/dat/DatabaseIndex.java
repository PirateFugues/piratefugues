// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import sys.Filename;
import sys.dat.ManagerOp;

/** class discovers folder structure of scores
 * example use in {@link Musedata} and {@link Composer} */
abstract class DatabaseIndex {
  public DatabaseIndex(Collection<File> collection) {
    collection.forEach(this::visitBase);
  }

  private final void visitBase(final File base) {
    // System.out.println(base);
    File index = new File(base, "index.properties");
    try {
      Set<Filename> set = new LinkedHashSet<>();
      {
        List<String> lines = ManagerOp.lines(index);
        // ---
        for (String string : lines) {
          File file = new File(base, string);
          if (file.isDirectory())
            set.add(new Filename(file));
        }
        set.addAll(listFolders(base));
      }
      for (Filename filename : set) {
        enterFolder(filename.file());
        visitFolder(filename.file());
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  void enterFolder(File directory) {
    // empty by design, override if necessary
  }

  private final void visitFolder(final File directory) {
    // System.out.println("HERE B");
    File index = new File(directory, "index.properties");
    try {
      List<String> lines = ManagerOp.lines(index);
      Set<Filename> set = new LinkedHashSet<>();
      for (String row : lines) {
        String[] mySplit = row.split("=");
        final String string = mySplit[0].trim();
        final String description = 1 < mySplit.length ? mySplit[1].trim() : null; // TODO TPF probably "" better than null
        File myFile = new File(directory, string);
        if (myFile.isDirectory()) {
          Filename filename = new Filename(myFile);
          if (set.add(filename))
            invokeMusedata(directory.getName() + "_" + filename.title(), myFile, description);
        }
      }
      for (Filename filename : listFolders(directory))
        if (!set.contains(filename))
          invokeMusedata(directory.getName() + "_" + filename.title(), filename.file(), null);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  /** @param string e.g. "Bach_Fugues"
   * @param directory
   * @param description
   * @return */
  void invokeMusedata(String string, File directory, String description) {
    // empty by design, override if necessary
  }

  public static List<Filename> listFolders(File directory) {
    return Stream.of(directory.listFiles()) //
        .filter(File::isDirectory) //
        // .filter(Predicate.not(File::isHidden))
        .filter(f -> !f.getName().startsWith(".")) //
        .map(Filename::new) //
        .sorted() //
        .collect(Collectors.toList());
  }
}
