// code by jph
package mid.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteMidiOutput extends Remote {
  /** @param data
   * @throws RemoteException */
  void startSequenceBytes(byte[] data) throws RemoteException;

  /** @return
   * @throws RemoteException */
  boolean isRunning() throws RemoteException;

  /** @return
   * @throws RemoteException */
  long getTickPosition() throws RemoteException;

  /** @param bpm
   * @throws RemoteException */
  void setTempoInBPM(float bpm) throws RemoteException;

  /** @throws RemoteException */
  void stopSequencers() throws RemoteException;

  /** @param data
   * @param ticks
   * @throws RemoteException */
  void sendMessageBytes(byte[] data, long ticks) throws RemoteException;
}
