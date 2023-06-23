// code by jph
package tpf.syn.bld;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;

import sys.mat.IntRange;
import tpf.syn.ins.Instruction;
import tpf.syn.ins.Spice;

/** light weight container that projects down information from TowerBuilder
 * in order to create */
public class TowerInstruction {
  private final int ticks_offset;
  private final NavigableSet<Integer> ticksMust; // is built dynamically here
  private final NavigableSet<Integer> ticksCan = new TreeSet<>(); // is built dynamically here
  public final List<NavigableMap<Integer, Instruction>> instructionList = new ArrayList<>();
  public final int limit_ticks;

  public TowerInstruction(StackBuilder stackBuilder, int ticks_offset, int limit_ticks2) {
    this.ticks_offset = ticks_offset;
    // ---
    ticksMust = stackBuilder.getEventMust();
    ticksMust.add(ticks_offset);
    ticksMust.add(limit_ticks2); // added
    // ---
    ticksCan.addAll(ticksMust);
    // ---
    // aggregate all ticksCan from spices
    for (Spice spice : stackBuilder.spiceList)
      ticksCan.addAll(spice.getExtraTicks());
    // ---
    // get strongest instructions from all spices at ticksCan
    for (int voice : IntRange.positive(stackBuilder.scoreModel.myScore.voices())) {
      instructionList.add(new TreeMap<>());
      for (int ticks : ticksCan) {
        Instruction instruction = Instruction.NONE;
        for (Spice spice : stackBuilder.spiceList)
          instruction = spice.getInstruction(ticks, voice).max(instruction);
        if (!instruction.equals(Instruction.NONE))
          instructionList.get(voice).put(ticks, instruction);
      }
    }
    // ---
    int min = Math.min(limit_ticks2, ticksMust.last());
    limit_ticks = (ticks_offset < limit_ticks2 ? min : ticksMust.last()) - ticks_offset;
  }

  public Instruction getInstruction(int voice, int ticks) {
    return instructionList.get(voice).containsKey(ticks_offset + ticks) ? instructionList.get(voice).get(ticks_offset + ticks) : Instruction.NONE;
  }

  public int mustHigher(int ticks) {
    return ticksMust.higher(ticks_offset + ticks) - ticks_offset;
  }

  public int mustLower(int ticks) {
    return ticksMust.lower(ticks_offset + ticks) - ticks_offset;
  }

  public NavigableSet<Integer> mustSet() {
    return ticksMust;
  }

  // ---
  public Integer canHigher(int ticks) {
    Integer myInteger = ticksCan.higher(ticks_offset + ticks);
    return myInteger == null ? null : myInteger - ticks_offset;
  }

  public int canLower(int ticks) {
    return ticksCan.lower(ticks_offset + ticks) - ticks_offset;
  }

  public NavigableSet<Integer> canSet() {
    return ticksCan;
  }

  /** @param lo inclusive
   * @param hi exclusive
   * @return */
  public NavigableSet<Integer> canSubSet(int lo, int hi) {
    NavigableSet<Integer> navigableSet = new TreeSet<>();
    for (int myInt : ticksCan.subSet(ticks_offset + lo, ticks_offset + hi))
      navigableSet.add(myInt - ticks_offset);
    return navigableSet;
  }
}
