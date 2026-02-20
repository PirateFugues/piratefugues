// code by jph
package usr.pub.sch;

import java.util.EnumSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;
import java.util.stream.Collectors;

import ch.alpine.sonata.Harmony;
import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.prj.bol.BooleanProjection;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreOps;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Round;
import sys.dat.Manager;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.can.Canon;
import tpf.eng.mod.ScoreModel;
import tpf.prj.JointProjection;
import tpf.prj.TrackingProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import usr.dat.sum.CanonConstants;

class SchemelliStats {
  static final Manager manager = LocalStatic.INSTANCE.getUserManager(SchemelliStats.class);
  static final Musedata smellis = Musedatas.of("Schemelli_Transcriptions");
  // ---
  final KeySignature keySignature;

  public SchemelliStats(KeySignature keySignature, Canon myCanon) {
    this.keySignature = keySignature;
    Set<Harmony> myHarmonySet = EnumSet.of(Harmony.SUB1, Harmony.DOM0, Harmony.DOM1);
    Set<Natur> myNaturSet = myHarmonySet.stream() //
        .map(myHarmony -> Natur.fromPitch(keySignature.tonic() + myHarmony.tonic())) //
        .collect(Collectors.toCollection(() -> EnumSet.noneOf(Natur.class)));
    Conditioner.quickStaticBuild( //
        EnumSet.of(KeyMode.IONIAN, KeyMode.AEOLIAN, KeyMode.DORIAN), //
        myNaturSet, //
        myCanon.musedataSet);
    // ---
  }

  void feed(Tag tag, Score myScore) {
    if (myScore.keySignature != keySignature)
      throw new RuntimeException("keysign mismatch");
    // ---
    Manager myManager2 = new Manager();
    ScoreModel myScoreModel = new ScoreModel(myManager2, myScore, Condition.scoremodelDefault);
    myScoreModel.fireChange(0, myScore.ticks());
    // Condition[] myCS = ;
    for (Condition myCondition : //
    new Condition[] {
        // Condition.Order0Mod,
        Condition.Order0Raw, Condition.Order1Div }) {
      Projection myProjection = myScoreModel.conditionMap.get(myCondition);
      JointProjection myJointProjection = (JointProjection) myProjection;
      int oks = (int) myJointProjection.navigableMap.values().stream().filter(i -> i != 0).count();
      final String myKey = tag.title + "." + myCondition;
      Scalar fraction = Rational.of(oks, myJointProjection.navigableMap.size());
      // TODO TPF convert to % then round
      int myInt = Round.intValueExact(fraction.multiply(RealScalar.of(100)));
      System.out.println(myKey + "=" + myInt);
      manager.setProperty(myKey, myInt);
      // myM
      // System.out.println(oks+"/"+myOrder0ModProjection.myNavigableMap.size());
    }
    {
      final Condition myCondition = Condition.Tracking;
      Projection myProjection = myScoreModel.conditionMap.get(myCondition);
      TrackingProjection myTrackingProjection = (TrackingProjection) myProjection;
      {
        NavigableMap<ScoreEntry, Integer> map = myTrackingProjection.navigableMap;
        int oks = (int) (map.values().stream().filter(v -> v != 0).count());
        final String myKey = tag.title + "." + myCondition;
        Scalar fraction = Rational.of(oks, map.size());
        int myInt = Round.intValueExact(fraction.multiply(RealScalar.of(100)));
        System.out.println(myKey + "=" + myInt);
        manager.setProperty(myKey, myInt);
      }
    }
    myScoreModel.destroy();
    manager.manifest(); //
  }

  void hasAcciaccatura() {
    final List<Tag> myList = smellis.getTagList();
    for (Tag tag : myList) {
      Score score = TagIO.read(tag);
      for (Voice myVoice : score.voices) {
        if (myVoice.shake.values().contains(Ornament.DOWN_ACCIACCATURA) || //
            myVoice.shake.values().contains(Ornament.UP_ACCIACCATURA)) {
          System.out.println(tag);
        }
      }
    }
  }

  static void handling() {
    final List<Tag> myList = smellis.getTagList();
    for (Tag tag : myList) {
      Score score = TagIO.read(tag);
      BooleanProjection myBooleanProjection = (BooleanProjection) Condition.Handling.getProjection();
      ScoreImages myScoreImages = ScoreImages.create(score, ScoreOps.create(score), 0);
      myBooleanProjection.update(myScoreImages);
      int size = myBooleanProjection.navigableMap.size();
      if (size == 0)
        System.out.println(tag.title.substring(4)); // + " " + size
    }
  }

  static void prepare() {
    Canon myCanon;
    // myCanon = Canon.load("Voices4Tiny");
    myCanon = Canon.load(CanonConstants.Voices4Bach);
    final KeySignature keySignature = KeySignature.Eb;
    SchemelliStats mySchemelliStats = new SchemelliStats(keySignature, myCanon);
    final List<Tag> myList = smellis.getTagList();
    for (Tag tag : myList) {
      Score score = TagIO.read(tag);
      if (score.keySignature == mySchemelliStats.keySignature)
        mySchemelliStats.feed(tag, score);
    }
  }
}
