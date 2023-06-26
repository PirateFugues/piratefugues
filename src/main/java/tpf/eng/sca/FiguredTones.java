// code by jph
package tpf.eng.sca;

import java.util.List;
import java.util.stream.Collectors;

import eng.Figure;
import eng.FiguredBass;
import eng.KeySignature;
import eng.Note;
import eng.ScaleTranspose;
import eng.Suffix;
import eng.Tone;

public class FiguredTones {
  public final KeySignature keySignature;
  public final Note note;

  public FiguredTones(KeySignature keySignature, Tone tone) {
    this.keySignature = keySignature;
    note = keySignature.diatonicScale().getNoteFromIvory(tone.ivory(), 1); // project tone to note in diatonic scale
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
    ScaleTranspose scaleTranspose = new ScaleTranspose(keySignature.diatonicScale());
    myMove = scaleTranspose.transpose(note, myFigure.delta_diatonic()); // apply diatonic shift
    Tone myTone = Tone.from(myMove.tone().ivory().ivory(), myMove.tone().diatoneAlter().alter().delta() + myFigure.suffix.delta());
    return myTone;
  }

  public String getConventionalString(Figure myFigure) {
    final Tone myTone = getTone(myFigure);
    if (myFigure.number == 3)
      return keySignature.diatonicScale().containsExact(myTone.diatoneAlter()) ? myFigure.toString() : myTone.diatoneAlter().alter().getAccidentalAbsolute();
    // ---
    if (keySignature.diatonicScale().containsExact(myTone.diatoneAlter()))
      return myFigure.toString();
    // ---
    return myFigure.number + myTone.diatoneAlter().alter().getAccidentalAbsolute();
    // if (myFigure.equals(new Figure(6,Suffix.INCR)))
    // return "6̶";
    // return myFigure.toString();
  }

  private static final String[] lilypondFigureAbsoluteAccidentals = { "--", "-", "!", "+", "++" };

  public String getLilypondString(Figure figure) {
    final Tone myTone = getTone(figure);
    if (figure.number == 3)
      return keySignature.diatonicScale().containsExact(myTone.diatoneAlter()) ? figure.toString()
          : "_" + lilypondFigureAbsoluteAccidentals[myTone.diatoneAlter().alter().delta() + 2];
    // ---
    if (keySignature.diatonicScale().containsExact(myTone.diatoneAlter()))
      return figure.toString();
    // ---
    if (figure.equals(new Figure(4, Suffix.INCR)) || figure.equals(new Figure(6, Suffix.INCR)))
      return figure.number + "\\\\";
    // ---
    return figure.number + lilypondFigureAbsoluteAccidentals[myTone.diatoneAlter().alter().delta() + 2];
  }
}
