// code by jph
package tpf.syn.bld;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;

import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.Clef;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.PitchFlow;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.ScoreArrays;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import sys.dat.Manager;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.prj.bas.Condition;
import tpf.syn.Contrapunct;
import tpf.syn.Fortune;
import tpf.syn.Tower;
import tpf.syn.bnd.SeedBounds;
import tpf.syn.ins.FugalSpice;

/** the variations of the fugal builder are created using Flow equivalence */
public class FugalBuilder extends StackBuilder {
  public int ivory_width_default = 2;
  public final FugalSpice fugalSpice;
  public final SeedSet seedSet = new SeedSet();

  public FugalBuilder(ScoreModel scoreModel) {
    super(scoreModel);
    fugalSpice = new FugalSpice(this);
    spiceList.add(fugalSpice);
    // ---
    boundsList.add(new SeedBounds(seedSet));
    // ---
    Manager manager = scoreModel.manager;
    final String myString = getClass().getSimpleName() + ".";
    for (int c0 : IntRange.positive(manager.getInteger(myString + "Seeds", 0))) {
      List<Integer> myList = manager.getListInteger(myString + "Seed." + c0, new LinkedList<>());
      if (4 == myList.size())
        addSeed(myList.get(0), myList.get(1), myList.get(2), myList.get(3));
    }
  }

  public void addSeed(int voice, int ticks, int pitch, int width) {
    Seed mySeed = new Seed(voice, ticks, pitch, width);
    seedSet.add(mySeed);
  }

  public void addSeed(int voice, int ticks, int pitch) {
    addSeed(voice, ticks, pitch, ivory_width_default);
  }

  public NavigableSet<Relation> startPitches(Seed mySeed) {
    NavigableSet<Relation> navigableSet = new TreeSet<>();
    ScoreArray scoreArray = scoreModel.snapshot.scoreArray.extract(mySeed.scoreEntry.ticks(), mySeed.scoreEntry.ticks() + 1);
    ScoreImages scoreImages = new ScoreImages(scoreModel.myScore, scoreArray, null);
    Condition[] conditions = new Condition[] { Condition.Handling, Condition.Hovering, Condition.Crossing };
    Clef myClef = scoreImages.myScore.voices.get(mySeed.scoreEntry.voice()).clef;
    PitchRange pitchRange = scoreModel.clefBoundsModel.getPitchRange(myClef).intersect(mySeed.getPitchRange());
    for (int pitch : pitchRange) {
      scoreArray.set(mySeed.scoreEntry.voice(), 0, pitch, true);
      boolean myBoolean = true;
      ProjectionAttributes projectionAttributes = scoreModel.getProjectionAttributesCopy();
      for (Condition condition : conditions) {
        Projection projection = condition.getProjection(projectionAttributes);
        projection.update(scoreImages, 0, 1);
        myBoolean &= projection.pass(0);
        if (!myBoolean)
          break;
      }
      if (myBoolean)
        navigableSet.add(Relation.live(pitch));
    }
    return navigableSet;
  }

  public int maxLength(Seed mySeed) {
    return scoreModel.snapshot.scoreArray.freeFrom(mySeed.scoreEntry.voice(), mySeed.scoreEntry.ticks());
  }

  private int minMaxLength() {
    int min = maxLength(seedSet.iterator().next());
    for (Seed seed : seedSet)
      min = Math.min(min, maxLength(seed));
    return min;
  }

  @Override
  public boolean private_canStepForward() {
    return !seedSet.isEmpty(); // && 0 < freeAt(); ??? does not crash, but also does not help buttons to indicate in advance!
  }

  @Override
  public boolean advance() {
    // has not been tested
    boolean myBoolean = canStepForward();
    if (myBoolean)
      treadForward(Integer.MIN_VALUE, null);
    return myBoolean;
  }

  public int limit_ticks_temp; // this has to be on a real must set

  @Override
  public int getLimitTicks() {
    return limit_ticks_temp;
  }

  public int getFerry(Tower tower) { // ugly way of determining length of inserted melody. important: assumes melodies are all same length
    return tower.ticks_offset + tower.getTotalTicks() - seedSet.last().scoreEntry.ticks();
  }

