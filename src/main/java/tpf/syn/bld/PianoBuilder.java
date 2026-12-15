// code by jph
package tpf.syn.bld;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import ch.alpine.bridge.midi.Midi;
import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.ScoreJoint;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.mid.MidiLive;
import sys.dat.Manager;
import sys.mat.IntRange;
import tpf.HcSvntDracones;
import tpf.cfg.TpfLocal;
import tpf.eng.mod.ScoreModel;
import tpf.plg.key.KeyboardSubscriber;
import tpf.prj.bas.Condition;
import tpf.syn.Tower;
import tpf.syn.ins.PianoSpice;

public class PianoBuilder extends StackBuilder {
  // @Deprecated
  // public final boolean with_metronome = true;
  private int limit_ticks;
  KeyboardSubscriber keyboardSubscriber = new KeyboardSubscriber() {
    @Override
    public void pitchPressed(List<Relation> list) {
      if (!stack_isEmpty())
        insert(list);
    }

    @Override
    public void pitchLifted(int pitch, int duration_ms) {
      // n.a.
    }

    @Override
    public void backwards() {
      stepBack();
    }
  };
  /** map serves as undo stack */
  public SortedMap<Integer, UndoInfo> sortedMap = new TreeMap<>(); // this should not be public
  public final PianoSpice pianoSpice = new PianoSpice();

  public PianoBuilder(ScoreModel scoreModel) {
    super(scoreModel);
    String string = getClass().getSimpleName();
    pianoSpice.nudepth = scoreModel.manager.getInteger(string + ".Nudepth", pianoSpice.nudepth);
    scoreModel.keyboardModel.keyboardSubscribers.add(keyboardSubscriber);
    spiceList.add(pianoSpice);
  }

  @Override
  public boolean private_canStepForward() {
    return stack_isEmpty();
  }

  @Override
  int getLimitTicks() {
    return limit_ticks;
  }

  @Override
  public void stepForward_protected(int mouse_ticks, Integer max_iteration) {
    if (max_iteration != null)
      new RuntimeException("max_iteration != null").printStackTrace();
    // ---
    pianoSpice.setColumn(mouse_ticks); // handles extra ticks set
    limit_ticks = mouse_ticks + 2 + pianoSpice.nudepth;
    // ---
    if (!stack_isEmpty() || !(limit_ticks <= scoreModel.snapshot.scoreArray.ticks()))
      throw new RuntimeException("stack should be empty! or " + (limit_ticks <= scoreModel.snapshot.scoreArray.ticks()));
    ScoreJoint myScoreJoint = new ScoreJoint1(scoreModel.snapshot.scoreArray, mouse_ticks - 1, mouse_ticks + 1);
    // in case of "all hold" the configuration does not change
    scoreModel.keyboardModel.setJoint1(myScoreJoint.navigableMap.get(mouse_ticks));
    // ---
    ScoreArray scoreArrayCopy = scoreModel.snapshot.scoreArray.extract(mouse_ticks, limit_ticks); // number of ticks = 2
    System.out.println(scoreArrayCopy);
    Lighthouse lighthouse = TowerEmitter.advance(this, scoreArrayCopy, mouse_ticks, Arrays.asList(scoreArrayCopy.extract(0, 1)));
    if (lighthouse != null) {
      Tower tower = lighthouse.towerUpgrade(this);
      Set<Relation> allowedPitches = new HashSet<>();
      // for (List<NavigableSet<Relation>> myList : myTower.myPitchOptions.myVariations)
      // if (1 < myList.size()) // does not always have element 1
      // myAllowedPitches.addAll(myList.get(1));
      // add pitches from existing notes
      for (int voice : IntRange.positive(scoreArrayCopy.voices())) {
        allowedPitches.addAll(tower.pitchOptions.getVariations(voice, 1)); // line is consolidation from above
        allowedPitches.add(scoreArrayCopy.getRelation0(voice, 1));
      }
      allowedPitches.remove(Relation.nada);
      scoreModel.keyboardModel.setAllowedRelation(allowedPitches);
      stack_push(tower);
    } else {
      resetKeyboardHistory();
      stackChanged();
      scoreModel.towerModel.deinstalledTower(); // signal rating row that no tower
    }
  }

  @Override
  public boolean stepBack() {
    boolean myBoolean = super.stepBack();
    if (myBoolean) {
      if (sortedMap.isEmpty()) {
        clearConfiguration();
      } else {
        int ticks_offset = sortedMap.lastKey();
        UndoInfo undoInfo = sortedMap.remove(ticks_offset);
        System.out.println("undo " + undoInfo.joint.getList());
        new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play( //
            undoInfo.joint.backwards(), //
            scoreModel.audioModel.getNormalVelocity(), //
            HcSvntDracones.getVirtualStudio().getDefaultChannel());
        // fireChange calls are not yet minimal
        scoreModel.installScoreArray(ticks_offset, undoInfo.scoreArray);
        stepForward(ticks_offset, null);
      }
    }
    return myBoolean;
  }

