package tpf.pag;

import java.util.Iterator;
import java.util.Set;
import java.util.TimerTask;

import javax.sound.midi.Sequence;

import eng.Voice;
import eng.scr.Score;
import eng.seq.MidiSequence;
import eng.seq.PostponedSequence;
import mid.VoiceGroup;
import mid.put.MidiPut;
import tmp.Manager;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.eng.mod.AudioConfiguration;
import tpf.eng.mod.AudioModel;
import tpf.eng.mod.ScoreModel;

public abstract class Playalong {
  private final Score score;
  private final PagesParam pagesParam;
  private final Sequence sequence;
  private final MidiPut midiPut;
  private final ScoreModel scoreModel;
  public final TimerTask timerTask;

  public Playalong(Tag tag, MidiPut midiPut) throws Exception {
    this.midiPut = midiPut;
    score = TagIO.read(tag);
    // Timescale.stretch(score, 2, 2, 2);
    pagesParam = PagesConfigure.pagesParam(tag);
    score.bpm = pagesParam.bpm();
    Iterator<Voice> iterator = score.voices.iterator();
    while (iterator.hasNext()) {
      Voice voice = iterator.next();
      if (VoiceGroup.PIANO.isMember(voice.midiInstrument))
        iterator.remove();
      else {
        if (pagesParam.instrument_override)
          voice.midiInstrument = pagesParam.instrumentSelection.midiInstrument;
      }
    }
    scoreModel = new ScoreModel(new Manager(), score, Set.of());
    AudioConfiguration audioConfiguration = new AudioConfiguration(score.voices, true, true, 0);
    MidiSequence midiSequence = scoreModel.audioModel.getSequence(audioConfiguration, PostponedSequence::create);
    // new PostponedSequence(score, score.voices);
    sequence = MidiSequence.createFrom(midiSequence);
    midiPut.startSequence(sequence);
    timerTask = new TimerTask() {
      @Override
      public void run() {
        int page = pagesParam.pageOf(midiPut.getTickPosition(), score.measure() * AudioModel.FACTOR);
        setPage(page);
        if (!midiPut.isRunning())
          stop();
      }
    };
  }

  public abstract void setPage(int page);

  public void stop() {
    timerTask.cancel();
    midiPut.stopSequencers();
    scoreModel.destroy();
  }
}
