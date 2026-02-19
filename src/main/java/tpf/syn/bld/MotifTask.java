// code by jph
package tpf.syn.bld;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.prj.bol.Projection;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import ch.alpine.sonata.prj.bol.ScoreImages;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreModel;
import tpf.prj.ContainsProjection;
import tpf.prj.bas.Condition;
import tpf.syn.InlayBuffer;
import tpf.syn.var.Variations;

public class MotifTask extends InlayTask {
  private static final Set<Condition> conditionsAllowed = EnumSet.of( //
      // Condition.Order0Mod,
      Condition.Order0Raw, //
      Condition.Crossing, //
      Condition.Hovering, //
      Condition.Handling, //
      Condition.Instance //
  // Condition.Sevenish // TODO TPF
  );

  public MotifTask(ScoreModel scoreModel) {
    super(scoreModel);
  }

  @Override
  protected void compute(final ScoreArray scoreArray, final int ticks, List<Integer> freeAt, List<InlayBuffer> inlayBuffers) {
    ProjectionAttributes projectionAttributes = scoreModel.getProjectionAttributesCopy();
    int ticks_max = Collections.max(freeAt);
    if (3 < ticks_max) {
      final int voice_prime = freeAt.indexOf(ticks_max);
      // BEGIN: test for motifs
      for (Torrent torrent : scoreModel.repertoire.getSynced(ticks)) {
        // algorithm is not suitable to do augmentation
        torrent = torrent.cloneTorrent();
        final int min = torrent.ticksBeforeNote(3);
        if (min < ticks_max) { // implement at least 4 notes
          for (Torrent variation : Variations.create( //
              inlayBuilder.tonal, myScore.keySignature, //
              inlayBuilder.variationSet, torrent.cloneUntil(ticks_max))) {
            int length = variation.ticks();
            if (ticks + length <= scoreArray.ticks()) { // need to check again because of AugmentationVariation
              scoreArray.set(voice_prime, ticks, variation);
              int pass_until;
              {
                Projection projection = new ContainsProjection();
                projection.update(new ScoreImages(myScore, scoreArray, null), ticks, ticks + length);
                // new IntRange(ticks, ticks + length).toList()
                // myProjection.update(new ScoreImages(myScore, myScoreArray, new IntRange(ticks, ticks + length).toList()), 0, length);
                // for (pass_until : new IntRange(1,length)) // <- does not work here
                for (pass_until = 1; pass_until < length; ++pass_until)
                  if (!projection.pass(ticks + pass_until))
                    // if (!myProjection.pass(pass_until))
                    break;
              }
              scoreArray.clear(voice_prime, ticks, length); // remove primer entry
              // ---
              for (int voice : IntRange.positive(freeAt.size())) {
                int occupy = Math.min(pass_until, freeAt.get(voice));
                if (min < occupy) {
                  ScoreImages scoreImages = new ScoreImages( //
                      myScore, scoreArray.extract(ticks, ticks + occupy), //
                      new IntRange(ticks, ticks + occupy).toList());
                  Torrent template = variation.cloneUntil(occupy);
                  IntRange octaves = scoreModel.clefBoundsModel.octave_delta(myScore.voices.get(voice).clef, template);
                  for (int delta : octaves) {
                    Torrent transpose = template.cloneUntil(occupy);
                    transpose.transposeByOctave(delta);
                    scoreImages.scoreArray.set(voice, 0, transpose);
                    boolean[] myFail = new boolean[occupy]; // because occupy == myTranspose.ticks()
                    // wherever inlay does "complete" the last remaining voice, can apply jointProjections
                    // use order0 conditions where last voice is being assigned! (right now, basically excluded)
                    // ... a way to achieve that is to make the manual rest instructions global! shared between all plugins
                    // for (Condition myCondition : myInlayBuilder.myConditionSet) {
                    for (Condition condition : conditionsAllowed)
                      if (inlayBuilder.conditionSet.contains(condition)) {
                        Projection projection = condition.getProjection(projectionAttributes);
                        projection.update(scoreImages); // FIXME TPF ticks is wrong for instance
                        for (int c0 : IntRange.positive(occupy))
                          myFail[c0] |= !projection.pass(c0);
                      }
                    int pass_condition = 0;
                    for (int c0 = 0; c0 < occupy && !myFail[c0]; ++c0)
                      ++pass_condition;
                    if (min < pass_condition) {
                      inlayBuffers.get(voice).add(transpose.cloneUntil(pass_condition));
                      // {
                      // Torrent myT = new Torrent();
                      // myT.myList.add(new Note(Tone.from(1, 1), 2));
                      // myInlayBuffers.get(voice).add(myT);
                      // }
                    }
                  }
                }
              }
            }
          }
        }
      }
      // END: test for motifs
    }
  }
}
