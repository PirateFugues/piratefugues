// code by jph
package tpf.eng.mod;

import java.util.List;

import ch.alpine.sonata.Clef;
import ch.alpine.sonata.HeptatonicScale;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Melody;
import ch.alpine.sonata.PitchRange;
import sys.dat.Manager;
import sys.mat.IntRange;
import sys.mat.IntegerMath;

public abstract class ClefBoundsModel {
  /** 6 means middle-C in included in TREBLE as well as BASS */
  public static final List<Integer> default_margins = new IntRange(6, 16).toList();
  private int margin_ivory = 8;

  public abstract KeySignature getKeySignature();

  public int getMargin_ivory() {
    return margin_ivory;
  }

  public void setMargin_ivory(int margin_ivory) {
    this.margin_ivory = margin_ivory;
  }

  /** @param clef
   * @return closed interval, i.e. membership is determined by IntRange::contains */
  public PitchRange getPitchRange(Clef clef) {
    HeptatonicScale diatonicScale = getKeySignature().diatonicScale();
    return new PitchRange( //
        diatonicScale.getToneFromIvory(clef.center_ivory.add(-margin_ivory)).pitch(), //
        diatonicScale.getToneFromIvory(clef.center_ivory.add(+margin_ivory)).pitch() + 1 //
    );
  }

  private static final int octave = 12;

  private static IntRange getOctaveShifts(IntRange clefRange, IntRange torrentRange) {
    assert clefRange.nonEmpty();
    assert torrentRange.nonEmpty();
    return new IntRange( //
        IntegerMath.ceilDiv(clefRange.min() - torrentRange.min(), octave), //
        Math.floorDiv(clefRange.max() - torrentRange.max(), octave) + 1);
  }

  /** @param clef
   * @param melody
   * @return closed interval, i.e. elements are accessed via IntRange::toList
   * and multiplied by octave */
  public IntRange octave_delta(Clef clef, Melody melody) {
    return getOctaveShifts(getPitchRange(clef), melody.getPitchRange());
  }

  public void init(Manager manager) {
    margin_ivory = manager.getInteger(ClefBoundsModel.class.getSimpleName() + ".margin_ivory", margin_ivory);
  }

  public void manifest(Manager manager) {
    manager.setProperty(ClefBoundsModel.class.getSimpleName() + ".margin_ivory", margin_ivory);
  }
}