  @Override
  public void stepForward_protected(int mouse_ticks, Integer max_iteration) {
    Vector<Contrapunct> vector = new Vector<>();
    Attributes attributes = new Attributes();
    if (stack_isEmpty()) {
      List<Set<Integer>> list = new ArrayList<>();
      for (Seed seed : seedSet) {
        Set<Integer> set = new HashSet<>();
        for (Relation relation : startPitches(seed))
          set.add(relation.integer0);
        list.add(set);
      }
      new Fortune(scoreModel.myScore.keySignature, list, Contrapunct.empty(seedSet.size(), attributes), vector);
    } else {
      Tower tower = stack_peek();
      KeySignature keySignature = tower.stackBuilder.scoreModel.myScore.keySignature;
      for (ScoreArray scoreArray : tower.myFilter) {
        Contrapunct contrapunct = new Contrapunct();
        for (Seed seed : seedSet)
          contrapunct.list
              .add(ScoreArrays.get(scoreArray, keySignature, seed.scoreEntry.voice(), seed.scoreEntry.ticks() - tower.ticks_offset, getFerry(tower)));
        vector.add(contrapunct);
      }
    }
    if (!vector.isEmpty()) {
      towerProgress(createTowerEvent(vector));
      int count = 0;
      continueComputing = true;
      while (continueComputing && vector.size() < abort_on && (max_iteration == null || count < max_iteration)
          && vector.get(0).list.get(0).ticks() < minMaxLength()) {
        int length = vector.get(0).list.get(0).ticks();
        final int ticks_offset = seedSet.first().scoreEntry.ticks();
        final int ticks_limit = seedSet.last().scoreEntry.ticks() + length + 1;
        Vector<Contrapunct> forward = new Vector<>();
        List<Map<ScoreArray, Lighthouse>> probeTower = new ArrayList<>(); // tries to save some computation time.
        for (@SuppressWarnings("unused")
        int __ : IntRange.positive(seedSet.size()))
          probeTower.add(new HashMap<>());
        for (Contrapunct contrapunct : vector) { // for each configuration
          ScoreArray scoreArrayCopy = scoreModel.snapshot.scoreArray.extract(ticks_offset, ticks_limit); // TODO TPF length might not be sufficient
          insertContrapunct(scoreArrayCopy, contrapunct, ticks_offset);
          List<Lighthouse> extension = new ArrayList<>();
          for (Seed seed : seedSet) {
            int beg = seed.scoreEntry.ticks() - ticks_offset + length - 1;
            ScoreArray probe = scoreArrayCopy.extract(beg, beg + 2);
            final Lighthouse lighthouse;
            if (probeTower.get(seed.ordinal).containsKey(probe)) {
              lighthouse = probeTower.get(seed.ordinal).get(probe);
            } else {
              limit_ticks_temp = ticks_offset + beg + 2;
              lighthouse = TowerEmitter.advance(this, probe, ticks_offset + beg, Arrays.asList(probe.extract(0, 1)));
              if (lighthouse != null)
                probeTower.get(seed.ordinal).put(probe, lighthouse);
            }
            if (lighthouse == null)
              break;
            extension.add(lighthouse);
          }
          if (extension.size() == seedSet.size()) {
            Map<PitchFlow, List<Set<Integer>>> flowMap = new EnumMap<>(PitchFlow.class);
            for (PitchFlow flow : PitchFlow.values())
              flowMap.put(flow, new LinkedList<>());
            for (Seed seed : seedSet) {
              for (PitchFlow flow : PitchFlow.values())
                flowMap.get(flow).add(new HashSet<>());
              for (ScoreArray scoreArray : extension.get(seed.ordinal).set) {
                Relation relation = scoreArray.getRelation0(seed.scoreEntry.voice(), 1);
                if (!relation.link.equals(Link.NADA))
                  if (relation.link.equals(Link.HOLD)) {
                    flowMap.get(PitchFlow.hold).get(seed.ordinal).add(null);
                  } else {
                    int pitch = scoreArray.getInteger(seed.scoreEntry.voice(), 1);
                    int delta = pitch - scoreArray.getInteger(seed.scoreEntry.voice(), 0);
                    PitchFlow flow = PitchFlow.delta2Flow.get(delta);
                    if (flow != null)
                      flowMap.get(flow).get(seed.ordinal).add(pitch);
                  }
              }
            }
            // ---
            for (PitchFlow flow : PitchFlow.values())
              new Fortune(scoreModel.myScore.keySignature, flowMap.get(flow), contrapunct, forward);
          }
        }
        if (forward.isEmpty())
          break;
        vector = forward;
        // towerProgress(createTowerEvent(myVector));
        ++count;
      }
      if (0 < count && !vector.isEmpty())
        pushVector(vector);
    }
  }

