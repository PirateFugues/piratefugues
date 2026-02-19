// code by jph
package tpf.syn.bld;

import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import ch.alpine.sonata.PitchRange;
import sys.dat.Manager;
import tpf.eng.mod.ScoreModel;
import tpf.prj.bas.Condition;
import tpf.syn.bnd.PitchBounds;
import tpf.syn.ins.Spice;

public abstract class ConditionBuilder {
  public final ScoreModel scoreModel;
  public final Set<Condition> conditionSet = EnumSet.noneOf(Condition.class);
  public final List<Spice> spiceList = new LinkedList<>();
  protected final List<PitchBounds> boundsList = new LinkedList<>();

  public ConditionBuilder(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    // ---
    String string = getClass().getSimpleName();
    Manager manager = scoreModel.manager;
    if (manager.containsKey(string + ".ConditionSet")) {
      for (String conditionString : manager.getListString(string + ".ConditionSet", "", ","))
        for (Condition condition : Condition.values())
          if (condition.toString().equalsIgnoreCase(conditionString))
            conditionSet.add(condition);
    } else
      conditionSet.addAll(getDefault());
    conditionSet.removeAll(getUseless());
  }

  public void conditionSetChanged(Condition condition) {
    // n.a.
  }

  protected abstract Set<Condition> getDefault();

  public abstract Set<Condition> getUseless();

  public final PitchRange getRange(int voice, int ticks) {
    PitchRange pitchRange = PitchBounds.completeRange;
    for (PitchBounds pitchBounds : boundsList)
      pitchRange = pitchRange.intersect(pitchBounds.getRange(voice, ticks));
    return pitchRange;
  }

  public final void manifest() {
    Manager manager = scoreModel.manager;
    String string = getClass().getSimpleName();
    manager.setProperty(string + ".ConditionSet", conditionSet.toString());
    // ---
    protected_manifest(manager, string);
  }

  protected abstract void protected_manifest(Manager manager, String string);
}
