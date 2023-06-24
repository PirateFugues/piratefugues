// code by jph
package tpf.prj.bas;

import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import eng.KeyMode;
import eng.KeySignature;
import eng.Natur;
import eng.util.TpfStatics;
import sys.mat.IntegerMath;
import tpf.dat.CachedVisitor;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.eng.mus.ScoreArrays;
import tpf.eng.mus.ScoreOps;
import tpf.eng.sca.Transpose;
import tpf.eng.sub.ConditionerSubscriber;
import tpf.prj.ScoreImages;

public class ConditionerBuild extends CachedVisitor {
  private final Conditioner conditioner;
  private List<ConditionerSubscriber> list = new LinkedList<>();
  final Set<KeyMode> keyModeSet;
  final Set<Natur> naturSet;
  int ambivalent_count;

  public ConditionerBuild(Set<KeyMode> keyModeSet, Set<Natur> naturSet) {
    conditioner = new Conditioner();
    this.keyModeSet = EnumSet.copyOf(keyModeSet);
    this.naturSet = EnumSet.copyOf(naturSet);
  }

  public void append(ConditionerSubscriber conditionerSubscriber) {
    list.add(conditionerSubscriber);
  }

  @Override
  public void beforeAll(int total) {
    list.forEach(ConditionerSubscriber::onStarted);
    // ---
    if (keyModeSet.isEmpty() || naturSet.isEmpty())
      new RuntimeException("keymode set or natur set is empty").printStackTrace();
  }

  @Override
  public void beforeEach(Musedata musedata) {
    conditioner.musedataSet.add(musedata);
  }

  @Override
  public final void visitScore(Tag tag, Score score) {
    // Score myScore = ScoreIO.read(myTag); // voices are flattened
    /** invalid key modes are deliberately taken into account */
    if (score.isKeyModeValid && !keyModeSet.contains(score.keyMode)) {
      // skip score
    } else {
      // TODO TPF not easy on memory
      /** no need to normalize because Tangents is about ivory_delta */
      conditioner.tangentsBundle.feed(score);
      {
        boolean isKeyModeUsable = score.isKeyModeValid && keyModeSet.contains(score.keyMode);
        if (isKeyModeUsable)
          /** no need to normalize because sheaf format is used */
          conditioner.tensionBundle.feed(score);
        else
          ++ambivalent_count;
      }
      // ---
      int delta_sum = 0; // overall offset from origin, pitch_mean == 0
      for (Natur myNatur : naturSet) {
        final int natur = myNatur.ordinal();
        final int pitch_delta = IntegerMath.findMin(natur - score.keySignature.tonic(), 12, -6 - delta_sum);
        // ---
        Transpose transposeFinal = null;
        for (Transpose myTranspose : Transpose.getValid(pitch_delta, score.keySignature.type(), ScoreOps.getTones(score))) {
          KeySignature myKeySignature = myTranspose.keySignature(score.keySignature);
          // System.out.print(String.format("%2s -> %2s %3d", myScore.myKeySignature.toString(), myKeySignature, delta_sum + pitch_delta));
          if (myKeySignature.type() == TpfStatics.invert(natur))
            transposeFinal = myTranspose;
        }
        if (transposeFinal != null) {
          transposeFinal.scoreInstance(score);
          delta_sum += pitch_delta;
          if (!(-6 <= delta_sum && delta_sum < 6))
            throw new RuntimeException(); // otherwise not optimal
          ScoreImages myScoreImages = new ScoreImages(score, ScoreArrays.create(score), null);
          conditioner.getProjectionBaseStream() //
              .forEach(myProjectionBase -> myProjectionBase.add(myScoreImages));
        } else {
          System.out.println(tag + " transpose fail");
        }
      }
    }
  }

  @Override
  public void afterAll() {
    if (0 < ambivalent_count)
      System.out.println("ConditionerBuild::ambivalent scores=" + ambivalent_count);
    // ---
    list.forEach(myConditionerSubscriber -> myConditionerSubscriber.onLoaded(conditioner));
  }
}
