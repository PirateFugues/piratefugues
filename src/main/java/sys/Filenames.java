// code by jph
package sys;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum Filenames {
  ;
  public static List<Filename> listFiles(File directory, Collection<String> collection) {
    return Stream.of(directory.listFiles()) //
        .filter(File::isFile) //
        .map(Filename::new) //
        .filter(filename -> collection.contains(filename.extension())) //
        .sorted() //
        .collect(Collectors.toList());
  }

  public static List<Filename> listFolders(File directory) {
    return Stream.of(directory.listFiles()) //
        .filter(File::isDirectory) //
        .map(Filename::new) //
        .sorted() //
        .collect(Collectors.toList());
  }
}
