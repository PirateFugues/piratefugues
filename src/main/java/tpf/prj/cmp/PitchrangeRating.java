// code by jph
package tpf.prj.cmp;

import java.util.List;

import ch.alpine.sonata.Pitch;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.ScoreArray;
import tpf.eng.mod.VoiceModel;
import tpf.syn.Tower;

/** notes outside the pitch range of the voices are subtracted from the rating according to the pitch distance */
class PitchrangeRating extends SimpleArrayRating {
  final List<VoiceModel> voiceModels;

  PitchrangeRating(Tower tower) {
    super(tower);
    voiceModels = tower.stackBuilder.scoreModel.voiceModelList;
  }

  @Override
  protected int evaluate(ScoreArray scoreArray) {
    int myInt = 0;
    for (int voice = 0; voice < scoreArray.voices(); ++voice) {
      PitchRange pitchRange = voiceModels.get(voice).pitchRange;
      for (int ticks = 0; ticks < scoreArray.ticks(); ++ticks) {
        Pitch pitch = scoreArray.getPitch(voice, ticks);
        if (pitch != null)
          myInt -= pitchRange.distanceFrom(pitch.pitch());
      }
    }
    return myInt;
  }
}
