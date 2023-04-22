// code by jph
package mid.rmi;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;

public enum RemoteMidiOutputServers {
  ;
  public static List<String> available(int port) {
    List<String> list = new ArrayList<>();
    try {
      Registry registry = LocateRegistry.getRegistry(port);
      for (String string : registry.list())
        if (string.startsWith(RemoteMidiOutputServer.PREFIX))
          list.add(string);
    } catch (RemoteException remoteException) {
      System.out.println(remoteException.getMessage());
    }
    return list;
  }

  /** @param string from the list of available()
   * @return */
  public static RemoteMidiOutput getRemoteMidiOutput(String string) {
    try {
      return (RemoteMidiOutput) Naming.lookup("rmi:" + RemoteMidiOutputServer.HOST + string);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return null;
  }
}
