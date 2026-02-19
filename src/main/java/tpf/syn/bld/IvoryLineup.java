// code by jph
package tpf.syn.bld;

import java.util.HashSet;
import java.util.Set;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.tri.Chord;
import tpf.syn.InlayBuffer;

public class IvoryLineup {
  final KeySignature keySignature;
  // final Attributes myAttributes;
  public InlayBuffer inlayBuffer = new InlayBuffer();

  public IvoryLineup(KeySignature keySignature, Note seed, Chord chord, int ticks) {
    this.keySignature = keySignature;
    // this.myAttributes = myAttributes;
    // this.note_seed = note_seed;
    for (Natur natur : chord.triad().set()) {
      Note note = closest(seed, new Note(keySignature.dodecatonicScale().getTone(natur.ordinal()), ticks));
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
      for (Natur natur : chord.triad().set()) {
        Note note = closest(seed, new Note(keySignature.dodecatonicScale().getTone(natur.ordinal()), ticks));
        int delta = Math.abs(seed.tone().ivory().ivory() - note.tone().ivory().ivory());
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
    note.setTone(note.tone().transposeByOctaves(-Math.floorDiv(note.tone().ivory().ivory() - seed.tone().ivory().ivory() + 3, 7)));
    return note;
  }
}
