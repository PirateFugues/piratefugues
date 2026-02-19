// code by jph
package tpf.syn.bld;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Set;
import java.util.Stack;
import java.util.TreeSet;

import sys.dat.Manager;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.eng.sub.StackSubscriber;
import tpf.eng.sub.SubscriberList;
import tpf.syn.Tower;
import tpf.syn.bnd.ClefBounds;
import tpf.syn.bnd.CustomBounds;
import tpf.syn.bnd.NonCrossingBounds;
import tpf.syn.bnd.NonHoveringBounds;
import tpf.syn.ins.BeatSpice;
import tpf.syn.ins.Instruction;
import tpf.syn.ins.ManualSpice;
import tpf.syn.ins.Spice;
import tpf.syn.ins.VoiceSpice;

public abstract class StackBuilder extends ConditionBuilder implements Iterable<Tower> {
  public int abort_on = 8000;
  public boolean insert_lo = true;
  public boolean glue_hi = true;
  // ---
  public final ManualSpice manualSpice = new ManualSpice();
  public final VoiceSpice voiceSpice = new VoiceSpice();
  public final BeatSpice beatSpice;
  // ---
  // ---
  private final Stack<Tower> stack = new Stack<>();
  public volatile boolean isComputing = false;
  public volatile boolean continueComputing = false;
  public SubscriberList<StackSubscriber> stackSubscribers = new SubscriberList<>();

  protected void beforeEmit() {
    stackSubscribers.forEach(StackSubscriber::beforeEmit);
  }

  protected void towerProgress(TowerEvent myTowerEvent) {
    stackSubscribers.forEach(myStackSubscriber -> myStackSubscriber.towerProgress(myTowerEvent));
  }

  protected void stackChanged() {
    stackSubscribers.forEach(myStackSubscriber -> myStackSubscriber.stackChanged(stack));
  }

  public StackBuilder(ScoreModel scoreModel) {
    super(scoreModel);
    spiceList.add(manualSpice);
    spiceList.add(voiceSpice);
    beatSpice = new BeatSpice(this);
    spiceList.add(beatSpice);
    // ---
    boundsList.add(new CustomBounds(scoreModel));
    boundsList.add(new ClefBounds(scoreModel));
    boundsList.add(new NonCrossingBounds(scoreModel, this));
    boundsList.add(new NonHoveringBounds(scoreModel, this));
    // ---
    // retrieve last configuration from property file
    Manager manager = scoreModel.manager;
    String string = getClass().getSimpleName();
    abort_on = manager.getInteger(string + ".abort_on", abort_on);
    manualSpice.extraTicks.addAll(manager.getListInteger(string + ".ManualSpice.ExtraTicks", new LinkedList<>()));
    for (int voice : IntRange.positive(scoreModel.myScore.voices())) {
      for (int ticks : manager.getListInteger(string + ".ManualSpice." + voice + ".HOLD", new LinkedList<>()))
        manualSpice.setInstruction(ticks, voice, Instruction.HOLD);
      for (int ticks : manager.getListInteger(string + ".ManualSpice." + voice + ".REST", new LinkedList<>()))
        manualSpice.setInstruction(ticks, voice, Instruction.REST);
    }
    // ---
    for (int voice : manager.getListInteger(string + ".VoiceSpice.Blocked", new LinkedList<>()))
      voiceSpice.setVoiceBlock(voice, true);
  }

  /** @param myDst
   * @return set of all sound altering event ticks, including myScore.ticks() */
  public final NavigableSet<Integer> getEventMust() {
    NavigableSet<Integer> navigableSet = scoreModel.snapshot.scoreArray.getAlts(0, scoreModel.snapshot.scoreArray.ticks());
    navigableSet.add(scoreModel.snapshot.scoreArray.ticks());
    return navigableSet;
  }

  public abstract boolean private_canStepForward();

  public final boolean canStepForward() {
    return !isComputing && (stack.isEmpty() || (0 < stack.peek().getFilterSize() && stack.peek().getFilterSize() < abort_on && stack.peek().canStack))
        && private_canStepForward();
  }

  public boolean stack_isEmpty() {
    return stack.isEmpty();
  }

