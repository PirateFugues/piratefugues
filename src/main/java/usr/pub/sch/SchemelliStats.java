// code by jph
package usr.pub.sch;

import java.util.EnumSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;
import java.util.stream.Collectors;

import sys.Manager;
import sys.mat.Fraction;
import tpf.Local;
import tpf.dat.Canon;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.Harmony;
import tpf.eng.KeyMode;
import tpf.eng.Natur;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.Ornament;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreArray;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.eng.sca.KeySignature;
import tpf.prj.BooleanProjection;
import tpf.prj.JointProjection;
import tpf.prj.Projection;
import tpf.prj.ScoreImages;
import tpf.prj.TrackingProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import usr.dat.sum.CanonConstants;

class SchemelliStats {
  static Manager myManager = Local.getInstance().getUserManager(SchemelliStats.class);
  static final Musedata smellis = Musedata.of("Schemelli_Transcriptions");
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
      Fraction fraction = new Fraction(oks, myJointProjection.navigableMap.size());
      int myInt = fraction.times(100).round();
      System.out.println(myKey + "=" + myInt);
      myManager.setProperty(myKey, myInt);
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
        Fraction myFraction = new Fraction(oks, map.size());
        int myInt = myFraction.times(100).round();
        System.out.println(myKey + "=" + myInt);
        myManager.setProperty(myKey, myInt);
      }
    }
    myScoreModel.destroy();
    myManager.manifest(); //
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
      ScoreImages myScoreImages = ScoreImages.create(myScore, ScoreArray.create(myScore), 0);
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
