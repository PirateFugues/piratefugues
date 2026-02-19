// code by jph
package tpf.eng.mod;

import java.util.Optional;

import ch.alpine.bridge.lang.EnumValue;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.mid.cmp.AudioConfiguration;
import ch.alpine.sonata.mid.cmp.AudioModel;
import ch.alpine.sonata.seq.MidiSequence;
import ch.alpine.sonata.seq.PostponedSequence;
import ch.alpine.sonata.tri.cho.ChordScore;
import ch.alpine.tensor.Scalars;
import sys.dat.Manager;
import tpf.HcSvntDracones;
import tpf.cfg.TpfLocal;
import tpf.eng.sub.AudioSubscriber;
import tpf.eng.sub.InlaySubscriber;
import tpf.syn.Inlay;

// TODO TPF midi playback in hauptwerk is flawed at the beginning if multi voices use same channel but only one voice defines dynamics at the beginning
// TODO TPF note down is silent when organ is selected
// TODO TPF should be independent of score model! see Playalong
public class AdvAudioModel extends AudioModel {
  public final ScoreModel scoreModel;
  // ---

  public AdvAudioModel(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    // myPlaybackScheduler = new PlaybackScheduler(myScoreModel);
    // ---
    final String head = getClass().getSimpleName() + ".";
    Manager myManager = scoreModel.manager;
    if (myManager.containsKey(head + "audio_ticks")) {
      setSelectionEnd(myManager.getInteger(head + "audio_stops", audio_stops));
      setSelectionStart(myManager.getInteger(head + "audio_ticks", audio_ticks));
    } else
      selectAll();
    // ---
    playshake = myManager.getBoolean(head + "playshake", playshake);
    accompany = myManager.getBoolean(head + "accompany", accompany);
    figuredbass = myManager.getBoolean(head + "figuredbass", figuredbass);
    metronome = myManager.getInteger(head + "metronome", metronome);
    // ---
    dynamics = myManager.getBoolean(head + "dynamics", dynamics);
    master = EnumValue.match(Dynamic.class, myManager.getString(head + "master", master.toString()));
    {
      chordVelocity = -16 * Math.min(Math.max(0, 4 - scoreModel.myScore.voices()), 2);
      chordVelocity = myManager.getInteger(head + "chordVelocity", chordVelocity);
    }
    chordMean = myManager.getInteger(head + "chordMean", chordMean);
    chordFilter = myManager.getBoolean(head + "chordFilter", chordFilter);
    pitchNeutralized = myManager.getBoolean(head + "pitchNeutralized", pitchNeutralized);
    // ---
    staccatoDepth = myManager.getInteger(head + "staccatoDepth", staccatoDepth);
    staccatoLevel = myManager.getInteger(head + "staccatoLevel", staccatoLevel);
    swingDepth = myManager.getInteger(head + "swingDepth", swingDepth);
    swingLevel = myManager.getInteger(head + "swingLevel", swingLevel);
    // ---
    fermataFraction = Scalars.fromString(myManager.getString(head + "fermataFraction", fermataFraction.toString()));
    ritardandoMeasures = myManager.getInteger(head + "ritardandoMeasures", ritardandoMeasures);
    ritardandoReduction = myManager.getInteger(head + "ritardandoReduction", ritardandoReduction);
    // ---
    scoreModel.inlaySubscribers.add(new InlaySubscriber() {
      @Override
      public void inlayInstalled(Inlay myInlay) {
        int beg = myInlay.getOffset();
        int end = beg + myInlay.total_ticks;
        ensureSelected(beg, end);
      }

      @Override
      public void inlayRemoved() {
        // n.a.
      }
    });
  }

  @Override
  public ChordScore createChordScore() {
    return HcSvntDracones.getVirtualStudio().createChordScore();
  }

  @Override
  public int nrpn_channel() {
    return HcSvntDracones.getVirtualStudio().nrpn_channel;
  }

  public void togglePlay(final AudioConfiguration audioConfiguration) {
    if (TpfLocal.INSTANCE.getMidiPut().isRunning()) {
      TpfLocal.INSTANCE.getMidiPut().stopSequencers();
      if (dynamics)
        HcSvntDracones.getVirtualStudio().sendAllNrpnOff();
    } else {
      MidiSequence midiSequence = getSequence(scoreModel.myScore, audioConfiguration, PostponedSequence::new);
      scoreModel.playbackScheduler.playSequence(midiSequence, audioConfiguration, audio_ticks);
    }
  }
  // TODO TPF limp and ritardando don't go together

  public boolean selectAll() {
    Optional<Integer> optional = scoreModel.myScore.entry();
    if (optional.isPresent())
      updateSelection(optional.get(), scoreModel.myScore.ticks());
    return optional.isPresent();
  }

  public void setSelectionStart(int mouse_ticks) {
    updateSelection(mouse_ticks, Math.max(mouse_ticks + 1, audio_stops));
  }

  public void setSelectionEnd(int mouse_ticks) {
    updateSelection(audio_ticks, Math.max(audio_ticks + 1, mouse_ticks));
  }

  public void ensureSelected(int beg, int end) {
    boolean myBoolean = beg < audio_ticks || audio_stops < end;
    if (myBoolean)
      updateSelection(Math.min(audio_ticks, beg), Math.max(audio_stops, end));
  }

  @Override
  public void updateSelection(int beg, int end) {
    super.updateSelection(beg, end);
    scoreModel.playbackScheduler.subscriberList.forEach(AudioSubscriber::selectionChanged);
  }

  public void manifest(Manager manager) {
    final String head = getClass().getSimpleName() + ".";
    manager.setProperty(head + "audio_ticks", audio_ticks);
    manager.setProperty(head + "audio_stops", audio_stops);
    // ---
    manager.setProperty(head + "playshake", "" + playshake);
    manager.setProperty(head + "accompany", "" + accompany);
    manager.setProperty(head + "figuredbass", "" + figuredbass);
    manager.setProperty(head + "metronome", metronome);
    // ---
    manager.setProperty(head + "dynamics", "" + dynamics);
    manager.setProperty(head + "master", "" + master);
    manager.setProperty(head + "chordVelocity", chordVelocity);
    manager.setProperty(head + "chordMean", chordMean);
    manager.setProperty(head + "chordFilter", "" + chordFilter);
    manager.setProperty(head + "pitchNeutralized", "" + pitchNeutralized);
    // ---
    manager.setProperty(head + "staccatoDepth", "" + staccatoDepth);
    manager.setProperty(head + "staccatoLevel", "" + staccatoLevel);
    manager.setProperty(head + "swingDepth", "" + swingDepth);
    manager.setProperty(head + "swingLevel", "" + swingLevel);
    // ---
    manager.setProperty(head + "fermataFraction", "" + fermataFraction);
    manager.setProperty(head + "ritardandoMeasures", "" + ritardandoMeasures);
    manager.setProperty(head + "ritardandoReduction", "" + ritardandoReduction);
    // ---
  }
}
