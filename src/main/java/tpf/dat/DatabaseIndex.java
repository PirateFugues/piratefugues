// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.tensor.ext.PathName;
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
      Set<PathName> set = new LinkedHashSet<>();
      {
        List<String> lines = ManagerOp.lines(index.toPath());
        // ---
        for (String string : lines) {
          File file = new File(base, string);
          if (file.isDirectory())
            set.add(PathName.of(file.toPath()));
        }
        set.addAll(listFolders(base));
      }
      for (PathName filename : set) {
        enterFolder(filename.path().toFile());
        visitFolder(filename.path().toFile());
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
      List<String> lines = ManagerOp.lines(index.toPath());
      Set<PathName> set = new LinkedHashSet<>();
      for (String row : lines) {
        String[] mySplit = row.split("=");
        final String string = mySplit[0].trim();
        final String description = 1 < mySplit.length ? mySplit[1].trim() : null; // TODO TPF probably "" better than null
        File myFile = new File(directory, string);
        if (myFile.isDirectory()) {
          PathName filename = PathName.of(myFile.toPath());
          if (set.add(filename))
            invokeMusedata(directory.getName() + "_" + filename.title(), myFile, description);
        }
      }
      for (PathName filename : listFolders(directory))
        if (!set.contains(filename))
          invokeMusedata(directory.getName() + "_" + filename.title(), filename.path().toFile(), null);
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

  public static List<PathName> listFolders(File directory) {
    return Stream.of(directory.listFiles()) //
        .filter(File::isDirectory) //
        // .filter(Predicate.not(File::isHidden))
        .filter(f -> !f.getName().startsWith(".")) //
        .sorted() //
        .map(File::toPath) //
        .map(PathName::of) //
        .collect(Collectors.toList());
  }
}
