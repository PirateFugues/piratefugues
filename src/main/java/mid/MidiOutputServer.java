// code by jph
package mid;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiMessage;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Receiver;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;

/** implementation of {@link MidiOutput} */
public class MidiOutputServer implements MidiOutput, AutoCloseable {
  private static final int SEQUENCE_LIMIT = 3;
  private static final long OVER_NS = 1000_000_000L;
  // ---
  /** ensures that not more than a certain sequences are played within a short period of time */
  private final List<Long> list = new LinkedList<>();
  private final MidiDevice midiDevice;
  private final Receiver receiver;
  private final Sequencer sequencer;

  public MidiOutputServer(MidiDevice midiDevice) throws Exception {
    this.midiDevice = Objects.requireNonNull(midiDevice);
    receiver = MidiOut.getReceiver(midiDevice);
    sequencer = MidiSystem.getSequencer(false);
    sequencer.getTransmitter().setReceiver(receiver);
    sequencer.open();
    if (!sequencer.isOpen())
      throw new RuntimeException("sequencer not open");
  }

  public String getDeviceInfo() {
    return midiDevice.getDeviceInfo().toString().replaceAll("\\W", "");
  }

  @Override // from MidiOutput
  public void startSequence(Sequence sequence) throws Exception {
    long toc = System.nanoTime();
    Iterator<Long> iterator = list.iterator();
    while (iterator.hasNext()) {
      long tic = iterator.next();
      if (OVER_NS < toc - tic)
        iterator.remove();
    }
    if (list.size() < SEQUENCE_LIMIT) {
      list.add(toc);
      // mechanism that prevents LoopBe1 from muting
      sequencer.setSequence(sequence); // throws InvalidMidiDataException
      sequencer.start();
    } else
      System.out.println("prevented midi sequencer over-clocking");
    // new Exception("prevented midi sequencer over-clocking").printStackTrace();
  }

  @Override // from MidiOutput
  public boolean isRunning() {
    return sequencer.isRunning();
  }

  @Override // from MidiOutput
  public long getTickPosition() {
    return sequencer.getTickPosition();
  }

  @Override // from MidiOutput
  public void setTempoInBPM(float bpm) {
    sequencer.setTempoInBPM(bpm);
  }

  @Override // from MidiOutput
  public void stopSequencers() {
    sequencer.stop();
  }

  @Override // from MidiOutput
  public void send(MidiMessage midiMessage, long timestamp_us) {
    receiver.send(midiMessage, timestamp_us);
  }

  @Override // from AutoCloseable
  public void close() throws Exception {
    stopSequencers();
    sequencer.close();
    receiver.close();
    midiDevice.close();
  }
}
