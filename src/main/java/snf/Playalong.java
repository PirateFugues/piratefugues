package snf;

import java.util.Iterator;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.TimerTask;
import java.util.TreeMap;

import ch.alpine.tensor.RationalScalar;
import eng.ScoreArray;
import eng.Voice;
import eng.jnt.ScoreArrays;
import eng.mid.cmp.AudioConfiguration;
import eng.mid.cmp.AudioModel;
import eng.scr.Score;
import eng.seq.MidiSequence;
import eng.seq.PostponedSequence;
import mid.DrumKit;
import tpf.cfg.TpfLocal;

public abstract class Playalong {
  private final PagesParam pagesParam;
  public final TimerTask timerTask;

  public Playalong(String tag, Score score) throws Exception {
    pagesParam = PagesConfigure.pagesParam(tag, score);
    score.bpm = pagesParam.bpm();
    Iterator<Voice> iterator = score.voices.iterator();
    int index = 0;
    while (iterator.hasNext()) {
      Voice voice = iterator.next();
      VoicePlayalongParam voicePlayalongParam = pagesParam.voicePlayalong.get(index).getPlayer();
      if (voicePlayalongParam.humanPlay)
        iterator.remove();
      else {
        voice.midiInstrument = voicePlayalongParam.midiInstrument;
        voice.navigableMap.values().forEach(t -> t.attributes.velocity = voicePlayalongParam.velocity);
        voice.navigableMap.values().forEach(t -> {
          System.out.println("t_vel=" + t.attributes.velocity);
        });
      }
      ++index;
    }
    System.out.println("score_voices=" + score.voices());
    // scoreModel = new ScoreModel(new Manager(), score, Set.of());
    AudioConfiguration audioConfiguration = new AudioConfiguration(score.voices, false, false);
    AudioModel audioModel = new AudioModel();
    audioModel.updateSelection(0, score.ticks());
    audioModel.figuredbass = false;
    MidiSequence midiSequence = audioModel.getSequence(score, audioConfiguration, PostponedSequence::new);
    {
      NavigableMap<Integer, DrumKit> navigableMap = new TreeMap<>();
      {
        int delta = score.division.valueAtSafe(1);
        for (int ticks = 0; ticks < score.measure(); ticks += delta)
          navigableMap.put(ticks * AudioModel.FACTOR, DrumKit.METRONOME_CLICK);
      }
      ScoreArray scoreArray = ScoreArrays.create(score.voices, score.ticks());
      NavigableSet<Integer> hits = scoreArray.getHits();
      {
        int delta = score.division.valueAtSafe(1);
        for (int ticks = 0; ticks < score.ticks(); ticks += delta)
          if (!hits.contains(ticks))
            navigableMap.put(ticks * AudioModel.FACTOR, DrumKit.METRONOME_CLICK);
      }
      for (int ticks = 0; ticks < score.ticks(); ticks += score.measure())
        if (!hits.contains(ticks))
          navigableMap.put(ticks * AudioModel.FACTOR, DrumKit.METRONOME_BELL);
      midiSequence.setMetronome(navigableMap);
    }
    // new PostponedSequence(score, score.voices);
    TpfLocal.INSTANCE.getMidiPut().startSequence(midiSequence.getSequence());
    timerTask = new TimerTask() {
      @Override
      public void run() {
        int page = pagesParam.measuresParam.pageOf(RationalScalar.of( //
            TpfLocal.INSTANCE.getMidiPut().getTickPosition(), //
            score.measure() * AudioModel.FACTOR));
        setPage(page);
        if (!TpfLocal.INSTANCE.getMidiPut().isRunning())
          stop();
      }
    };
  }

  public abstract void setPage(int page);

  public void stop() {
    timerTask.cancel();
    TpfLocal.INSTANCE.getMidiPut().stopSequencers();
  }
}
