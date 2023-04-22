// code by jph
package mid.rmi;

import java.util.List;

import mid.MidiOutput;

public enum RemoteMidiOutputClients {
  ;
  /** @return null if no true midi output is available */
  public static MidiOutput create() {
    List<String> list = RemoteMidiOutputServers.available(RemoteMidiOutputServer.OBJECT_SERVER_PORT);
    if (!list.isEmpty()) {
      String string = list.get(0);
      System.out.println("RemoteMidiOutput=" + string);
      RemoteMidiOutput remoteMidiOutput = RemoteMidiOutputServers.getRemoteMidiOutput(string);
      return new RemoteMidiOutputClient(remoteMidiOutput);
    }
    return null;
  }
}
