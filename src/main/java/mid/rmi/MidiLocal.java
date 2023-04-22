// code by jph
package mid.rmi;

import java.util.Objects;

import mid.MidiOutput;

/** singleton instance so that access to {@link MidiOutput} is unique */
public enum MidiLocal {
  INSTANCE;
  // ---
  private static boolean fused = true;
  // ---
  private MidiOutput midiOutput = null;

  private void healthCheck() {
    if (Objects.nonNull(midiOutput))
      try {
        midiOutput.isRunning(); // dummy method
      } catch (Exception exception) {
        shutdownMidiOutput();
      }
  }

  // design still flawed since start and stop could potentially be called on different devices
  public MidiOutput getMidiOutput() {
    healthCheck();
    // ---
    if (Objects.isNull(midiOutput)) {
      midiOutput = RemoteMidiOutputClients.create();
      if (Objects.isNull(midiOutput)) {
        if (fused) {
          fused = false;
          System.out.println("bypass midi desaster");
        }
        return EmptyMidiOutput.INSTANCE;
      }
    }
    return midiOutput;
  }

  public void shutdownMidiOutput() {
    if (Objects.nonNull(midiOutput)) {
      try {
        midiOutput.stopSequencers();
      } catch (Exception exception) {
        // do nothing
      }
      midiOutput = null;
    }
  }
}
