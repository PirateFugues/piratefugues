// code by jph
package tpf.syn.bld;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.ScoreEntry;
import sys.mat.IntRange;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.syn.PitchOptions;
import tpf.syn.trc.TrackingUtils;

/** TowerEmitter contains one of the core-algorithms of ThePirateFugues.
 * TowerEmitter successively fills in the gaps and checks the inserted
 * variations for violations of a subset of the Condition criteria.
 * The tower arrays satisfy order1div and bounding projections by construction. */
public class TowerEmitter extends CoreEmitter {
  public final StackBuilder stackBuilder;
  public final ScoreArray scoreArrayCopy;
  public Set<ScoreArray> set = new HashSet<>(); // HashSet implementation is required
  public final boolean glue_hi;
  public final int abort_on;

  /** @param stackBuilder the constraints from towerBuilder are copied into towerEmitter to allow for threading
   * @param scoreArrayCopy copy of score excerpt in local coordinates
   * @param ticks_offset
   * @param myTowerListener
   * @param list */
  public static Lighthouse advance(final StackBuilder stackBuilder, ScoreArray scoreArrayCopy, int ticks_offset, List<ScoreArray> list) {
    return new TowerEmitter(stackBuilder, scoreArrayCopy, ticks_offset, list).emit();
  }

  PrintStream printStream;

  private TowerEmitter(final StackBuilder stackBuilder, ScoreArray scoreArrayCopy, int ticks_offset, List<ScoreArray> list) {
    super(stackBuilder, ticks_offset);
    this.stackBuilder = stackBuilder;
    this.scoreArrayCopy = scoreArrayCopy;
    set.addAll(list);
    glue_hi = stackBuilder.glue_hi;
    abort_on = stackBuilder.abort_on;
    printStream = System.out;
  }

  private void log(Object myObject) {
    if (printStream != null)
      printStream.println(myObject);
  }

