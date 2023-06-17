// code by jph
package tpf.eng.mus;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.swing.ImageIcon;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Ceiling;
import eng.HeptatonicScale;
import eng.Melody;
import eng.Note;
import eng.Stem;
import sys.col.ImageConvert;
import sys.gui.ComponentFactory;
import sys.mat.IntRange;

/** VERZIERUNGEN - Anmerkungen zu Ornamenten in der Klaviermusik by J. Gedan,
 * March 2006, www.pian-e-forte.de
 * some documentation from Wikipedia */
public enum Ornament {
  Prall(null, new int[] { 1, 0 }, null), //
  Mordent(new int[] { 0, -1, 0 }), //
  // MordentUp(new int[] { 0, 1, 0 }), //
  PrallMordent(new int[] { 1, 0 }, new int[] { 1, 0 }, new int[] { -1, 0 }), //
  Turn(new int[] { 1, 0, -1, 0 }), //
  ReverseTurn(new int[] { -1, 0, 1, 0 }), //
  UpPrall(new int[] { -1, 0, 1, 0 }, new int[] { 1, 0 }, null), //
  DownPrall(new int[] { 1, 0, -1, 0 }, new int[] { 1, 0 }, null), //
  UpMordent(new int[] { -1, 0 }, new int[] { 1, 0 }, new int[] { -1, 0 }), //
  DownMordent(new int[] { 1, 0, -1, 0 }, new int[] { 1, 0 }, new int[] { -1, 0 }), //
  /** Acciaccatura an unmeasured grace note indicated by a slurred note with a slashed stem.
   * The Duration of an Acciaccatura is half as long as Note with ticks==1 */
  DownAcciaccatura(new int[] { 1, 0 }), //
  UpAcciaccatura(new int[] { -1, 0 }), //
  /** Appoggiatura takes a fixed fraction of the main note, but should be composed explicitly in score */
  /** Trill goes ad infty */
  DownTrill(null, new int[] { 1, 0 }, null), //
  UpTrill(null, new int[] { 0, 1 }, null), //
  /** Accent indicates that the marked note should have an emphasized beginning
   * and then taper off rather quickly.
   * This mark is correctly known by classically trained musicians as marcato,
   * though it is usually simply referred to as an accent.
   * In jazz articulation, it is stated as "dah". */
  Accent(new int[] { 0 }, 1 / 6.), // >
  /** Marcato (Italian for "hammered", marked) is generally accepted to be
   * as loud as an accent mark and as short as a staccato.
   * Marcato is a musical instruction indicating a note, chord, or passage
   * is to be played louder or more forcefully than surrounding music.
   * This is essentially an intensified version of the regular Accent.
   * Marcato asks for a greater dynamic accent.
   * Like the regular Accent, however, it is often interpreted to suggest a sharp
   * attack tapering to the original dynamic.
   * In jazz big-band scores the marcato symbol usually indicates a note
   * is to be shortened to approximately 2/3 its normal duration,
   * and given a moderate accent.
   * In jazz articulation, it is stated as "daht". */
  Marcato(new int[] { 0 }, 1 / 3.), // ^
  Fermata(new int[] { 0 }), //
  ;

  // ---
  private final int[] head;
  private final int[] loop; // loops at least once
  private final int[] tail;
  /** for menu */
  public final ImageIcon imageIconHi;
  /** graphics when stems point upwards */
  private final BufferedImage lightIconHi;
  /** graphics when stems point downwards: marcato and fermata */
  private final BufferedImage lightIconLo;
  public final double velocity_delta;

  private Ornament(int[] tail) {
    this(tail, 0);
  }

  private Ornament(int[] tail, double incr) {
    this(null, null, tail, incr);
  }

  private Ornament(int[] head, int[] loop, int[] tail) {
    this(head, loop, tail, 0);
  }

