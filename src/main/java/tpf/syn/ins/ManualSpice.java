// code by jph
package tpf.syn.ins;

import java.util.HashSet;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

import ch.alpine.sonata.ScoreEntry;

public class ManualSpice extends Spice {
  public Set<Integer> extraTicks = new HashSet<>();
  public NavigableMap<ScoreEntry, Instruction> navigableMap = new TreeMap<>();

  @Override
  public Instruction getInstruction(int ticks, int voice) {
    Instruction instruction = navigableMap.get(new ScoreEntry(ticks, voice));
    return instruction == null ? Instruction.NONE : instruction;
  }

  public boolean setInstruction(int ticks, int voice, Instruction instruction) {
    ScoreEntry scoreEntry = new ScoreEntry(ticks, voice);
    boolean myBoolean;
    if (instruction.equals(Instruction.NONE))
      myBoolean = navigableMap.remove(scoreEntry) != null;
    else {
      Instruction previous = navigableMap.put(scoreEntry, instruction);
      myBoolean = previous == null || !previous.equals(instruction);
    }
    return myBoolean;
  }

  @Override
  public Set<Integer> getExtraTicks() {
    Set<Integer> set = new HashSet<>();
    for (Entry<ScoreEntry, Instruction> entry : navigableMap.entrySet())
      if (entry.getValue().equals(Instruction.REST))
        set.add(entry.getKey().ticks());
    set.addAll(extraTicks);
    return set;
  }

  @Override
  public void clear() {
    navigableMap.clear();
  }

  // function for purpose of drawing, and storage
  public NavigableMap<Integer, Instruction> voiceMap(int voice) {
    NavigableMap<Integer, Instruction> map = new TreeMap<>();
    for (Entry<ScoreEntry, Instruction> entry : navigableMap.entrySet())
      if (entry.getKey().voice() == voice)
        map.put(entry.getKey().ticks(), entry.getValue());
    return map;
  }
}
