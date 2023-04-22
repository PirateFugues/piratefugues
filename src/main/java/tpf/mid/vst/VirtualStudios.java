// code by jph
package tpf.mid.vst;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class VirtualStudios {
  private static final List<VirtualStudio> list = new LinkedList<>();
  static {
    // first element is considered "default"
    list.add(PianoteqPreset.getInstance());
    list.add(new DefaultPiano("Ivory II Grand Piano", "ivory"));
    list.add(new KontaktStudio());
    list.add(new ReasonStudio());
    // ---
    List<File> myList = Arrays.asList(new File("get", "hauptwerk").listFiles());
    Collections.sort(myList);
    for (File file : myList)
      if (file.isDirectory() && !file.getName().endsWith("_"))
        try {
          list.add(HauptwerkOrgan.fromDirectory(file));
        } catch (Exception myException) {
          System.out.println("not valid: " + file);
        }
  }

  public static VirtualStudio getDefault() {
    return list.get(0);
  }

  public static List<VirtualStudio> values() {
    return Collections.unmodifiableList(list);
  }

  /** @param string
   * @return default instrument if not found, never null */
  public static VirtualStudio valueOf(String string) {
    return list.stream() //
        .filter(virtualStudio -> virtualStudio.toString().equalsIgnoreCase(string)) //
        .findAny().orElse(getDefault());
  }
}
