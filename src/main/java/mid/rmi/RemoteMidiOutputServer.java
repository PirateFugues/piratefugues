// code by jph
package mid.rmi;

import java.io.ByteArrayInputStream;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;

import mid.MidiOutputServer;

public class RemoteMidiOutputServer extends UnicastRemoteObject implements RemoteMidiOutput, AutoCloseable {
  public static final int OBJECT_SERVER_PORT = 9379; // TODO magic const
  // ---
  public static final String HOST = "//localhost:" + OBJECT_SERVER_PORT + "/";
  public static final String PREFIX = RemoteMidiOutput.class.getSimpleName() + ".";
  // ---
  private final MidiOutputServer midiOutputServer;
  private final String bind;

  public RemoteMidiOutputServer(MidiOutputServer midiOutputServer) throws Exception {
    this.midiOutputServer = midiOutputServer;
    bind = HOST + PREFIX + midiOutputServer.getDeviceInfo();
    Naming.bind(bind, this);
  }

  @Override // from RemoteMidiOutput
  public void startSequenceBytes(byte[] data) throws RemoteException {
    try {
      Sequence sequence = MidiSystem.getSequence(new ByteArrayInputStream(data));
      midiOutputServer.startSequence(sequence);
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  @Override // from RemoteMidiOutput
  public boolean isRunning() throws RemoteException {
    return midiOutputServer.isRunning();
  }

  @Override // from RemoteMidiOutput
  public long getTickPosition() throws RemoteException {
    return midiOutputServer.getTickPosition();
  }

  @Override // from RemoteMidiOutput
  public void setTempoInBPM(float bpm) throws RemoteException {
    midiOutputServer.setTempoInBPM(bpm);
  }

  @Override // from RemoteMidiOutput
  public void stopSequencers() throws RemoteException {
    midiOutputServer.stopSequencers();
  }

  @Override // from RemoteMidiOutput
  public void sendMessageBytes(byte[] data, long ticks) throws RemoteException {
    try {
      midiOutputServer.send(new CloneableMidiMessage(data), ticks);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  @Override // from RemoteMidiOutput
  public void close() throws Exception {
    Naming.unbind(bind);
    midiOutputServer.close();
  }
}
