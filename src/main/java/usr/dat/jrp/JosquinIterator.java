// code by jph
package usr.dat.jrp;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import ch.alpine.tensor.ext.PathName;

/** uses krn files in the directory: index/ */
public class JosquinIterator {
  private static final File src = new File(JosquinProject.root, "index");

  public static void browseAll(Consumer<File> myConsumer) {
    if (!src.exists())
      throw new RuntimeException("missing folder: " + src);
    for (File cmp : src.listFiles()) // all composers
      if (cmp.isDirectory()) {
        File myDirectory = new File(cmp, "kern");
        if (myDirectory.exists())
          for (File myFile : myDirectory.listFiles()) {
            PathName myFilename = PathName.of(myFile.toPath());
            if (myFilename.hasExtension("krn"))
              myConsumer.accept(myFile);
          }
        else {
          // only .git is skipped
          // System.out.println("problem: " + myDirectory);
        }
      }
  }

  /** @param myFile,
   * for instance Ano1001a-Missa_Bergerette_savoysienne-Kyrie-Jena_32.krn is mapped to Ano1001a
   * @return */
  public static String getId(File myFile) {
    PathName myFilename = PathName.of(myFile.toPath());
    String name = myFilename.title();
    int end = name.indexOf('-');
    return name.substring(0, end < 0 ? name.length() : end);
  }

  /** builds a set of scores in git repo, then prints files that are in json but not in git */
  public static void showMissing() {
    Set<String> myGitSet = new HashSet<>();
    browseAll(myFile -> {
      // System.out.println(f);
      // f.delete();
      // try {
      // f.createNewFile();
      // } catch (Exception e) {
      // e.printStackTrace();
      // }
      myGitSet.add(getId(myFile));
    });
    // ---
    Set<String> myJsonSet = JsonIterator.getJsonId8();
    List<String> myList = myJsonSet.stream() //
        .filter(myString -> !myGitSet.contains(myString)) //
        .collect(Collectors.toList());
    // ---
    for (String myString : myList)
      System.out.println(myString);
  }

  public static void main(String[] args) {
    showMissing();
  }
}
