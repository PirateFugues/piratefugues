// code by jph
package tpf.utl.fac;

import java.util.ArrayList;
import java.util.List;

import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.PitchFlow;
import tpf.eng.mus.Relation;
import tpf.eng.sca.ChromaticScale;
import tpf.syn.Torrent;

public class PitchDeltaEncoder {
  public static int encodeJump(Note myPrev, Note myNote) {
    int delta = myPrev.getTone().pitch - myNote.getTone().pitch;
    PitchFlow myPitchFlow = PitchFlow.delta2Flow.get(delta);
    if (myPitchFlow == null) {
      new RuntimeException("delta is not encoded").printStackTrace();
      return 0;
    }
    return myPitchFlow.ordinal();
  }

  public static List<Relation> relative(int pitch, List<Note> myList) {
    List<Relation> myReturn = new ArrayList<>();
    Note myPrev = myList.get(0);
    for (Note myNext : myList.subList(1, myList.size())) {
      final int myInt1 = myNext.getTone().pitch - myPrev.getTone().pitch;
      myReturn.add(Relation.jump( //
          Natur.mod12(pitch), myInt1));
      pitch += myInt1;
      myPrev = myNext;
    }
    return myReturn;
  }

  public static Torrent relative(List<Relation> myList, ChromaticScale myChromaticScale) {
    Torrent myTorrent = new Torrent();
    Relation myHead = myList.get(0);
    int pitch_abs = myHead.pitchAnte();
    myTorrent.list.add(myChromaticScale.getNote(pitch_abs, 1));
    for (Relation myRelation : myList) {
      pitch_abs += myRelation.integer1;
      myTorrent.list.add(myChromaticScale.getNote(pitch_abs, 1));
    }
    return myTorrent;
  }
}
