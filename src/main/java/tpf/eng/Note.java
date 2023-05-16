// code by jph
package tpf.eng;

import java.io.Serializable;

import ch.alpine.tensor.ext.Integers;
import eng.Tone;
import tpf.eng.sca.Scale;

/** for note constructors see also {@link Scale};
 * 
 * for comparison use {@link NoteComparator} */
public class Note implements Serializable {
  private Tone tone;
  private int ticks; // duration

  public Note(Tone tone, int ticks) {
    this.tone = tone;
    this.ticks = Integers.requirePositive(ticks);
  }

  /** @return myTone.pitch */
  public int pitch() {
    return tone.pitch;
  }

  public final Note cloneTransposeByOctave(int myInt) {
    return new Note(tone.transposeByOctaves(myInt), ticks);
  }

  @Override
  public Note clone() {
    return new Note(tone, ticks);
  }

  @Override
  public String toString() {
    return tone.toString() + " " + ticks;
  }

  @Override
  public boolean equals(Object object) {
    if (object instanceof Note) {
      Note note = (Note) object;
      return tone.equals(note.tone) //
          && ticks == note.ticks;
    }
    return false;
  }

  @Override
  public int hashCode() {
    return tone.hashCode() + ticks; // NONO: Tone::hashCode is nicely scrambled
  }

  public Tone getTone() {
    return tone;
  }

  public void setTone(Tone tone) {
    this.tone = tone;
  }

  public int getTicks() {
    return ticks;
  }

  public void setTicks(int ticks) {
    this.ticks = ticks;
  }
}
