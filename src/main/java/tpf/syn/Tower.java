// code by jph
package tpf.syn;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Pitch;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.hrm.ChordLookup;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.ChromaticAscii;
import ch.alpine.sonata.tri.ChromaticFormat;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.sonata.utl.ScoreMerge;
import sys.dat.UniqueValue;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.gui.row.TowerBuilderRow;
import tpf.prj.JointProjection;
import tpf.prj.Order0RawProjection;
import tpf.prj.cmp.EmptyRating;
import tpf.prj.cmp.Rating;
import tpf.prj.cmp.RatingCorrelation;
import tpf.prj.cmp.RatingResult;
import tpf.syn.bld.StackBuilder;
import tpf.syn.bld.TowerInstruction;

/** Tower is an ordered collection of ScoreArrays which are of identical ticks length.
 * The collection can be filtered according to pitch-, rest-, hold- criteria. */
public class Tower {
  /** at the moment, the builder is available so that AbstractRating has access to the score.
   * also for filter options. */
  public final StackBuilder stackBuilder;
  /** offset at which tower is installed in score */
  public final int ticks_offset;
  /** content of score before insertion of tower */
  public final ScoreArray scoreArrayCopy;
  /** list ScoreArrays that can be ordered according to variable criteria */
  private final List<ScoreArray> finalList;
  public StringBuilder process = new StringBuilder();
  // ---
  public final boolean[] allowRating; // for Ratings
  public final boolean[] blockExtern; // for PianoBuilder
  // ---
  public final boolean[] filtration; // for drawing
  // ---
  public final List<ScoreArray> myFilter = new ArrayList<>(); // from outside: read only! use getFilterSize() to determine size
  public int selected_index; // careful. easy. don't tamper. please stay away
  // ---
  public PitchOptions pitchOptions; // assigned by updateFilter()
  /** used to narrow down selection of {@link ScoreArray} */
  public final Map<ScoreEntry, Integer> pitchFilter = new TreeMap<>(); // for TowerRow
  public List<Triad> cadenceFilter = null;
  /** display information only, probably not useful */
  public final Integer[] jointCount;
  /** canStack indicates if another tower could follow this tower, e.g. computed by {@link StackBuilder} */
  public final boolean canStack;
  // public List<EvaluationPack> myEvaluationPacks;
  public final Map<Rating, RatingResult> ratingMap = new EnumMap<>(Rating.class);
  public final RatingCorrelation ratingCorrelation;

  // ??? investigate meaning of canStack, possibly make true default and only assign false separately!
  public Tower(StackBuilder stackBuilder, int ticks_offset, ScoreArray scoreArrayCopy, Set<ScoreArray> hashSet, boolean canStack) {
    this.stackBuilder = stackBuilder;
    this.ticks_offset = ticks_offset;
    this.scoreArrayCopy = scoreArrayCopy; // assert that scoreCopy has same ticks as hashSetArrays
    this.canStack = canStack;
    {
      List<ScoreArray> list = new ArrayList<>(hashSet);
      Collections.sort(list); // ordering is not essential for the rest to work, i.e. Collections.shuffle(myFinalList); does no harm
      finalList = Collections.unmodifiableList(list);
    }
    // {
    // myFinalTriads = new ArrayList<>(myFinalList.size());
    // ChordLookup myChordLookup = new ChordLookup(Theory.uniform);
    // for (ScoreArray myScoreArray : myFinalList) {
    // List<Triad> myList = myChordLookup.getTriadMap(myScoreArray, false).values().stream().collect(Collectors.toList());
    // myFinalTriads.add(myList);
    // }
    // Map<List<Triad>, Long> myMap = myFinalTriads.stream() //
    // .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
    // myMap.entrySet().stream().forEach(System.out::println);
    // }
    // ---
    consistent_ScoreArrayTicks();
    // consistent_ScoreArrayInsertion();
    // ---
    allowRating = new boolean[finalList.size()];
    blockExtern = new boolean[finalList.size()];
    // ---
    filtration = new boolean[finalList.size()]; // indicates if index is in filter
    // ---
    // int voices = myScoreArrayCopy.voices();
    jointCount = new Integer[getTotalTicks()];
    // ---
    {
      // long tic = System.nanoTime();
      // myEvaluationPacks = myFinalList.stream() //
      // .parallel() //
      // .map(myScoreArray -> new EvaluationPack(myScoreArray, this)) //
      // .collect(Collectors.toList());
      for (Rating rating : Rating.values())
        ratingMap.put(rating, //
            stackBuilder.scoreModel.ratingBlock.contains(rating) ? new RatingResult(new EmptyRating(this)) : rating.evaluate(this));
      // myEvaluationPacks = null;
      // System.out.println(String.format("rating time%8.2f", (System.nanoTime() - tic) * 1e-9));
    }
    // ---
    ratingCorrelation = new RatingCorrelation(this);
    // ---
    for (int c0 : IntRange.positive(allowRating.length))
      allowRating[c0] = true;
    // ---
    updateFilter(); // design is not canonic but good for now
    // ---
    if (myFilter.size() != finalList.size())
      new RuntimeException("filter != final list").printStackTrace();
    // ---
    selected_index = stackBuilder.scoreModel.selectorModel.getActiveSelector().getFavorite(this);
  }

