// code by jph
package tpf.utl.fac;

import java.util.ArrayList;
import java.util.List;

import ch.alpine.sonata.DodecatonicScale;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.PitchFlow;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.utl.TpfStatics;
import ch.alpine.tensor.ext.Lists;

public enum PitchDeltaEncoder {
  ;
  public static int encodeJump(Note prev, Note note) {
    int delta = prev.tone().pitch() - note.tone().pitch();
    PitchFlow myPitchFlow = PitchFlow.delta2Flow.get(delta);
    if (myPitchFlow == null) {
      new RuntimeException("delta is not encoded").printStackTrace();
      return 0;
    }
    return myPitchFlow.ordinal();
  }

  public static List<Relation> relative(int pitch, List<Note> list) {
    List<Relation> myReturn = new ArrayList<>();
    Note myPrev = list.get(0);
    for (Note myNext : Lists.rest(list)) {
      final int myInt1 = myNext.tone().pitch() - myPrev.tone().pitch();
      myReturn.add(Relation.jump( //
          TpfStatics.mod12(pitch), myInt1));
      pitch += myInt1;
      myPrev = myNext;
    }
    return myReturn;
  }

  public static Torrent relative(List<Relation> list, DodecatonicScale chromaticScale) {
    Torrent torrent = new Torrent();
    Relation myHead = list.get(0);
    int pitch_abs = myHead.pitchAnte();
    torrent.list.add(new Note(chromaticScale.getTone(pitch_abs), 1));
    for (Relation myRelation : list) {
      pitch_abs += myRelation.integer1;
      torrent.list.add(new Note(chromaticScale.getTone(pitch_abs), 1));
    }
    return torrent;
  }
}