  private Ornament(int[] head, int[] loop, int[] tail, double incr) {
    this.head = head == null ? new int[0] : head;
    this.loop = loop == null ? new int[0] : loop;
    this.tail = tail == null ? new int[0] : tail;
    velocity_delta = incr;
    imageIconHi = new ImageIcon(ComponentFactory.getIconFile("ornament_hi" + File.separator + "icon." + name() + ".png").toString());
    File file = ComponentFactory.getIconFile("ornament_lo" + File.separator + "icon." + name() + ".png");
    ImageIcon myImageIconLo = file.exists() //
        ? new ImageIcon(file.toString())
        : imageIconHi;
    boolean nok = imageIconHi == null || imageIconHi.getIconWidth() < 0;
    lightIconHi = nok ? null : ImageConvert.reduceIntensity(imageIconHi.getImage(), 0.7);
    nok = myImageIconLo == null || myImageIconLo.getIconWidth() < 0;
    lightIconLo = nok ? null : ImageConvert.reduceIntensity(myImageIconLo.getImage(), 0.7);
  }

  private int maxLoopCount() {
    return equals(Prall) ? 3 : -1;
  }

  private int minLength() {
    return head.length + loop.length + tail.length;
  }

  public Ornament loop(int delta) {
    Ornament[] ornaments = Ornament.values();
    return ornaments[Math.floorMod(ordinal() + delta, ornaments.length)];
  }

  public int getUnit(int factor, Score score) {
    return Ceiling.intValueExact(getAtom(score).multiply(RealScalar.of(score.quarter * 4 * factor)));
  }

  public boolean isAcciaccatura() {
    return equals(DownAcciaccatura) || equals(UpAcciaccatura);
  }

  private Scalar getAtom(Score score) {
    switch (this) {
    case DownAcciaccatura:
    case UpAcciaccatura:
      return RealScalar.of(2 * 4 * score.quarter).reciprocal();
    default:
      return score.atom;
    }
  }

  public boolean canConvert(int note_ticks, int unit) {
    return 0 < unit //
        && minLength() * unit <= note_ticks;
  }

  public Melody convert(Note note, int unit, HeptatonicScale heptatonicScale) {
    if (!canConvert(note.getTicks(), unit))
      throw new RuntimeException("note with ticks=" + note.getTicks() + " is too short to install ornament of length=" + minLength() + "*" + unit);
    // ---
    Melody melody = new Melody();
    // install head
    for (int delta : head)
      melody.list.add(heptatonicScale.getNoteFromIvory(note.getTone().ivory().ivory() + delta, unit));
    // install loop
    int ticks = (head.length + tail.length) * unit;
    int loops = maxLoopCount();
    if (0 < loop.length)
      while (ticks + (loop.length * unit) <= note.getTicks()) {
        for (int count : new IntRange(loop.length)) {
          int delta = loop[count];
          melody.list.add(heptatonicScale.getNoteFromIvory(note.getTone().ivory().ivory() + delta, Math.min(note.getTicks() - ticks, unit)));
          ticks += unit;
        }
        --loops;
        if (loops == 0)
          break;
      }
    // install tail
    for (int delta : tail)
      melody.list.add(heptatonicScale.getNoteFromIvory(note.getTone().ivory().ivory() + delta, unit));
    // ---
    int remain = note.getTicks() - ticks;
    if (remain < 0)
      throw new RuntimeException("overshot");
    melody.last().setTicks(melody.last().getTicks() + remain);
    if (melody.ticks() != note.getTicks())
      throw new RuntimeException("myMelody.ticks()=" + melody.ticks() + " != myNote.ticks=" + note.getTicks());
    return melody;
  }

  /** image icons are 32x16 unscaled
   * 
   * @param zoom
   * @return */
  public static Dimension getDimension(int zoom) {
    int height = 10 + zoom * 2;
    return new Dimension(height * 2, height); // 2. == 32 / 16.
  }

  public Image getLightIcon(Stem stem) {
    return stem.equals(Stem.UP) ? lightIconHi : lightIconLo;
  }
}
