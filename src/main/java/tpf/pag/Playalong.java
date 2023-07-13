package tpf.pag;

import java.util.Iterator;
import java.util.Set;
import java.util.TimerTask;

import javax.sound.midi.Sequence;

import eng.Voice;
import eng.scr.Score;
import eng.seq.MidiSequence;
import eng.seq.PostponedSequence;
import tmp.Manager;
import tpf.cfg.TpfLocal;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.eng.mod.AudioConfiguration;
import tpf.eng.mod.AudioModel;
import tpf.eng.mod.ScoreModel;

public abstract class Playalong {
  private final Score score;
  private final PagesParam pagesParam;
  private final Sequence sequence;
  // private final MidiPut midiPut;
  private final ScoreModel scoreModel;
  public final TimerTask timerTask;

  public Playalong(Tag tag) throws Exception {
    // this.midiPut = midiPut;
    score = TagIO.read(tag);
    // Timescale.stretch(score, 2, 2, 2);
    pagesParam = PagesConfigure.pagesParam(tag, score);
    score.bpm = pagesParam.bpm();
    Iterator<Voice> iterator = score.voices.iterator();
    int index = 0;
    while (iterator.hasNext()) {
      Voice voice = iterator.next();
      VoicePlayalongParam voicePlayalongParam = pagesParam.voicePlayalong.get(index);
      if (voicePlayalongParam.play)
        iterator.remove();
      else
        voice.midiInstrument = voicePlayalongParam.instrumentSelection.midiInstrument;
      ++index;
    }
    scoreModel = new ScoreModel(new Manager(), score, Set.of());
    AudioConfiguration audioConfiguration = new AudioConfiguration(score.voices, true, true, 0);
    MidiSequence midiSequence = scoreModel.audioModel.getSequence(audioConfiguration, PostponedSequence::create);
    // new PostponedSequence(score, score.voices);
    sequence = MidiSequence.createFrom(midiSequence);
    TpfLocal.INSTANCE.getMidiPut().startSequence(sequence);
    timerTask = new TimerTask() {
      @Override
      public void run() {
        int page = pagesParam.measuresParam.pageOf(TpfLocal.INSTANCE.getMidiPut().getTickPosition(), score.measure() * AudioModel.FACTOR);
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
    scoreModel.destroy();
  }
}
