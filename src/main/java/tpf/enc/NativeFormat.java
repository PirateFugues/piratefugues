// code by jph
package tpf.enc;

import java.io.File;

import tpf.ThePirateFugues;
import tpf.eng.mus.Score;

/** {@link ThePirateFugues} native encoding */
class NativeFormat extends AbstractFormat implements DiatonicPrecision {
  @Override
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    new NativeWriter().put(file, score); // ExportOptions have no power here
  }

  @Override
  protected Score get(File file) {
    return new NativeReader().get(file);
  }
}
