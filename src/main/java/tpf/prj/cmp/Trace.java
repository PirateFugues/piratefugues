// code by jph
package tpf.prj.cmp;

import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.PitchFlow;
import sys.mat.IntRange;

// FIXME TPF what does this class do?
class Trace {
  final int[] note_ticks;
  final int[] jump_delta;
  final long code; // highest 2 of 8 bytes are 0
  public final int entropy;

  Trace(List<Note> list) {
    final int length = list.size() - 1;
    if (length < 1 || 3 < length)
      throw new RuntimeException("invalid list size " + length);
    ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[8]);
    byteBuffer.position(2);
    Set<Integer> myTicks = new HashSet<>();
    Set<Integer> myDelta = new HashSet<>();
    Note myAnte = list.get(0);
    note_ticks = new int[length];
    jump_delta = new int[length];
    for (int index : IntRange.positive(length)) {
      Note myPost = list.get(index + 1);
      int ticks = myAnte.ticks(); // 1, 2, ...
      int delta = PitchFlow.delta2Flow.get(myPost.tone().pitch() - myAnte.tone().pitch()).ordinal(); // 0, ..., 27
      // ---
      byteBuffer.put((byte) ticks);
      byteBuffer.put((byte) delta);
      // ---
      myTicks.add(ticks);
      myDelta.add(delta);
      // ---
      note_ticks[index] = ticks;
      jump_delta[index] = delta;
      myAnte = myPost;
    }
    code = byteBuffer.getLong(0);
    // when 2 is subtracted entropy starts at 0
    // when 1 is subtracted entropy starts at 1
    entropy = myTicks.size() + myDelta.size() - 2;
  }

  public int overlap(List<Note> myList) {
    if (jump_delta.length != 3)
      throw new RuntimeException("need to check with trace from real material");
    Trace myTrace = new Trace(myList);
    final int length = myTrace.jump_delta.length;
    boolean myBoolean = true;
    int ticks = 0;
    for (int c0 : IntRange.positive(length)) {
      myBoolean &= myTrace.note_ticks[c0] == note_ticks[c0];
      myBoolean &= myTrace.jump_delta[c0] == jump_delta[c0];
      ticks += myTrace.note_ticks[c0];
    }
    int last = myList.get(length).ticks(); // duration of last note
    if (length < 3)
      /** at this point temp_ticks[length] has not been used, and
       * the interval temp_delta[length] has yet to occur */
      myBoolean &= last <= note_ticks[length];
    /** ..., else
     * the information of the (0, 1, 2, ...) third note is not in this Trace!
     * but if all delta's match until here, the length of that note is not relevant */
    return myBoolean ? ticks + last : 0;
  }

  // @Deprecated
  // public int getHead() {
  // return (int) (code >> 32);
  // }
  @Override
  public boolean equals(Object myObject) {
    Trace myTrace = (Trace) myObject;
    return code == myTrace.code;
  }

  @Override
  public int hashCode() {
    return (int) code + (int) (code >> 32);
  }

  @Override
  public String toString() {
    return String.format("|%x,%d|", code, entropy);
  }
}
