// code by jph
package tpf.syn.bld;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.sonata.Clef;
import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Pitch;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.jnt.JointDecomposition;
import ch.alpine.sonata.jnt.ScoreJoint1;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.utl.Shuffler;
import ch.alpine.sonata.utl.TpfStatics;
import ch.alpine.tensor.ext.Integers;
import sys.mat.IntRange;
import sys.mat.IntegerMath;
import tpf.cfg.GlobalSwitch;
import tpf.eng.mod.ScoreModel;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;

interface ScoreArrayListener {
  boolean permitted(int voice, int ticks, int pitch);

  void next(ScoreArray scoreArray, Joint joint);
}

class CoreEmitter {
  private final StackBuilder stackBuilder; // was only introduced for bounds
  protected final TowerInstruction towerInstruction;
  protected final int ticks_offset;
  protected final int voices;
  private final boolean insert_lo;
  protected final ScoreModel scoreModel;
  protected final Set<Condition> conditionSet = EnumSet.noneOf(Condition.class);
  protected final Set<Condition> conditionPre = EnumSet.noneOf(Condition.class);
  private final Clef[] clefs;

  protected CoreEmitter(StackBuilder stackBuilder, int ticks_offset) {
    this.stackBuilder = stackBuilder;
    scoreModel = stackBuilder.scoreModel;
    towerInstruction = stackBuilder.getTowerInstructions(ticks_offset);
    voices = scoreModel.myScore.voices();
    this.ticks_offset = ticks_offset;
    conditionSet.addAll(stackBuilder.conditionSet);
    for (Condition condition : stackBuilder.getUseless())
      if (conditionSet.remove(condition))
        throw new RuntimeException("condition " + condition + " is marked as superflous");
    /** ORDER0RAW valid implies ORDER0MOD valid */
    // if (myConditionSet.contains(Condition.Order0Raw))
    // myConditionSet.remove(Condition.Order0Mod);
    conditionPre.addAll(conditionSet);
    conditionPre.remove(Condition.Tracking);
    insert_lo = stackBuilder.insert_lo;
    clefs = new Clef[voices];
    for (int c0 : IntRange.positive(voices))
      clefs[c0] = scoreModel.myScore.voices.get(c0).clef;
  }

  /** iterate filters for order1 joint permutations that are supersets to the existing score
   * 
   * @param scoreArray has width == 2 */
  protected Set<ScoreArray> iterate(ScoreArray scoreArray, final int pos0_local, final int pos1_local) {
    Integers.requireEquals(scoreArray.ticks(), 2);
    final Set<ScoreArray> set = new HashSet<>();
    // design is questionable but at least contained in this file
    final ScoreArrayListener scoreArrayListener = new ScoreArrayListener() {
      PitchRange[] pos0Range = new PitchRange[scoreArray.voices()];
      PitchRange[] pos1Range = new PitchRange[scoreArray.voices()];
      {
        for (int voice : IntRange.positive(scoreArray.voices())) {
          pos0Range[voice] = stackBuilder.getRange(voice, ticks_offset + pos0_local);
          pos1Range[voice] = stackBuilder.getRange(voice, ticks_offset + pos1_local);
        }
      }

      @Override
      public boolean permitted(int voice, int ticks, int pitch) {
        // int local = ticks_offset + (ticks == 0 ? pos0_local : pos1_local);
        // PitchRange myPitchRange = myStackBuilder.getRange(voice, local);
        // return myPitchRange.closed().contains(pitch);
        return ticks == 0 ? pos0Range[voice].isInside(pitch) : pos1Range[voice].isInside(pitch);
      }

      @Override
      public void next(ScoreArray scoreArray, Joint joint) {
        ScoreImages scoreImages = new ScoreImages(scoreModel.myScore, scoreArray, //
            List.of(ticks_offset + pos0_local, ticks_offset + pos1_local));
        boolean myBoolean = true;
        final ProjectionAttributes projectionAttributes = scoreModel.getProjectionAttributesCopy();
        for (Condition condition : conditionPre) {
          Projection projection = condition.getProjection(projectionAttributes);
          projection.update(scoreImages, 0, scoreArray.ticks());
          myBoolean &= 0 < pos0_local || projection.pass(0); // if pos0 == 0 => first column get's checked
          myBoolean &= projection.pass(1);
          if (!myBoolean)
            break;
        }
        if (myBoolean) {
          if (GlobalSwitch.GLOBAL.debugFeaturesOn)
            for (Condition condition : new Condition[] { //
                Condition.Order1Div
                // , Condition.Bounding
            }) { // contains might fail, because of voices_used
              myBoolean = true;
              Projection projection = condition.getProjection(projectionAttributes);
              projection.update(scoreImages, 0, scoreArray.ticks());
              myBoolean &= 0 < pos0_local || projection.pass(0); // if pos0 == 0 => first column get's checked
              myBoolean &= projection.pass(1);
              if (!myBoolean) {
                System.out.println(scoreArray);
                // ignore this message if existing voices already violate bounding
                throw new RuntimeException(condition + " fails despite construction");
              }
            }
          set.add(scoreArray);
        }
      }
    };
    // ---
    CoreImplant coreImplant = new CoreImplant(scoreArray, pos0_local, pos1_local, scoreArrayListener);
    final int division = scoreModel.myScore.division.depthAt(ticks_offset + pos1_local);
    coreImplant.attemptAll(division); // test suggestions from DB and implement is possible
    coreImplant.attemptHold(); // check if possible to hold sound, if so, implement solution
    return set;
  }

