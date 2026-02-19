// code by jph
package tpf.prj.bas;

import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Naturs;
import ch.alpine.sonata.prj.bol.ScoreImages;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.ScoreOps;
import ch.alpine.sonata.utl.ScoreTranspose;
import ch.alpine.tensor.ext.Serialization;
import sys.mat.IntegerMath;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.eng.sub.ConditionerSubscriber;

public class ConditionerBuild extends BaseMusedataVisitor {
  private final Conditioner conditioner;
  private List<ConditionerSubscriber> list = new LinkedList<>();
  final Set<KeyMode> keyModeSet;
  final Set<Natur> naturSet;
  int ambivalent_count;

  /** @param keyModeSet
   * @param naturSet target tonics */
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
  public final void visit(Tag tag) {
    try {
      Score _score = TagIO.read(tag);
      {
        boolean isKeyModeUsable = _score.isKeyModeValid && keyModeSet.contains(_score.keyMode());
        if (isKeyModeUsable)
          /** no need to normalize because sheaf format is used
           * invalid key modes are deliberately taken into account
           * no need to normalize because Tangents is about ivory_delta */
          conditioner.tensionBundle.feed(_score);
        else
          ++ambivalent_count;
      }
      // ---
      for (Natur natur : naturSet) {
        Score score = Serialization.copy(_score);
        KeySignature keySignature = Naturs.keySignature(natur); // target
        final int pitch_delta = IntegerMath.findMin(natur.ordinal() - score.keySignature.tonic(), 12, -6);
        System.out.println("target=" + keySignature + " from=" + score.keySignature + " -> delta=" + pitch_delta);
        // ---
        ScoreTranspose transposeFinal = new ScoreTranspose(keySignature, pitch_delta);
        transposeFinal.scoreInstance(score);
        ScoreImages scoreImages = new ScoreImages(score, ScoreOps.create(score), null);
        conditioner.getProjectionBaseStream() //
            .forEach(myProjectionBase -> myProjectionBase.add(scoreImages));
      }
    } catch (Exception exception) {
      exception.printStackTrace();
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