  public Tower stack_peek() {
    return stack.isEmpty() ? null : stack.peek();
  }

  public void stack_push(Tower myTower) {
    stack.push(myTower);
    scoreModel.towerModel.install(myTower); // used to be install
    stackChanged();
  }

  void myStack_clear() {
    stack.clear();
    stackChanged();
  }

  public final void stepForward(int mouse_ticks, Integer max_iteration) {
    spiceList.forEach(Spice::stageUpdate);
    // ---
    beforeEmit();
    stepForward_protected(mouse_ticks, max_iteration);
  }

  protected abstract void stepForward_protected(int mouse_ticks, Integer max_iteration);

  /** @param mouse_ticks only relevant for first installation
   * @param max_iteration can be null for unlimited iterations */
  public final void treadForward(final int mouse_ticks, final Integer max_iteration) {
    new Thread(() -> blockForward(mouse_ticks, max_iteration)).start();
  }

  // for offscreen rendering
  public final void blockForward(final int mouse_ticks, final Integer max_iteration) {
    isComputing = true;
    try {
      stepForward(mouse_ticks, max_iteration);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    isComputing = false;
    continueComputing = false;
    stackChanged();
  }

  public boolean stepBack() { // PianoBuilder overrides stepBack
    System.out.println("step back");
    if (!stack.isEmpty()) {
      scoreModel.towerModel.deinstall(stack.pop());
      if (!stack.isEmpty()) {
        Tower tower = stack.peek();
        tower.updateFilter(); // this used to be after the gui updates
        scoreModel.towerModel.install(tower); // used to be installTower
      }
      stackChanged();
      return true;
    }
    return false;
  }

  /** advance only applied to builders with non-empty stack */
  public abstract boolean advance();

  public boolean clearStack() {
    if (!stack.isEmpty()) {
      scoreModel.towerModel.deinstall(stack.pop());
      stack.clear();
      stackChanged();
      return true;
    }
    return false;
  }

  public abstract void clearBuilderConfiguration();

  /** intended for human configurable parameters: seeds, extra ticks, voice rules */
  public void clearConfiguration() {
    clearBuilderConfiguration();
    // TODO TPF later do in a loop, probably should have two different buttons: one for remove stack, another one for CLEARCONFIG!
    voiceSpice.clear();
    manualSpice.clear();
    scoreModel.fireChange(0, 0);
  }

  public final void finalizeStack() {
    System.out.println("finalized");
    Tower tower = stack.peek();
    stack.clear();
    scoreModel.towerModel.finalizeTower(tower);
    stackChanged();
  }

  @Override
  public final void protected_manifest(Manager manager, String string) {
    stack_manifest(manager, string);
    // ---
    manager.setProperty(string + ".abort_on", "" + abort_on);
    manager.setProperty(string + ".ManualSpice.ExtraTicks", manualSpice.extraTicks.toString());
    for (int voice : IntRange.positive(scoreModel.myScore.voices())) {
      Set<Integer> hold = new TreeSet<>();
      Set<Integer> rest = new TreeSet<>();
      for (Entry<Integer, Instruction> entry : manualSpice.voiceMap(voice).entrySet()) {
        switch (entry.getValue()) {
        case HOLD:
          hold.add(entry.getKey());
          break;
        case REST:
          rest.add(entry.getKey());
          break;
        default:
          break;
        }
      }
      manager.setProperty(string + ".ManualSpice." + voice + ".HOLD", hold.toString());
      manager.setProperty(string + ".ManualSpice." + voice + ".REST", rest.toString());
    }
    // ---
    manager.setProperty(string + ".VoiceSpice.Blocked", voiceSpice.getBlocked().toString());
  }

  protected abstract void stack_manifest(Manager manager, String string);

  abstract int getLimitTicks();

  public final boolean cancel() {
    if (isComputing) {
      continueComputing = false;
      return false;
    }
    return true;
  }

  public final boolean isBusy() {
    return isComputing && continueComputing;
  }

  public final TowerInstruction getTowerInstructions(int ticks) {
    return new TowerInstruction(this, ticks, getLimitTicks());
  }

  @Override
  public Iterator<Tower> iterator() {
    return stack.iterator();
  }
}