  class CoreImplant {
    ScoreArray scoreArray;
    final ScoreArrayListener scoreArrayListener;
    // TODO TPF should be of type NATUR
    Integer[] natur0 = new Integer[voices];
    Integer[] natur1 = new Integer[voices];
    boolean[] free0 = new boolean[voices];
    boolean[] free1 = new boolean[voices];
    Boolean[] hit1 = new Boolean[voices];
    boolean[] canInsert0 = new boolean[voices];
    boolean[] canInsert1 = new boolean[voices];
    boolean[] mustHold1 = new boolean[voices];
    Relation[] relationFixed = new Relation[voices];
    final int voices_min_final;
    final int voices_max_final;
    final int voices_variable;
    final JointDecomposition jointDecomposition;

    CoreImplant(ScoreArray scoreArray, final int pos0_local, final int pos1_local, ScoreArrayListener scoreArrayListener) {
      this.scoreArray = scoreArray;
      this.scoreArrayListener = scoreArrayListener;
      int voices_min = 0;
      int voices_max = voices;
      // ---
      final Joint joint = ScoreJoint1.getJoint1At(scoreArray, 1);
      // ---
      for (int voice : IntRange.positive(voices)) {
        Integer myInt0 = scoreArray.getInteger(voice, 0); // hit does not matter
        natur0[voice] = myInt0 == null ? null : TpfStatics.mod12(myInt0); // myScoreArray.getNatur(voice, 0); // 0, 1, ... 11
        Pitch myPitch1 = scoreArray.getPitch(voice, 1);
        if (myPitch1 != null) {
          natur1[voice] = TpfStatics.mod12(myPitch1.pitch()); // 0, 1, ... 11
          hit1[voice] = myPitch1.isHits();
        }
        // ---
        free0[voice] = natur0[voice] == null;
        free1[voice] = natur1[voice] == null;
        // ---
        canInsert0[voice] = towerInstruction.getInstruction(voice, pos0_local).canInsertInteger() && pos0_local == 0 && insert_lo;
        canInsert1[voice] = towerInstruction.getInstruction(voice, pos1_local).canInsertInteger();
        mustHold1[voice] = towerInstruction.getInstruction(voice, pos1_local).insertedMustHold(); // MUST HOLD inserted note (or leave vacant, i.e. rest is
                                                                                                  // also ok)
        boolean myVoiceFree_voice = free0[voice] && free1[voice] && !canInsert0[voice] && !canInsert1[voice];
        if (myVoiceFree_voice) {
          relationFixed[voice] = Relation.nada;
          --voices_max;
        }
        Relation myRelation = joint.get(voice);
        if (myRelation.isComplete())
          relationFixed[voice] = myRelation;
        // ---
        if (myInt0 != null || myPitch1 != null) // not elegant
          ++voices_min;
      }
      // TODO TPF also use lower bound for number of voices
      // TODO TPF natur After does not yet work
      voices_min_final = voices_min;
      voices_max_final = voices_max;
      // ---
      jointDecomposition = new JointDecomposition(new Joint( //
          joint.stream() //
              .filter(Relation::nonNada) //
              .map(Relation::mod12) //
              .sorted()));
      voices_variable = voices_max_final - jointDecomposition.complete.size();
    }

