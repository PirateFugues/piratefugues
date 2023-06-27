// code by jph
package tpf.enc;

import java.io.File;
import java.util.EnumSet;
import java.util.Set;

import eng.scr.Score;

/** class is accessed via {@link Encoding} */
public abstract class AbstractFormat {
  /** @param file is complete filename
   * @return
   * @throws Exception */
  protected Score get(File file) throws Exception {
    throw new RuntimeException("import from " + getClass().getName() + " is not implemented");
  }

  /** @param file is complete filename
   * @param score
   * @throws Exception */
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    throw new RuntimeException("export to " + getClass().getName() + " is not implemented");
  }

  public boolean extraAcceptCondition(File root, String string) {
    return true;
  }

  /** hint for user interface whether to display ExportOptionsDialog
   * 
   * @return true if getExportParams() is non-empty */
  protected final boolean useExportOptionsHint() {
    return !getExportParams().isEmpty();
  }

  protected Set<ExportParam> getExportParams() {
    return EnumSet.noneOf(ExportParam.class);
  }
}
