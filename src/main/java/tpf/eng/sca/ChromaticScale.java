// code by jph
package tpf.eng.sca;

import java.util.Map;

import sys.GlobalAssert;
import sys.mat.IntRange;
import tpf.eng.Note;
import tpf.eng.Triad;

/** all 12 keys have note associations thus transposing along scale is identical to transpose by pitch */
public class ChromaticScale extends DodecatonicScale {
  public static final IntRange valid_bias = new IntRange(5).getMaxInclusive();

  // other constructors are possible, in order to customize how accidental for outside of diatonic are chosen
  // total 5 choices, so input boolean[5]
  // but regardless: a rigid 12-note scale generally does not satisfy the needs
  /** @param type between -7, -6, ..., 6, 7
   * @param bias between 0, 1, ..., 5. Best choice for J.S.Bach is 4. */
  public ChromaticScale(int type, int bias) {
    super(QuintenZirkel.subMap(type - 1 + bias - 5, size));
    GlobalAssert.of(valid_bias.contains(bias));
  }

  public Note projectNote(Note myNote) {
    return getNote(myNote.getTone().pitch, myNote.getTicks());
  }

  @SuppressWarnings("static-method") // TODO state why not static?
  public final void transposeChords(Map<Integer, Triad> dst, Map<Integer, Triad> src, int delta) {
    src.entrySet().stream() //
        .forEach(myEntry -> dst.put(myEntry.getKey(), myEntry.getValue().transposed(delta)));
  }
}
