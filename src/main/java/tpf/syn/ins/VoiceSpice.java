// code by jph
package tpf.syn.ins;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class VoiceSpice extends Spice {
  private Set<Integer> ante = new HashSet<>();
  private Set<Integer> post = new HashSet<>();

  public boolean isBlocked(int voice) {
    return ante.contains(voice);
  }

  public void setVoiceBlock(int voice, boolean block) {
    if (block)
      ante.add(voice);
    else
      ante.remove(voice);
  }

  /** @return list of blocked voices */
  public List<Integer> getBlocked() {
    return new LinkedList<>(ante);
  }

  @Override
  public Instruction getInstruction(int ticks, int voice) {
    return post.contains(voice) ? Instruction.REST : Instruction.NONE;
  }

  @Override
  public void stageUpdate() {
    post.clear();
    post.addAll(ante);
  }

  @Override
  public void clear() {
    // n.a.
  }
}
