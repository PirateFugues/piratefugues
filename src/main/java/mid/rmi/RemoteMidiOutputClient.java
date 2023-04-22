// code by jph
package mid.rmi;

import java.io.ByteArrayOutputStream;
import java.util.Objects;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;

import mid.Midi;
import mid.MidiOutput;

public class RemoteMidiOutputClient implements MidiOutput {
  private final RemoteMidiOutput remoteMidiOutput;

  public RemoteMidiOutputClient(RemoteMidiOutput remoteMidiOutput) {
    this.remoteMidiOutput = Objects.requireNonNull(remoteMidiOutput);
  }

  @Override // from MidiOutput
  public void startSequence(Sequence sequence) throws Exception {
    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
    MidiSystem.write(sequence, Midi.SUPPORTED_FILETYPE, byteArrayOutputStream);
    remoteMidiOutput.startSequenceBytes(byteArrayOutputStream.toByteArray());
  }

  @Override // from MidiOutput
  public boolean isRunning() {
    try {
      return remoteMidiOutput.isRunning();
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  @Override // from MidiOutput
  public long getTickPosition() {
    try {
      return remoteMidiOutput.getTickPosition();
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  @Override // from MidiOutput
  public void setTempoInBPM(float bpm) {
    try {
      remoteMidiOutput.setTempoInBPM(bpm);
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  @Override // from MidiOutput
  public void stopSequencers() {
    try {
      remoteMidiOutput.stopSequencers();
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  @Override // from MidiOutput
  public void send(MidiMessage midiMessage, long timestamp_us) {
    try {
      remoteMidiOutput.sendMessageBytes(midiMessage.getMessage(), timestamp_us);
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }
}
