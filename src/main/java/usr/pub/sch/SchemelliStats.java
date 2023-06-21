// code by jph
package usr.pub.sch;

import java.util.EnumSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;
import java.util.stream.Collectors;

import ch.alpine.tensor.RationalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Round;
import eng.Harmony;
import eng.KeyMode;
import eng.KeySignature;
import eng.Natur;
import eng.Ornament;
import eng.ScoreEntry;
import eng.Voice;
import tpf.Manager;
import tpf.cfg.LocalStatic;
import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.ScoreArrays;
import tpf.prj.BooleanProjection;
import tpf.prj.JointProjection;
import tpf.prj.Projection;
import tpf.prj.ScoreImages;
import tpf.prj.TrackingProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import usr.dat.sum.CanonConstants;

class SchemelliStats {
  static final Manager manager = LocalStatic.getUserManager(SchemelliStats.class);
  static final Musedata smellis = Musedatas.of("Schemelli_Transcriptions");
  // ---
  final KeySignature myKeySignature;

  public SchemelliStats(KeySignature myKeySignature, Canon myCanon) {
    this.myKeySignature = myKeySignature;
    Set<Harmony> myHarmonySet = EnumSet.of(Harmony.SUB1, Harmony.DOM0, Harmony.DOM1);
    Set<Natur> myNaturSet = myHarmonySet.stream() //
        .map(myHarmony -> Natur.fromPitch(myKeySignature.tonic() + myHarmony.tonic())) //
        .collect(Collectors.toCollection(() -> EnumSet.noneOf(Natur.class)));
    Conditioner.quickStaticBuild( //
        EnumSet.of(KeyMode.Ionian, KeyMode.Aeolian, KeyMode.Dorian), //
        myNaturSet, //
        myCanon.musedataSet);
    // ---
  }

  void feed(Tag myTag, Score myScore) {
    if (myScore.keySignature != myKeySignature)
      throw new RuntimeException("keysign mismatch");
    // ---
    Manager myManager2 = new Manager();
    myManager2.debug_display = false;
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
      final String myKey = myTag.title + "." + myCondition;
      Scalar fraction = RationalScalar.of(oks, myJointProjection.navigableMap.size());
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
        final String myKey = myTag.title + "." + myCondition;
        Scalar fraction = RationalScalar.of(oks, map.size());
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
    for (Tag myTag : myList) {
      Score myScore = ScoreIO.read(myTag);
      for (Voice myVoice : myScore.voices) {
        if (myVoice.shake.values().contains(Ornament.DownAcciaccatura) || //
            myVoice.shake.values().contains(Ornament.UpAcciaccatura)) {
          System.out.println(myTag);
        }
      }
    }
  }

  static void handling() {
    final List<Tag> myList = smellis.getTagList();
    for (Tag myTag : myList) {
      Score myScore = ScoreIO.read(myTag);
      BooleanProjection myBooleanProjection = (BooleanProjection) Condition.Handling.getProjection();
      ScoreImages myScoreImages = ScoreImages.create(myScore, ScoreArrays.create(myScore), 0);
      myBooleanProjection.update(myScoreImages);
      int size = myBooleanProjection.navigableMap.size();
      if (size == 0)
        System.out.println(myTag.title.substring(4)); // + " " + size
    }
  }

  static void prepare() {
    Canon myCanon;
    // myCanon = Canon.load("Voices4Tiny");
    myCanon = Canon.load(CanonConstants.Voices4Bach);
    final KeySignature myKeySignature = KeySignature.Eb;
    SchemelliStats mySchemelliStats = new SchemelliStats(myKeySignature, myCanon);
    final List<Tag> myList = smellis.getTagList();
    for (Tag myTag : myList) {
      Score myScore = ScoreIO.read(myTag);
      if (myScore.keySignature == mySchemelliStats.myKeySignature)
        mySchemelliStats.feed(myTag, myScore);
    }
  }
}
