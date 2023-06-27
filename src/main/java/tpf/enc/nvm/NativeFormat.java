// code by jph
package tpf.enc.nvm;

import java.io.File;

import eng.scr.Score;
import tpf.ThePirateFugues;
import tpf.enc.AbstractFormat;
import tpf.enc.DiatonicPrecision;
import tpf.enc.ExportOptions;

/** {@link ThePirateFugues} native encoding */
public class NativeFormat extends AbstractFormat implements DiatonicPrecision {
  @Override
  protected void put(File file, Score score, ExportOptions exportOptions) throws Exception {
    new NativeWriter().put(file, score); // ExportOptions have no power here
  }

  @Override
  protected Score get(File file) {
    return new NativeReader().get(file);
  }
}
