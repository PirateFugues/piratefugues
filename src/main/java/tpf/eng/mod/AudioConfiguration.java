// code by jph
package tpf.eng.mod;

import java.util.List;

import tpf.eng.mus.Voice;

// class design still not optimal !
public class AudioConfiguration {
  public final List<Voice> voices;
  public final boolean accompany;
  public final boolean figuredbass;
  public final int metronome;

  public AudioConfiguration(List<Voice> voices, boolean accompany, boolean figuredbass, int metronome) {
    this.voices = voices;
    this.accompany = accompany;
    this.figuredbass = figuredbass;
    this.metronome = metronome;
  }
}
