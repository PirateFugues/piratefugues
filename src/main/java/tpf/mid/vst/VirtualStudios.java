// code by jph
package tpf.mid.vst;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

public enum VirtualStudios {
  ;
  private static final List<VirtualStudio> LIST = new LinkedList<>();
  static {
    // first element is considered "default"
    LIST.add(PianoteqPreset.getInstance());
    LIST.add(new DefaultPiano("Ivory II Grand Piano", "ivory"));
    LIST.add(new KontaktStudio());
    LIST.add(new ReasonStudio());
    // ---
    List<File> list = Arrays.asList(new File("get", "hauptwerk").listFiles());
    Collections.sort(list);
    for (File file : list)
      if (file.isDirectory() && !file.getName().endsWith("_"))
        try {
          LIST.add(HauptwerkOrgan.fromDirectory(file));
        } catch (Exception exception) {
          System.out.println("not valid: " + file);
        }
  }

  public static VirtualStudio getDefault() {
    return LIST.get(0);
  }

  public static List<VirtualStudio> allValues() {
    return Collections.unmodifiableList(LIST);
  }

  /** @param string
   * @return default instrument if not found, never null */
  public static Optional<VirtualStudio> fromString(String string) {
    return LIST.stream() //
        .filter(virtualStudio -> virtualStudio.toString().equalsIgnoreCase(string)) //
        .findAny();
  }
}
