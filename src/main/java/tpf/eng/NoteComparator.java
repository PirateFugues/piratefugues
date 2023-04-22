// code by jph
package tpf.eng;

import java.util.Comparator;

public class NoteComparator {
  /** comparison between notes is only based on pitch and ticks, but not on ivory */
  public static Comparator<Note> pitchBased = new Comparator<Note>() {
    @Override
    public int compare(Note note1, Note note2) {
      int cmp = note1.getTone().pitch - note2.getTone().pitch;
      return cmp == 0 //
          ? note1.getTicks() - note2.getTicks()
          : cmp;
    }
  };
}
