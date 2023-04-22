// code by jph
package tpf.utl.fac;

import tpf.eng.IvoryFlow;
import tpf.eng.Note;

public class IvoryDeltaEncoder {
  public static int encodeJump(Note prev, Note note) {
    int delta = encodeJumpExact(prev, note); // myPrev.myIvory.ivory - myNote.myIvory.ivory;
    IvoryFlow myIvoryFlow = IvoryFlow.delta2Flow.get(delta);
    if (myIvoryFlow == null) {
      new RuntimeException("delta is not encoded").printStackTrace();
      return 0;
    }
    return myIvoryFlow.ordinal();
  }

  public static int encodeJumpExact(Note prev, Note note) {
    return prev.getTone().ivory().ivory() - note.getTone().ivory().ivory();
  }
}
