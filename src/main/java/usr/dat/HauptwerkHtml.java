// code by jph
package usr.dat;

import java.util.Map.Entry;
import java.util.TreeMap;

import tpf.mid.vst.HauptwerkChannel;
import tpf.mid.vst.HauptwerkOrgan;
import tpf.mid.vst.VirtualStudio;
import tpf.mid.vst.VirtualStudios;

public class HauptwerkHtml {
  final HauptwerkOrgan myHauptwerkOrgan;

  public HauptwerkHtml(String myString) {
    VirtualStudio myVirtualStudio = VirtualStudios.fromString(myString).orElseThrow();
    myHauptwerkOrgan = (HauptwerkOrgan) myVirtualStudio;
    myHauptwerkOrgan.map.keySet().stream().sorted().forEach(this::asdf);
  }

  void asdf(int channel) {
    HauptwerkChannel myHauptwerkChannel = myHauptwerkOrgan.map.get(channel);
    TreeMap<Integer, String> myTreeMap = new TreeMap<>();
    for (Entry<String, Integer> myEntry : myHauptwerkChannel.getStops().entrySet())
      myTreeMap.put(myEntry.getValue(), myEntry.getKey());
    myTreeMap.entrySet().forEach(myEntry -> System.out.println(myEntry.getKey() + " " + myEntry.getValue()));
    System.out.println("");
  }

  public static void main(String[] args) {
    // new HauptwerkHtml("St Stephen's Penrith");
    // new HauptwerkHtml("Brut Leuchten");
    new HauptwerkHtml("Monaster");
  }
}
