// code by jph
package tpf.syn.ins;

import sys.mat.IntRange;
import tpf.eng.mus.Relation;
import tpf.syn.bld.StackBuilder;

/** enforces {@link Relation} hold on fine ticks depending on depth
 * xxxxxxxxxxxx (depth=0)
 * x--x--x--x-- (depth=1)
 * x-----x-----
 * x----------- */
public class BeatSpice extends Spice {
  private static final int max_voices = 20; // bad style
  // ---
  /** reference to builder allows to access myDivision */
  final StackBuilder stackBuilder;
  /** depth counts backwards from the last entry of myDivision to the first */
  private int[] ante = new int[max_voices];
  private int[] post = new int[max_voices];

  public BeatSpice(StackBuilder stackBuilder) {
    this.stackBuilder = stackBuilder;
  }

  public boolean increment(int voice, int delta) {
    int prev = ante[voice];
    ante[voice] += delta;
    assertBounds(voice);
    return prev != ante[voice];
  }

  public int getDepth(int voice) {
    assertBounds(voice);
    return ante[voice];
  }

  private void assertBounds(int voice) {
    ante[voice] = Math.min(Math.max(0, ante[voice]), maxDepth());
  }

  private int maxDepth() {
    return stackBuilder.scoreModel.myScore.division.maxDepth;
  }

  @Override
  public void stageUpdate() {
    System.arraycopy(ante, 0, post, 0, post.length);
  }

  @Override
  public Instruction getInstruction(int ticks, int voice) {
    boolean myBoolean = maxDepth() - post[voice] < stackBuilder.scoreModel.myScore.division.depthAt(ticks);
    return myBoolean ? Instruction.HOLD : Instruction.NONE;
  }

  @Override
  public void clear() {
    for (@SuppressWarnings("unused")
    int __ : new IntRange(ante.length))
      ante[0] = 0;
  }
}