    void attemptAll(int division) {
      Conditioner.getInstance().getOrder1DivBase() //
          .superStreamRinging(division, getVoiceRange(), jointDecomposition) //
          .forEach(this::attempt);
    }

    IntRange getVoiceRange() {
      return new IntRange(voices_min_final, voices_max_final + 1); // closed interval
    }

    void attempt(final Joint trunk) {
      List<Relation> list = new LinkedList<>(jointDecomposition.complete);
      Joint joint = new Joint(trunk.stream() // remove all complete relations
          .filter(relation -> !list.remove(relation)));
      if (!list.isEmpty())
        throw new RuntimeException();
      // ---
      joint = new Joint(Stream.concat( //
          joint.stream(), //
          new IntRange(joint.size(), voices_variable).stream() //
              .mapToObj(voice -> Relation.nada))); // pad joint with nada
      // for (int c0 = myJoint.size(); c0 < voices_variable; ++c0)
      // myJoint.myList.add(Relation.nada); // pad joint with nada
      // ---
      Integers.requireEquals(joint.size(), voices_variable);
      for (List<Integer> order : Shuffler.get(voices_variable)) { // all permutations
        // Joint myPermute = new Joint(); // could uniquify here first before recurring on duplicate instances
        List<Relation> permute = new ArrayList<>();
        boolean myBoolean = true;
        int count = 0;
        for (int voice = 0; voice < voices; ++voice) {
          final Relation relation;
          if (relationFixed[voice] != null)
            relation = relationFixed[voice];
          else {
            relation = joint.get(order.get(count));
            ++count;
            switch (relation.link) {
            case NADA:
              myBoolean &= free0[voice] && free1[voice];
              break;
            case HOLD: // cover 2
              myBoolean &= (free0[voice] && canInsert0[voice]) || integerEqualsInt(natur0[voice], relation.integer0); // canInsertInteger in null OR
                                                                                                                      // already features joint
                                                                                                                      // relation
              myBoolean &= (free1[voice] && canInsert1[voice]) || integerEqualsInt(natur1[voice], relation.integer0);
              if (!free0[voice] && !free1[voice]) // special condition if both voices occupied (these lines were added very late in development, because
                                                  // ORDER1DIV was unnecessarily violated)
                myBoolean &= !hit1[voice];
              break;
            case JUMP: // cover 2
              myBoolean &= (free0[voice] && canInsert0[voice]) || integerEqualsInt(natur0[voice], relation.integer0);
              myBoolean &= (free1[voice] && canInsert1[voice]) || //
                  integerEqualsInt(natur1[voice], TpfStatics.mod12(relation.integer0 + relation.integer1));
              if (!free0[voice] && !free1[voice]) // special condition if both voices occupied
                myBoolean &= hit1[voice] && scoreArray.getInteger(voice, 0) + relation.integer1 == scoreArray.getInteger(voice, 1);
              else if (!free0[voice] && free1[voice]) {
                int pitch1 = scoreArray.getInteger(voice, 0) + relation.integer1;
                PitchRange myPitchRange = scoreModel.clefBoundsModel.getPitchRange(clefs[voice]);
                myBoolean &= myPitchRange.isInside(pitch1); // clefs[voice].lower(transpose) <= pitch1 && pitch1 <= clefs[voice].upper(transpose);
              } else if (free0[voice] && !free1[voice]) {
                int pitch0 = scoreArray.getInteger(voice, 1) - relation.integer1;
                PitchRange myPitchRange = scoreModel.clefBoundsModel.getPitchRange(clefs[voice]); // clefs[voice].getPitchRange().compensate(transpose);
                myBoolean &= myPitchRange.isInside(pitch0); // clefs[voice].lower(transpose) <= pitch0 && pitch0 <= clefs[voice].upper(transpose);
              }
              myBoolean &= !free1[voice] || !mustHold1[voice];
              break;
            case KILL:
              myBoolean &= (free0[voice] && canInsert0[voice]) || integerEqualsInt(natur0[voice], relation.integer0);
              myBoolean &= free1[voice];
              myBoolean &= !mustHold1[voice];
              break;
            case LIVE:
              myBoolean &= free0[voice];
              myBoolean &= (free1[voice] && canInsert1[voice]) || integerEqualsInt(natur1[voice], relation.integer0);
              myBoolean &= !free1[voice] || !mustHold1[voice];
              break;
            }
            if (!myBoolean)
              break;
          }
          permute.add(relation);
        }
        if (myBoolean)
          implement(scoreArray, new Joint(permute), 0, scoreArrayListener);
      }
    }

