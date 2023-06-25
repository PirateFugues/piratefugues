// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tpf.cfg.Local;

public class Composers {
  
  private final Map<File, Composer> MAP = new LinkedHashMap<>();
  public Composers(List<File> root) {
    new DatabaseIndex(root) {
      @Override
      public void enterFolder(File directory) {
        MAP.put(directory, new Composer(directory));
      }
    };
  }

  /** @param musedata
   * @return composer of myMusedata or null, if composer is not among the enumeration */
  public Composer of(Musedata musedata) {
    return MAP.get(musedata.directory.getParentFile());
  }

  /** unmodifiable */
  public Collection<Composer> allValues() {
    return Collections.unmodifiableCollection(MAP.values());
  }

  public Composer fromString(String string) {
    for (Composer composer : allValues())
      if (composer.toString().equals(string))
        return composer;
    return null;
  }
}
