// code by jph
package tpf.syn.bld;

import java.util.HashSet;
import java.util.Set;

import tpf.eng.Chord;
import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.sca.KeySignature;
import tpf.syn.InlayBuffer;
import tpf.syn.Torrent;

public class IvoryLineup {
  final KeySignature keySignature;
  // final Attributes myAttributes;
  public InlayBuffer inlayBuffer = new InlayBuffer();

  public IvoryLineup(KeySignature keySignature, Note seed, Chord chord, int ticks) {
    this.keySignature = keySignature;
    // this.myAttributes = myAttributes;
    // this.note_seed = note_seed;
    for (Natur natur : chord.triad.set) {
      Note note = closest(seed, keySignature.chromaticScale().getNote(natur.ordinal(), ticks));
      // System.out.println(myNote);
      Torrent torrent = new Torrent();
      torrent.list.add(note);
      inlayBuffer.add(torrent);
    }
    // System.out.println(myInlayBuffer.upperBoundSize());
  }

  public void feed(Chord chord, int ticks) {
    Set<Torrent> set = new HashSet<>();
    for (Torrent torrent : inlayBuffer) {
      Note seed = torrent.last();
      for (Natur natur : chord.triad.set) {
        Note note = closest(seed, keySignature.chromaticScale().getNote(natur.ordinal(), ticks));
        int delta = Math.abs(seed.getTone().ivory().ivory() - note.getTone().ivory().ivory());
        if (delta <= 1) {
          Torrent clone = torrent.cloneTorrent();
          clone.list.add(note);
          set.add(clone);
        }
      }
    }
    inlayBuffer.addAll(set);
    inlayBuffer.flushed();
  }

  static Note closest(Note seed, Note note) {
    note.setTone(note.getTone().transposeByOctaves(-Math.floorDiv(note.getTone().ivory().ivory() - seed.getTone().ivory().ivory() + 3, 7)));
    return note;
  }
}
