// code by jph
package tpf.syn.ins;

import java.util.ArrayList;
import java.util.List;

import ch.alpine.sonata.Metric;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;

class Beat {
  Instruction[] preparation = new Instruction[Metric.measureMax];
  Instruction[] instruction = new Instruction[Metric.measureMax];

  void stageUpdate() {
    System.arraycopy(preparation, 0, instruction, 0, preparation.length);
  }
}

@Deprecated
class MeasureSpice extends Spice {
  final ScoreModel scoreModel;
  public List<Beat> list = new ArrayList<>();

  MeasureSpice(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    int voices = scoreModel.myScore.voices();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(voices))
      list.add(new Beat());
  }

  public void setInstruction(int voice, int ticks, Instruction myInstruction) {
    list.get(voice).preparation[ticks] = myInstruction == Instruction.NONE ? null : myInstruction;
  }

  @Override
  public Instruction getInstruction(int ticks, int voice) {
    int measure = scoreModel.myScore.division.leq(Metric.measureMax);
    Instruction instruction = list.get(voice).instruction[Math.floorMod(ticks, measure)];
    return instruction == null ? Instruction.NONE : instruction;
  }

  @Override
  public void stageUpdate() {
    for (Beat beat : list)
      beat.stageUpdate();
  }

  @Override
  public void clear() {
    // not intended to clear ...?
  }
}