    void attemptHold() {
      boolean myBoolean = true;
      for (int voice : IntRange.positive(voices)) {
        myBoolean &= hit1[voice] == null || !hit1[voice]; // @pos1 either nada or no hit
        myBoolean &= (free0[voice] && free1[voice]) || !free1[voice] || canInsert1[voice]; // either all rests OR @pos1 sth OR @pos1 canInsert
      }
      if (myBoolean) {
        implement(scoreArray, //
            new Joint(IntRange.positive(voices).stream() //
                .mapToObj(voice -> free0[voice] ? Relation.nada : Relation.hold(scoreArray.getInteger(voice, 0)))), //
            0, scoreArrayListener);
        // Joint myJoint = new Joint();
        // for (int voice : new IntRange(voices))
        // if (myFree0[voice])
        // myJoint.myList.add(Relation.nada);
        // else
        // myJoint.myList.add(Relation.hold(myScoreArray.getInteger(voice, 0)));
        // implement(myScoreArray, myJoint, 0, myScoreArrayListener);
      }
    }
  }

  private static boolean integerEqualsInt(Integer myInteger, int myInt) {
    return myInteger != null && myInteger.equals(myInt);
  }

  /** iteration that sequentially fills myScoreArray with relations in myJoint in column pos0
   * 
   * @param scoreArray
   * @param joint
   * @param voice
   * @param pos0 */
  private void implement(ScoreArray scoreArray, Joint joint, int voice, ScoreArrayListener scoreArrayListener) {
    scoreArray = scoreArray.completeClone(); // clones myScoreArray
    if (voice < joint.size()) { // if not yet all voices assigned, proceed from top-bottom, else end recursion
      final Integer myI0 = scoreArray.getInteger(voice, 0);
      final Integer myI1 = scoreArray.getInteger(voice, 1);
      boolean myB0 = myI0 == null;
      boolean myB1 = myI1 == null;
      Relation relation = joint.get(voice);
      switch (relation.link) {
      case NADA: // DONE
        implement(scoreArray, joint, voice + 1, scoreArrayListener);
        break;
      case HOLD: // DONE
        if (myB0 && myB1) { // both spots free
          for (int pitch : getPitchList(voice, relation.integer0)) {
            if (scoreArrayListener.permitted(voice, 0, pitch) && //
                scoreArrayListener.permitted(voice, 1, pitch)) {
              scoreArray.set(voice, 0, pitch, true);
              scoreArray.set(voice, 1, pitch, false);
              implement(scoreArray, joint, voice + 1, scoreArrayListener);
            }
          }
        } else {
          if (myB0) { // take pitch from 2nd spot into 1st spot
            scoreArray.set(voice, 0, myI1, true); // myScoreArray.getInteger(voice, 1)
            scoreArray.set(voice, 1, myI1, false); // myScoreArray.getInteger(voice, 1)
          }
          if (myB1) // take pitch from 1st spot into 2nd spot
            scoreArray.set(voice, 1, myI0, false); // myScoreArray.getInteger(voice, 0)
          implement(scoreArray, joint, voice + 1, scoreArrayListener);
        }
        break;
      case JUMP: // DONE
        if (myB0 && myB1) { // both spots free
          for (int pitch : getPitchListJump(voice, relation.integer0, relation.integer1)) {
            if (scoreArrayListener.permitted(voice, 0, pitch) && //
                scoreArrayListener.permitted(voice, 1, pitch + relation.integer1)) {
              scoreArray.set(voice, 0, pitch, true);
              scoreArray.set(voice, 1, pitch + relation.integer1, true);
              implement(scoreArray, joint, voice + 1, scoreArrayListener);
            }
          }
        } else {
          if (myB0 && scoreArrayListener.permitted(voice, 0, myI1 - relation.integer1)) {
            scoreArray.set(voice, 0, myI1 - relation.integer1, true); // might violate bounds
            implement(scoreArray, joint, voice + 1, scoreArrayListener);
          } else //
          if (myB1 && scoreArrayListener.permitted(voice, 1, myI0 + relation.integer1)) {
            scoreArray.set(voice, 1, myI0 + relation.integer1, true);
            implement(scoreArray, joint, voice + 1, scoreArrayListener);
          } else
            implement(scoreArray, joint, voice + 1, scoreArrayListener);
        }
        break;
      case KILL: // DONE
        if (myB0)
          for (int pitch : getPitchList(voice, relation.integer0)) {
            if (scoreArrayListener.permitted(voice, 0, pitch)) {
              scoreArray.set(voice, 0, pitch, true);
              implement(scoreArray, joint, voice + 1, scoreArrayListener);
            }
          }
        else
          implement(scoreArray, joint, voice + 1, scoreArrayListener);
        break;
      case LIVE: // DONE
        if (myB1)
          // for (int pitch : getPitchList(voice, myRelation.myInteger0)) {
          for (int pitch : getPitchList(voice, relation.integer0)) {
            if (scoreArrayListener.permitted(voice, 1, pitch)) {
              scoreArray.set(voice, 1, pitch, true);
              implement(scoreArray, joint, voice + 1, scoreArrayListener);
            }
          }
        else
          implement(scoreArray, joint, voice + 1, scoreArrayListener);
        break;
      }
    } else
      scoreArrayListener.next(scoreArray, joint);
  }

  private List<Integer> getPitchList(final int voice, final int pitch1) {
    List<Integer> list = new LinkedList<>();
    PitchRange pitchRange = scoreModel.clefBoundsModel.getPitchRange(clefs[voice]);
    int lo = IntegerMath.findMin(pitch1, 12, pitchRange.min());
    int hi = StaticHelper.findMax(pitch1, 12, pitchRange.max() - 1);
    for (int pitch = lo; pitch <= hi; pitch += 12)
      list.add(pitch);
    return list;
  }

  private List<Integer> getPitchListJump(int voice, int pitch1, int delta) {
    Collection<Integer> collection = getPitchList(voice, pitch1);
    return getPitchList(voice, pitch1 + delta).stream() //
        .map(pitch -> pitch - delta) //
        .filter(collection::contains) //
        .collect(Collectors.toList());
  }
}
