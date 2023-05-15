// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import sys.Filename;
import sys.Filenames;
import sys.Manager;

/** class discovers folder structure of scores
 * example use in {@link Musedata} and {@link Composer} */
abstract class DatabaseIndex {
  DatabaseIndex(Collection<File> collection) {
    collection.forEach(this::visitBase);
  }

  private final void visitBase(final File base) {
    System.out.println(base);
    Manager index = new Manager(new File(base, "index.properties"));
    Set<Filename> set = new LinkedHashSet<>();
    for (String string : index.execute) {
      File file = new File(base, string);
      if (file.isDirectory())
        set.add(new Filename(file));
    }
    set.addAll(Filenames.listFolders(base));
    for (Filename filename : set) {
      enterFolder(filename.file());
      visitFolder(filename.file());
    }
  }

  void enterFolder(File directory) {
    // empty by design, override if necessary
  }

  private final void visitFolder(final File directory) {
    Manager index = new Manager(new File(directory, "index.properties"));
    Set<Filename> set = new LinkedHashSet<>();
    for (String row : index.execute) {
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
    for (Filename filename : Filenames.listFolders(directory))
      if (!set.contains(filename))
        invokeMusedata(directory.getName() + "_" + filename.title(), filename.file(), null);
  }

  /** @param string e.g. "Bach_Fugues"
   * @param directory
   * @param description
   * @return */
  void invokeMusedata(String string, File directory, String description) {
    // empty by design, override if necessary
  }
}
