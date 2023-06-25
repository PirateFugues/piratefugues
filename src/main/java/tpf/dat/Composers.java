// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import tpf.cfg.Local;

public enum Composers {
  ;
  private static final Map<File, Composer> MAP = new LinkedHashMap<>();
  static {
    new DatabaseIndex(Local.GLOBAL.getDataRoots()) {
      @Override
      public void enterFolder(File directory) {
        MAP.put(directory, new Composer(directory));
      }
    };
  }

  /** @param musedata
   * @return composer of myMusedata or null, if composer is not among the enumeration */
  public static Composer of(Musedata musedata) {
    return MAP.get(musedata.directory.getParentFile());
  }

  /** unmodifiable */
  public static Collection<Composer> allValues() {
    return Collections.unmodifiableCollection(MAP.values());
  }

  public static Composer fromString(String string) {
    for (Composer composer : allValues())
      if (composer.toString().equals(string))
        return composer;
    return null;
  }
}