  void consistent_ScoreArrayTicks() {
    try {
      UniqueValue<Integer> uniqueValue = UniqueValue.of(scoreArrayCopy.ticks());
      for (ScoreArray scoreArray : finalList)
        uniqueValue.set(scoreArray.ticks());
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  /** checks if all scoreArrays can be are inserted into score without corruption */
  void consistent_ScoreArrayInsertion() {
    ScoreModel scoreModel = stackBuilder.scoreModel;
    Score score = scoreModel.myScore;
    ScoreArray scoreArrayClone = scoreModel.snapshot.scoreArray.completeClone();
    for (ScoreArray scoreArray : finalList) {
      scoreArrayClone.overwrite(ticks_offset, scoreArray);
      new ScoreMerge(scoreArrayClone).updateVoices(score);
    }
    scoreArrayClone.overwrite(ticks_offset, scoreArrayCopy);
    new ScoreMerge(scoreArrayClone).updateVoices(score);
  }

  public List<ScoreArray> getFinalList() {
    return finalList;
  }

  public int getFinalListSize() {
    return finalList.size();
  }

  public void updateFilter() {
    TowerInstruction towerInstruction = stackBuilder.getTowerInstructions(ticks_offset);
    ScoreArray scoreArraySelected = getSelectedArray(); // used to restore selected tower after filter build
    myFilter.clear();
    // BEGIN: filtering process
    ChordLookup chordLookup = new ChordLookup(Theory.uniform);
    // for (ScoreArray myScoreArray : myFinalList) {
    // List<Triad> myList = myChordLookup.getTriadMap(myScoreArray, false).values().stream().collect(Collectors.toList());
    // ---
    int count = 0;
    for (ScoreArray scoreArray : finalList) {
      filtration[count] = false;
      if (allowRating[count] && !blockExtern[count]) {
        boolean accept = true;
        if (cadenceFilter != null)
          accept &= cadenceFilter.equals(chordLookup.getTriadMap(scoreArray, false).values().stream().collect(Collectors.toList()));
        // ---
        for (Entry<ScoreEntry, Integer> entry : pitchFilter.entrySet()) {
          ScoreEntry scoreEntry = entry.getKey();
          Pitch pitch = scoreArray.getPitch(scoreEntry.voice(), scoreEntry.ticks());
          accept &= pitch != null && entry.getValue().equals(pitch.pitch());
        }
        if (accept)
          for (int voice : IntRange.positive(scoreArray.voices()))
            for (int ticks : IntRange.positive(getTotalTicks())) {
              Pitch pitch = scoreArray.getPitch(voice, ticks);
              Integer integerOriginal = scoreArrayCopy.getInteger(voice, ticks);
              accept &= integerOriginal != null // original has some note
                  || pitch == null // is rest
                  || towerInstruction.getInstruction(voice, ticks).canInsertInteger(); // rest is not demanded
              accept &= integerOriginal != null // original has some note
                  || pitch == null // is rest
                  || pitch.isHits() == false // inserted note holds
                  || !towerInstruction.getInstruction(voice, ticks).insertedMustHold(); // hold is not demanded
            }
        if (accept) {
          myFilter.add(scoreArray);
          filtration[count] = true;
        }
      }
      ++count;
    }
    // END: filtering process
    // ---
    // BEGIN: decompose chords
    List<NavigableSet<Joint>> list = new ArrayList<>();
    for (@SuppressWarnings("unused")
    int __ : IntRange.positive(getTotalTicks()))
      list.add(new TreeSet<>());
    for (ScoreArray scoreArray : myFilter) {
      JointProjection projection = new Order0RawProjection(); // (JointProjection) Condition.ORDER0MOD.getNewProjection();
      ScoreJoint scoreJoint = projection.project(new ScoreImages(stackBuilder.scoreModel.myScore, scoreArray, null), 0, getTotalTicks());
      for (Entry<Integer, Joint> entry : scoreJoint.navigableMap.entrySet())
        list.get(entry.getKey()).add(entry.getValue());
    }
    for (int c1 : IntRange.positive(getTotalTicks()))
      jointCount[c1] = list.get(c1).size();
    // END: decompose chords
    selected_index = myFilter.contains(scoreArraySelected) ? myFilter.indexOf(scoreArraySelected) : 0; // restore selection if possible
    pitchOptions = new PitchOptions(scoreArrayCopy, myFilter, getTotalTicks());
  }

  public boolean filterToggle(int voice, int mouse_ticks) {
    int ticks = mouse_ticks - ticks_offset;
    final ScoreEntry scoreEntry = new ScoreEntry(ticks, voice);
    boolean myBoolean = pitchFilter.get(scoreEntry) != null;
    if (!myBoolean) {
      if (1 < pitchOptions.getVariationsSize(voice, ticks)) {
        ScoreArray myScoreArray = getSelectedArray();
        Integer myInteger = myScoreArray.getInteger(voice, ticks);
        myBoolean = myInteger != null; // only preliminary until design has been finalized
        if (myBoolean)
          pitchFilter.put(scoreEntry, myInteger);
      }
    } else
      pitchFilter.remove(scoreEntry);
    if (myBoolean)
      updateFilter();
    return myBoolean;
  }

  /** @return never null. If filter empty, returns score underlying the tower. */
  public ScoreArray getSelectedArray() {
    return myFilter.isEmpty() ? scoreArrayCopy : myFilter.get(selected_index);
  }

  public int getFilterSize() {
    return myFilter.size();
  }

  public boolean isFilted() {
    return myFilter.size() < finalList.size();
  }

  public int getTotalTicks() {
    int ticks = scoreArrayCopy.ticks();
    return finalList.isEmpty() ? ticks : Math.min(ticks, finalList.get(0).ticks());
  }

  // ---
  public boolean incrementSelection(int voice, int mouse_ticks, int mouse_delta) {
    int count = mouse_ticks - ticks_offset;
    int tmp = selected_index;
    if (1 < pitchOptions.getVariationsSize(voice, count)) {
      NavigableSet<Relation> navigableSet = pitchOptions.getVariations(voice, count);
      Relation relation = getSelectedArray().getRelation0(voice, count);
      relation = 0 < mouse_delta ? navigableSet.lower(relation) : navigableSet.higher(relation);
      if (relation == null) // current installation has rest
        relation = 0 < mouse_delta ? navigableSet.last() : navigableSet.first();
      for (@SuppressWarnings("unused")
      int __ : IntRange.positive(myFilter.size())) {
        incrementSelection(mouse_delta);
        if (relation.equals(getSelectedArray().getRelation0(voice, count)))
          break;
      }
    }
    return selected_index != tmp;
  }

  /** called from {@link TowerBuilderRow}
   * 
   * @param mouse_delta
   * @return */
  public boolean incrementSelection(int mouse_delta) {
    if (0 < myFilter.size()) {
      int tmp = selected_index;
      selected_index += mouse_delta + myFilter.size();
      selected_index %= myFilter.size(); // condition above prevents div by 0
      return selected_index != tmp;
    }
    return false;
  }

  public Tower createFromFilter() {
    return new Tower(stackBuilder, ticks_offset, scoreArrayCopy, new HashSet<>(myFilter), canStack);
  }

  public void ratingChanged() {
    Arrays.fill(allowRating, 0, allowRating.length, true);
    // myRatingMap.values().forEach(myRatingResult -> myRatingResult.update(myAllowRating));
    for (RatingResult ratingResult : ratingMap.values())
      ratingResult.update(allowRating);
    // ---
    updateFilter();
    stackBuilder.scoreModel.towerModel.install(this);
  }

  public void setCadenceFilter(List<Triad> list) {
    if (list != null) {
      // TODO TPF remove
      TriadFormat triadFormat = new ChromaticFormat(KeySignature.C, new ChromaticAscii());
      list.stream().map(triad -> triadFormat.format(triad) + " ").forEach(System.out::print);
      System.out.println("");
    }
    cadenceFilter = list;
    ratingChanged();
  }
}
