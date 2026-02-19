// code by jph
package tpf.syn.bld;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

import ch.alpine.sonata.ScoreArray;
import sys.dat.Manager;
import tpf.eng.mod.ScoreModel;
import tpf.prj.bas.Condition;
import tpf.syn.Tower;

public final class TowerBuilder extends StackBuilder {
  public int limit_ticks;
  public long millis;

  public TowerBuilder(ScoreModel scoreModel) {
    super(scoreModel);
    // ---
    Manager manager = scoreModel.manager;
    String string = getClass().getSimpleName();
    limit_ticks = manager.getInteger(string + ".limit_ticks", scoreModel.myScore.ticks());
    millis = manager.getLong(string + ".millis", millis);
  }

  @Override
  public int getLimitTicks() {
    return limit_ticks;
  }

  @Override
  public final boolean private_canStepForward() { // does not need any preconditions (fugalBuilder needs seeds)
    return true;
  }

  @Override
  public boolean advance() {
    boolean myBoolean = canStepForward();
    if (myBoolean)
      treadForward(Integer.MIN_VALUE, null);
    return myBoolean;
  }

  @Override
  public void stepForward_protected(int mouse_ticks, Integer max_iteration) {
    Lighthouse lighthouse = null;
    int total_ticks = 0;
    long tic = System.nanoTime();
    if (stack_isEmpty()) {
      if (mouse_ticks < scoreModel.snapshot.scoreArray.ticks()) {
        ScoreArray scoreArrayCopy = scoreModel.snapshot.scoreArray.extract(mouse_ticks, scoreModel.snapshot.scoreArray.ticks());
        lighthouse = TowerEmitter.advance(this, scoreArrayCopy, mouse_ticks, Arrays.asList(scoreArrayCopy.extract(0, 1)));
      }
    } else {
      Tower tower = stack_peek();
      total_ticks = tower.getTotalTicks();
      ScoreArray scoreArrayCopy = scoreModel.snapshot.scoreArray.extract(tower.ticks_offset, scoreModel.snapshot.scoreArray.ticks());
      lighthouse = TowerEmitter.advance(this, scoreArrayCopy, tower.ticks_offset, tower.myFilter);
    }
    // ---
    if (lighthouse != null && total_ticks < lighthouse.scoreArrayCopy.ticks()) {
      Tower tower = lighthouse.towerUpgrade(this);
      stack_push(tower);
    } else {
      stackChanged();
      scoreModel.displayConfiguration.flashString("no solution"); // temporary solution
    }
    millis += (System.nanoTime() - tic) / 1E6; // emit and rate
  }

  @Override
  public void clearBuilderConfiguration() {
    limit_ticks = scoreModel.myScore.ticks();
  }

  @Override
  public void stack_manifest(Manager manager, String string) {
    manager.setProperty(string + ".limit_ticks", "" + limit_ticks);
    manager.setProperty(string + ".millis", "" + millis);
  }

  @Override
  protected Set<Condition> getDefault() {
    return EnumSet.of( //
        // Condition.Order0Mod,
        Condition.Order0Raw, //
        Condition.Tracking, //
        Condition.Crossing, Condition.Handling, Condition.Hovering, //
        Condition.Instance
    // , Condition.Sevenish
    );
  }

  @Override
  public Set<Condition> getUseless() {
    // ORDER1DIV and BOUNDING are implicitly satisfied
    return EnumSet.of( //
        Condition.Order1Div, Condition.Super1Set, //
        // Condition.Bounding, //
        Condition.Stalemate, Condition.Exchange //
    );
  }
}
