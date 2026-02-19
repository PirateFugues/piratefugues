// code by jph
package tpf.prj;

import ch.alpine.sonata.Pitch;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.ScoreArray;
import ch.alpine.sonata.prj.bol.ProjectionAttributes;
import sys.mat.IntRange;
import tpf.syn.bnd.PitchBounds;

public enum StaticProjection {
  ;
  public static PitchRange getNonHovering(ScoreArray scoreArray, ProjectionAttributes projectionAttributes, final int voice, final int ticks) {
    int min = PitchBounds.completeRange.min();
    int max = PitchBounds.completeRange.max();
    IntRange myIntRange = projectionAttributes.getVoiceRange(voice, scoreArray.voices()); //
    int hovering_threshold = projectionAttributes.hovering_threshold;
    for (int c0 : myIntRange.withMax(voice)) {
      Pitch myPitch = scoreArray.getPitch(c0, ticks);
      if (myPitch != null)
        max = Math.min(myPitch.pitch() + 1 + hovering_threshold, max);
    }
    for (int c0 : myIntRange.withMin(voice + 1)) {
      Pitch myPitch = scoreArray.getPitch(c0, ticks);
      if (myPitch != null)
        min = Math.max(min, myPitch.pitch() - hovering_threshold);
    }
    return new PitchRange(min, Math.max(min, max));
  }

  public static PitchRange getNonCrossing(ScoreArray scoreArray, ProjectionAttributes projectionAttributes, final int voice, final int ticks) {
    int min = PitchBounds.completeRange.min();
    int max = PitchBounds.completeRange.max();
    IntRange intRange = projectionAttributes.getVoiceRange(voice, scoreArray.voices()); //
    int crossing_threshold = projectionAttributes.crossing_threshold;
    for (int c0 : intRange.withMax(voice)) {
      Pitch myPitch = scoreArray.getPitch(c0, ticks);
      if (myPitch != null && myPitch.isHits())
        max = Math.min(myPitch.pitch() + 1 + crossing_threshold, max);
    }
    for (int c0 : intRange.withMin(voice + 1)) {
      Pitch myPitch = scoreArray.getPitch(c0, ticks);
      if (myPitch != null && myPitch.isHits())
        min = Math.max(min, myPitch.pitch() - crossing_threshold);
    }
    return new PitchRange(min, Math.max(min, max));
  }
}