  private void pushVector(Vector<Contrapunct> vector) {
    int beg = seedSet.first().scoreEntry.ticks();
    int end = seedSet.last().scoreEntry.ticks() + vector.get(0).list.get(0).ticks();
    Set<ScoreArray> set = new HashSet<>();
    for (Contrapunct contrapunct : vector) {
      ScoreArray scoreArray = scoreModel.snapshot.scoreArray.extract(beg, end);
      insertContrapunct(scoreArray, contrapunct, beg);
      set.add(scoreArray);
    }
    Tower tower = new Tower(this, beg, scoreModel.snapshot.scoreArray.extract(beg, end), set, true);
    stack_push(tower);
  }

  private void insertContrapunct(ScoreArray scoreArray, Contrapunct contrapunct, int beg) {
    for (Seed seed : seedSet)
      scoreArray.set(seed.scoreEntry.voice(), seed.scoreEntry.ticks() - beg, contrapunct.list.get(seed.ordinal));
  }

  private TowerEvent createTowerEvent(Vector<Contrapunct> vector) {
    return new TowerEvent( //
        new IntRange(seedSet.first().scoreEntry.ticks(), seedSet.last().scoreEntry.ticks() + vector.get(0).list.get(0).ticks()), //
        null, // PitchOptions missing !?
        vector.size()); //
  }

  public boolean configuration_mode() {
    return !isComputing && stack_isEmpty();
  }

  public boolean finishRequest(int voice, int ticks) {
    if (!isComputing && !stack_isEmpty()) {
      Tower tower = stack_peek();
      int length = getFerry(tower);
      Seed seedSelected = null;
      for (Seed seed : seedSet)
        if (seed.scoreEntry.voice() == voice && seed.scoreEntry.ticks() <= ticks && ticks < seed.scoreEntry.ticks() + length) {
          seedSelected = seed;
          break;
        }
      if (seedSelected != null) {
        Score score = scoreModel.myScore;
        ScoreArray scoreArray = tower.getSelectedArray();
        List<Note> list = ScoreArrays.get(scoreArray, score.keySignature, voice, seedSelected.scoreEntry.ticks() - tower.ticks_offset, length).list;
        if (3 < list.size()) {
          // ???
          // Torrent myTorrent = myScore.myRepertoire.appendEmpty();
          // myTorrent.myList.addAll(myList);
          // for (Seed mySeed : mySeedSet)
          // myTorrent.myAttributes.mySortedSet.add(myScore.myDivision.modMeasure(mySeed.myScoreEntry.ticks));
          // mySeedSet.clear();
          // finalizeStack();
          return true;
        }
      }
    }
    return false;
  }

  @Override
  public void clearBuilderConfiguration() {
    seedSet.clear();
  }

  @Override
  protected Set<Condition> getDefault() {
    return EnumSet.of(Condition.Tracking, Condition.Crossing, Condition.Handling, Condition.Hovering);
  }

  @Override
  public Set<Condition> getUseless() {
    return EnumSet.of( //
        Condition.Order1Div, //
        Condition.Super1Set, //
        // Condition.Bounding, //
        Condition.Stalemate, Condition.Exchange //
    );
  }

  @Override
  public void stack_manifest(Manager manager, String string) {
    manager.setProperty(string + ".Seeds", "" + seedSet.size());
    for (Seed seed : seedSet)
      manager.setProperty(string + ".Seed." + seed.ordinal, //
          "" + Arrays.asList(seed.scoreEntry.voice(), seed.scoreEntry.ticks(), seed.pitch, seed.pitch_width));
  }

  public Set<Integer> getExtraTicks() {
    Set<Integer> set = new HashSet<>();
    if (!seedSet.isEmpty())
      set.addAll(new IntRange( //
          seedSet.first().scoreEntry.ticks(), //
          seedSet.last().scoreEntry.ticks() + minMaxLength()).toList());
    return set;
  }
}