  /** if search is pruned excerpts from original scores might not be in solution set
   * 
   * @return */
  private Lighthouse emit() {
    boolean overlapFuse = false;
    int limit_ticks = towerInstruction.limit_ticks;
    stackBuilder.continueComputing = true;
    StringBuilder process = new StringBuilder();
    // log("ticks_offset: " + ticks_offset);
    final ScoreArray mySnapPrelude = TrackingUtils.getPrelude(scoreModel.snapshot.scoreArray, ticks_offset);
    final NavigableSet<ScoreEntry> myExistingHits = mySnapPrelude.concat(scoreArrayCopy).getHitEntries();
    // log(mySnapPrelude);
    long tic = System.nanoTime();
    // log("=================================");
    while (stackBuilder.continueComputing //
        && !set.isEmpty() //
        && set.size() < abort_on //
        && set.iterator().next().ticks() < limit_ticks) //
    {
      // {
      // log("while ----------------------");
      // List<Integer> myList = myHashSet.stream().map(myScoreArray -> myScoreArray.ticks()).distinct().sorted().collect(Collectors.toList());
      // log(myList);
      // assert myList.size() == 1;
      // }
      final int width = set.iterator().next().ticks();
      final int nextMust = towerInstruction.mustHigher(width - 1);
      {
        boolean myBoolean = false; // true if has some free spot to compute suggestion
        {
          ScoreArray myProbe = scoreArrayCopy.extract(nextMust, nextMust + 1); // column of width == 1 from original score
          for (int voice = 0; voice < voices; ++voice)
            myBoolean |= myProbe.getInteger(voice, 0) == null && towerInstruction.getInstruction(voice, nextMust).canInsertInteger(); // no note && not demand
                                                                                                                                      // rest
        }
        if (!myBoolean)
          if (glue_hi && !overlapFuse) {
            overlapFuse = true;
            limit_ticks = Math.min(limit_ticks, towerInstruction.canHigher(nextMust)); // higher cannot be null because there is some occupy going on in front
          } else
            break; // exit while loop
      }
      final int lastMust = towerInstruction.mustLower(width);
      for (final int lo : towerInstruction.canSubSet(lastMust, nextMust)) { // myTowerInstruction.limit_ticks is in the must set
        final int hi = towerInstruction.canHigher(lo); // because nextMust is in the set, hi is never null
        stackBuilder.towerProgress(new TowerEvent( //
            new IntRange(ticks_offset, ticks_offset + hi), //
            new PitchOptions(scoreArrayCopy, set, hi), //
            set.size()));
        // ---
        // System.out.println("unique? " + myHashSet.stream() //
        // .map(myScoreArray -> myTowerInstruction.canLower(myScoreArray.ticks)) //
        // .distinct() //
        // .collect(Collectors.toList()));
        // collect unique single columns
        Map<ScoreArray, List<ScoreArray>> myColumns = set.stream() //
            .parallel() //
            .collect(Collectors.groupingBy(myScoreArray -> {
              int pos0_local = towerInstruction.canLower(myScoreArray.ticks()); // not unique
              return myScoreArray.extract(pos0_local, pos0_local + 1); // single column header
            }));
        // {
        // log(myColumns.size());
        // myColumns.keySet().stream().limit(3).forEach(this::log);
        // }
        // ---
        final int pos1_local = hi;
        final ScoreArray myHi = scoreArrayCopy.extract(pos1_local, pos1_local + 1); // extract from original template array
        // TODO TPF pos0_local is computed twice
        Map<ScoreArray, Set<ScoreArray>> myLookup = myColumns.keySet().stream() //
            .parallel() //
            .collect(Collectors.toMap(Function.identity(), myLo -> {
              final int pos0_local = towerInstruction.canLower(myColumns.get(myLo).get(0).ticks()); // this does not make sense
              return iterate(myLo.concat(myHi), pos0_local, pos1_local);
            }));
        // ---
        Set<ScoreArray> mySet = width == 1 && hi != nextMust ? new HashSet<>(set) : new HashSet<>(); // check if this is still necessary given the
                                                                                                     // hold extension
        // the operation below is straightforward: all lists
        // int count = 0;
        // final NavigableMap<TrackingCurve, Integer> myBaseMap = Conditioner.getInstance().getTrackingBase().myBaseMap;
        for (Entry<ScoreArray, List<ScoreArray>> myEntry : myColumns.entrySet()) {
          ScoreArray myLo = myEntry.getKey();
          Set<ScoreArray> myIterate = myLookup.get(myLo);
          for (ScoreArray myScoreArray : myEntry.getValue()) {
            final Integer pos2_local = towerInstruction.canHigher(hi); // can be null
            for (ScoreArray myColumn : myIterate) {
              final int pos0_local = towerInstruction.canLower(myScoreArray.ticks());
              List<Integer> myList = Arrays.asList(pos1_local - pos0_local, pos2_local == null ? 1 : pos2_local - pos1_local);
              try {
                final ScoreArray myLeft = myScoreArray.extract(0, pos0_local);
                final ScoreArray myRight = myColumn.expand(myList);
                final ScoreArray myJoined = myLeft.concat(myRight);
                // final ScoreArray myBefore = myScoreArrayCopy.extract(0, myJoined.ticks());
                // if (count < 0) {
                // log(">>> combine [ " + myLeft.ticks() + " | " + myRight.ticks() + " ]");
                // log("before:");
                // log(myBefore);
                // log("joined:");
                // log(myJoined);
                // ++count;
                // }
                boolean accept = true;
                if (conditionSet.contains(Condition.Tracking)) {
                  accept &= Conditioner.getInstance().getTrackingBase().isAccepted( //
                      mySnapPrelude.concat(myJoined), mySnapPrelude.ticks() + myLeft.ticks(), myExistingHits);
                  // final ScoreArray myTotal = mySnapPrelude.concat(myJoined);
                  // NavigableMap<ScoreEntry, TrackingCurve> myNavigableMap = TrackingUtils.project(myTotal, TrackingBase.max_sequence_length);
                  // for (Entry<ScoreEntry, TrackingCurve> myTrackEntry : myNavigableMap.tailMap( //
                  // ScoreEntry.ticksMark(mySnapPrelude.ticks() + myLeft.ticks())).entrySet())
                  // accept &= myExistingHits.contains(myTrackEntry.getKey()) || myBaseMap.containsKey(myTrackEntry.getValue());
                }
                if (accept)
                  mySet.add(myJoined);
                // mySet.add(myScoreArray.extract(0, pos0_local).concat(myColumn.expand(myList)));
              } catch (RuntimeException myRuntimeException) {
                System.out.println(myScoreArray.extract(0, pos0_local));
                System.out.println(myColumn);
                System.out.println(pos0_local + ", " + pos1_local + ", " + pos2_local);
                System.out.println(myList);
                throw myRuntimeException;
              }
            }
          }
          if (abort_on <= mySet.size() || !stackBuilder.continueComputing) {
            stackBuilder.continueComputing = false;
            process.append("/abort@" + mySet.size());
            mySet = null;
            break;
          }
        }
        // ---
        // {
        // System.out.println("SET OUT");
        // log(mySet.size());
        // myColumns.keySet().stream().limit(3).forEach(this::log);
        // }
        // System.out.println("total " + myHashSet.size() + " uniq " + myLookup.size());
        if (stackBuilder.continueComputing) {
          if (mySet.isEmpty()) {
            // ATTENTION! the prevention might not be desired for all TowerBuilders:
            // set is empty, preventing useless assignment
            process.append("/empty");
            stackBuilder.continueComputing = false;
          } else
            // this assignment works also if set is empty
            set = mySet; // extend in next iteration
        } else {
          process.append("/revert");
          break;
        }
      }
    }
    System.out.println(String.format("emit time%8.2f", (System.nanoTime() - tic) * 1e-9));
    stackBuilder.continueComputing = false; // indicates the end of a tower construction
    if (!set.isEmpty()) {
      List<Integer> myList = set.stream() //
          .map(myScoreArray -> myScoreArray.ticks()) //
          .distinct() //
          .sorted() //
          .collect(Collectors.toList());
      final int ticks = myList.get(myList.size() - 1);
      if (myList.size() != 1) {
        process.append("/lastOf " + myList.toString());
        // myHashSet = myHashSet.stream().filter(myScoreArray -> myScoreArray.ticks == ticks).collect(Collectors.toCollection(() -> new HashSet<ScoreArray>()));
        Iterator<ScoreArray> myIterator = set.iterator();
        while (myIterator.hasNext())
          if (myIterator.next().ticks() != ticks)
            myIterator.remove();
      }
      // System.out.println("ticks " + ticks);
      // if (overlaps) // this cutting might ruin the glue_right property
      // ticks = myTowerInstruction.canLower(ticks);
      int ticks_final = Math.min(ticks, limit_ticks); // relevant at the end of the score
      Set<ScoreArray> myFinal = ticks == ticks_final
          ? set
          : set.stream() //
              .map(myScoreArray -> myScoreArray.extract(0, ticks_final)) //
              .collect(Collectors.toCollection(() -> new HashSet<>()));
      // ---
      if (0 < process.length())
        System.out.println(process.toString());
      return new Lighthouse(ticks_offset, scoreArrayCopy.extract(0, ticks_final), myFinal, !overlapFuse, process);
    }
    return null;
  }
}
