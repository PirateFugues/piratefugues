// code by jph
package tpf.eng.sca;

import java.util.List;
import java.util.stream.Collectors;

import eng.Figure;
import eng.FiguredBass;
import eng.KeySignature;
import eng.Note;
import eng.Suffix;
import eng.Tone;

public class FiguredTones {
  public final KeySignature keySignature;
  public final Note note;

  public FiguredTones(KeySignature keySignature, Tone tone) {
    this.keySignature = keySignature;
    note = keySignature.diatonicScale().getNoteFromIvory(tone.ivory().ivory(), 1); // project tone to note in diatonic scale
  }

  /** @param myTone
   * @param myFiguredBass usually completed bass
   * @return list of tones. myTone is member if myFiguredBass contains 1 */
  public List<Tone> getTones(FiguredBass myFiguredBass) {
    return myFiguredBass.figures().stream() //
        .map(this::getTone) //
        .collect(Collectors.toList());
  }

  public Tone getTone(Figure myFigure) {
    Note myMove = null;
    myMove = keySignature.diatonicScale().transpose(note, myFigure.delta_diatonic()); // apply diatonic shift
    Tone myTone = Tone.from(myMove.getTone().ivory().ivory(), myMove.getTone().alter + myFigure.suffix.delta());
    return myTone;
  }

  public String getConventionalString(Figure myFigure) {
    final Tone myTone = getTone(myFigure);
    if (myFigure.number == 3)
      return keySignature.diatonicScale().containsTone(myTone) ? myFigure.toString() : myTone.getAccidentalAbsolute();
    // ---
    if (keySignature.diatonicScale().containsTone(myTone))
      return myFigure.toString();
    // ---
    return myFigure.number + myTone.getAccidentalAbsolute();
    // if (myFigure.equals(new Figure(6,Suffix.INCR)))
    // return "6̶";
    // return myFigure.toString();
  }

  private static final String[] lilypondFigureAbsoluteAccidentals = { "--", "-", "!", "+", "++" };

  public String getLilypondString(Figure myFigure) {
    final Tone myTone = getTone(myFigure);
    if (myFigure.number == 3)
      return keySignature.diatonicScale().containsTone(myTone) ? myFigure.toString() : "_" + lilypondFigureAbsoluteAccidentals[myTone.alter + 2];
    // ---
    if (keySignature.diatonicScale().containsTone(myTone))
      return myFigure.toString();
    // ---
    if (myFigure.equals(new Figure(4, Suffix.INCR)) || myFigure.equals(new Figure(6, Suffix.INCR)))
      return myFigure.number + "\\\\";
    // ---
    return myFigure.number + lilypondFigureAbsoluteAccidentals[myTone.alter + 2];
  }
}
