// code by jph
package tpf.syn.bld;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.scr.Repertoire;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.pdf.RandomChoice;
import sys.dat.Manager;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.Snapshot;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.syn.InlayBuffer;
import tpf.syn.var.Variation;

public class InlayBuilder extends ConditionBuilder {
  public static final int max_attempts = 1;
  final Score myScore;
  /** myVector is communication vehicle between main thread and InlayBuilder.TimerTask
   * all operations on set should be synchronized */
  private final Set<Integer> vector = new HashSet<>();
  // voices -> ticks -> buffer
  public final NavigableMap<ScoreEntry, InlayBuffer> injectionMap = new TreeMap<>();
  // ---
  // beware that inlays might only constitute subset of certified sounds
  /** still requires timerTask to run */
  private volatile boolean searching = true; // default true
  public boolean anteOnly = false;
  public boolean tonal = true;
  public Set<Variation> variationSet = EnumSet.noneOf(Variation.class);

  // ---
  public void setSearching(boolean searching) {
    this.searching = searching;
    scoreModel.inlayBuilderSubscribers.forEach(mySubscriber -> mySubscriber.stateChanged(searching));
  }

  public boolean isSearching() {
    return searching;
  }

  // ---
  private TimerTask timerTask = new TimerTask() {
    final NavigableSet<Integer> navigableSet = new TreeSet<>();

    @Override
    public void run() {
      boolean isModified = false;
      synchronized (vector) {
        isModified |= navigableSet.addAll(vector);
        vector.clear();
      }
      {
        Iterator<Integer> iterator = navigableSet.iterator();
        while (iterator.hasNext()) {
          int ticks = iterator.next();
          // this is just for speedup, if there are problems: remove conditions
          if (!scoreModel.snapshot.hasFreeAt(ticks)) {
            iterator.remove();
            isModified = true;
          }
        }
      }
      try {
        Integer location = null;
        if (searching && //
            scoreModel.canEditTorrents() && //
            !Conditioner.getInstance().isEmpty() && //
            !navigableSet.isEmpty()) {
          // does this copying may give inconsistencies!?
          ScoreArray scoreArray = scoreModel.snapshot.scoreArray.completeClone(); // not very efficient
          IntRange ticksRange = scoreModel.frameGroup.getTicksRangeHint() //
              .orElse(new IntRange(0, scoreModel.ticksWithBlank()));
          // ---
          List<Integer> list = new ArrayList<>(ticksRange.capSet(navigableSet));
          if (!list.isEmpty()) {
            final int ticks = RandomChoice.of(list);
            location = ticks;
            navigableSet.remove(ticks);
            isModified = true;
            List<Integer> index = update(scoreArray, ticks);
            for (int voice : index)
              scoreModel.inlayBuilderSubscribers.forEach( //
                  mySubscriber -> mySubscriber.detectedAt(ticks, voice));
          }
        }
        Integer myTicks = location;
        NavigableSet<Integer> copy = Collections.unmodifiableNavigableSet(new TreeSet<>(navigableSet));
        final boolean changed_final = isModified;
        scoreModel.inlayBuilderSubscribers.forEach( //
            mySubscriber -> mySubscriber.searchStatus(changed_final, copy, myTicks));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
  };

  public InlayBuilder(ScoreModel scoreModel) {
    super(scoreModel);
    // ---
    Manager manager = scoreModel.manager;
    final String string = getClass().getSimpleName();
    searching = manager.getBoolean(string + ".searching", searching);
    // ---
    tonal = manager.getBoolean(string + ".tonal", tonal);
    for (String value : manager.getListString(string + ".VariationSet", Arrays.asList(Variation.values()).toString(), ","))
      try {
        variationSet.add(Variation.valueOf(value));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    // ---
    myScore = scoreModel.myScore;
  }

  public void queue(IntRange ticksRange, Snapshot snapshot, Repertoire repertoire) { // this could go in a timer task
    ticksRange = ticksRange.withMin( //
        Math.max(0, ticksRange.min() - repertoire.getMaximumTicks().orElse(0)));
    // probably not thread safe:
    injectionMap.subMap( //
        ScoreEntry.ticksMark(ticksRange.min()), //
        ScoreEntry.ticksMark(ticksRange.max())).clear();
    // ---
    // final boolean dbloaded = !Conditioner.getInstance().isEmpty();
    synchronized (vector) {
      ticksRange.stream() //
          .filter(ticks -> snapshot.hasFreeAt(ticks)) //
          .boxed() //
          .forEach(vector::add);
    }
  }

  public void scheduleWith(Timer myTimer) {
    myTimer.schedule(timerTask, 0, 50); // can only be scheduled once
  }

  public boolean cancelTask() {
    return timerTask.cancel();
  }

  /** @param scoreArray
   * @param ticks
   * @return voice indices */
  private List<Integer> update(final ScoreArray scoreArray, final int ticks) {
    final int voices = myScore.voices();
    List<Integer> freeAt = ticksFreeFrom(ticks, scoreArray.ticks());
    List<InlayBuffer> inlayBuffers = new ArrayList<>();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(voices))
      inlayBuffers.add(new InlayBuffer());
    // ---
    List<InlayTask> list = Arrays.asList( //
        new MotifTask(scoreModel), //
        new Super1Task(scoreModel));
    // ---
    for (InlayTask inlayTask : list)
      inlayTask.compute(scoreArray, ticks, freeAt, inlayBuffers);
    // ---
    final List<Integer> index = new LinkedList<>();
    for (int voice : IntRange.positive(voices))
      if (0 < inlayBuffers.get(voice).upperBoundSize()) {
        injectionMap.put(new ScoreEntry(ticks, voice), inlayBuffers.get(voice).flushed());
        index.add(voice);
      }
    return index;
  }

  // only called once
  private List<Integer> ticksFreeFrom(int ticks, int total) {
    return myScore.voices.stream() //
        .map(voice -> Math.min(voice.freeAt(ticks), total)) //
        .collect(Collectors.toList());
  }

  public void resetAll() {
    queue(new IntRange(0, scoreModel.myScore.ticks()), //
        scoreModel.snapshot, scoreModel.repertoire);
  }

  @Override
  public void conditionSetChanged(Condition condition) {
    // System.out.println("reset all "+myCondition);
    resetAll();
  }

  @Override
  public void protected_manifest(Manager manager, String string) {
    manager.setProperty(string + ".anteOnly", "" + anteOnly);
    manager.setProperty(string + ".tonal", "" + tonal);
    manager.setProperty(string + ".searching", "" + searching);
    manager.setProperty(string + ".VariationSet", variationSet.toString());
  }

  @Override
  protected Set<Condition> getDefault() {
    return EnumSet.of(
        // Condition.Bounding,
        Condition.Handling, Condition.Hovering, Condition.Crossing, Condition.Instance);
  }

  @Override
  public Set<Condition> getUseless() {
    return EnumSet.of( //
        Condition.Super1Set, //
        Condition.Contains, // by construction
        // Condition.Tracking, //
        // Condition.Bounding, // bounds are local
        Condition.Stalemate, // always pass
        Condition.Exchange // always pass
    );
  }
}