  private void resetKeyboardHistory() {
    if (!sortedMap.isEmpty()) {
      int ticks_offset = sortedMap.lastKey();
      UndoInfo undoInfo = sortedMap.remove(ticks_offset);
      for (Relation relation : undoInfo.joint) {
        Integer myInteger = relation.pitchPost();
        if (myInteger != null)
          new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play( //
              Relation.kill(myInteger), //
              Midi.NOTEOFF_VELOCITY_DEFAULT, //
              HcSvntDracones.getVirtualStudio().getDefaultChannel());
      }
    }
    scoreModel.keyboardModel.clearPressedAndJoint();
    scoreModel.keyboardModel.setAllowedRelation(null);
    sortedMap.clear();
  }

  @Override
  public boolean clearStack() {
    if (!stack_isEmpty()) {
      resetKeyboardHistory();
      return super.clearStack();
    }
    return false;
  }

  @Override
  public boolean advance() {
    boolean myBoolean = !stack_isEmpty();
    if (myBoolean)
      insert(null);
    return myBoolean;
  }

  /** requires that stack is installed
   * 
   * @param collection can be null or empty, otherwise only solutions with relations in myCollection are filtered */
  private void insert(Collection<Relation> collection) {
    Tower tower = stack_peek();
    // ---
    // {
    // // int a = myScoreModel.myAudioModel.metronome;
    // Division division = scoreModel.myScore.division;
    // int div = division.depthAt(tower.ticks_offset + 1);
    // // if (div < myDivision.maxDepth) // omit ticks at lowest level
    // if (div < scoreModel.audioModel.metronome) // div < 0
    // scoreModel.metronome.playDivision(div);
    // }
    // ---
    // TODO TPF in order for previous pitch filters to have effect -> this is not easy as scoreSnapshot is basis for continuation...
    // possibly have to
    if (collection != null && !collection.isEmpty()) {
      System.out.println("check collection " + collection);
      System.out.println("before " + tower.getFinalListSize() + " " + tower.getFilterSize());
      int count = 0;
      for (ScoreArray scoreArray : tower.getFinalList()) {
        boolean accept = false;
        for (int voice : IntRange.positive(scoreModel.myScore.voices())) {
          Relation relation = scoreArray.getRelation0(voice, 1);
          accept |= collection.contains(relation); // ??? logic is now broken, because accept can already be true!!!
          if (accept)
            break;
        }
        // if (!accept)
        // System.out.println("blocked");
        tower.blockExtern[count] = !accept;
        ++count;
      }
      tower.updateFilter();
      tower = tower.createFromFilter();
      System.out.println("after " + tower.getFinalListSize() + " " + tower.getFilterSize());
    }
    // ---
    UndoInfo undoInfo = new UndoInfo();
    ScoreJoint scoreJoint = new ScoreJoint1(tower.getSelectedArray(), 0, 2);
    // scorejoint does not always have an entry at ticks 1, for instance when all notes are held
    if (scoreJoint.navigableMap.containsKey(1)) {
      Joint joint = scoreJoint.navigableMap.get(1);
      undoInfo.joint = joint;
      // System.out.println("inse " + myJoint.myList);
      new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play( //
          joint, //
          scoreModel.audioModel.getNormalVelocity(), //
          HcSvntDracones.getVirtualStudio().getDefaultChannel());
    }
    // ---
    // System.out.println(myTower.ticks_offset + " -> HAS WHAT:\n" + myTower.myScoreArrayCopy);
    undoInfo.scoreArray = tower.scoreArrayCopy;
    sortedMap.put(tower.ticks_offset, undoInfo);
    // ---
    // BEGIN: Korean termination
    // myScoreModel.install(myTower);
    // finalizeStack();
    // stepForward(myTower.ticks_offset + myTower.myScoreArrayCopy.ticks - 1, null);
    // END: PREVIOUS TERMINATION
    // ---
    // BEGIN: Singaporean termination
    scoreModel.towerModel.myTowerMap.clear();
    scoreModel.installScoreArray(tower.ticks_offset, tower.getSelectedArray().extract(0, 2));
    // ---
    final Tower myFinal = tower;
    scoreModel.towerModel.towerSubscribers.forEach(myTowerSubscriber -> myTowerSubscriber.installedTower(myFinal));
    myStack_clear();
    stepForward(tower.ticks_offset + 1, null);
    // END: Singaporean termination
  }

  @Override
  public void clearBuilderConfiguration() {
    // intended only for human configurable parameters
    // TODO TPF this is called when undo at far left, but not for trashbin?
    scoreModel.keyboardModel.clearPressedAndJoint();
    scoreModel.keyboardModel.setAllowedRelation(null);
  }

  @Override
  public void stack_manifest(Manager manager, String string) {
    manager.setProperty(string + ".Nudepth", "" + pianoSpice.nudepth);
  }

  @Override
  protected final Set<Condition> getDefault() {
    return EnumSet.of( //
        // Condition.Order0Mod,
        Condition.Order0Raw, //
        Condition.Hovering, Condition.Handling); // not sure what best default is
  }

  @Override
  public Set<Condition> getUseless() {
    return EnumSet.of( //
        Condition.Super1Set, //
        Condition.Contains, // , Condition.Pitching
        Condition.Stalemate, Condition.Exchange //
    ); // previously there was Condition.TRACKING in here !?
  }
}
