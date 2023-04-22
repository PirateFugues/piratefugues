// code by jph
package tpf.eng.sca;

import tpf.eng.Note;
import tpf.eng.dia.Hepta;
import tpf.syn.Torrent;

/** A heptatonic scale is a musical scale that has seven pitches per octave.
 * 
 * @see https://en.wikipedia.org/wiki/Heptatonic_scale */
public class HeptatonicScale extends Scale {
  private final Hepta myHepta; // access is probably not necessary

  public HeptatonicScale(Hepta myHepta) {
    super(myHepta.getNaturMap());
    this.myHepta = myHepta;
  }

  /** each ivory can be associated to a unique {@link Note},
   * due to the construction with the {@link QuintenZirkel}.
   * 
   * @param ivory
   * @param ticks
   * @return */
  public Note getNoteFromIvory(int ivory, int ticks) {
    return new Note(myHepta.getTone(ivory), ticks);
  }

  /** neutralizes accidentals with respect to scale
   * 
   * @param myNote
   * @return */
  public Note projectNote(Note myNote) {
    return getNoteFromIvory(myNote.getTone().ivory().ivory(), myNote.getTicks());
  }

  public Torrent projectTorrent(Torrent myTorrent) {
    Torrent myReturn = new Torrent(myTorrent.attributes);
    myTorrent.list.stream() //
        .map(this::projectNote) //
        .forEach(myReturn.list::add); // since return.list is already instantiated
    return myReturn;
  }
}
