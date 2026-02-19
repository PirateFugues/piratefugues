// code by jph
package tpf.mid.vst;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import ch.alpine.sonata.Dynamic;
import ch.alpine.tensor.ext.PathName;
import sys.dat.Manager;

public class HauptwerkChannel {
  final int channel;
  /** Different tones are produced by engaging sets of pipes, each with a particular tonal quality.
   * Such a set of pipes is termed a rank, and usually has one pipe for each key on the keyboard or pedalboard.
   * The rank is engaged and disengaged with a switch on the console called a stop.
   * The stop switches on the console are usually physically either draw-knobs (push-off, pull-on) or tabs. */
  final Map<String, Integer> stops = new HashMap<>();
  final Map<Dynamic, Collection<String>> map = new EnumMap<>(Dynamic.class);

  HauptwerkChannel(int channel) {
    this.channel = channel;
    for (Dynamic dynamics : Dynamic.values())
      map.put(dynamics, new ArrayList<>());
  }

  boolean isEmpty() {
    return stops.isEmpty();
  }

  void clear() {
    stops.clear();
    for (Dynamic dynamics : Dynamic.values())
      map.get(dynamics).clear();
  }

  public Map<String, Integer> getStops() {
    return Collections.unmodifiableMap(stops);
  }

  public Set<Integer> getNrpnFor(Dynamic dynamics) {
    Set<Integer> set = new HashSet<>();
    for (Dynamic ref : Dynamic.values())
      if (ref.leq(dynamics))
        for (String string : map.get(ref))
          set.add(stops.get(string));
    return set;
  }

  public Dynamic getDynamics(String string) {
    for (Entry<Dynamic, Collection<String>> entry : map.entrySet())
      if (entry.getValue().contains(string))
        return entry.getKey();
    return null;
  }

  public void writeTo(PrintStream printStream) {
    List<String> list = new LinkedList<>();
    for (Dynamic dynamics : Dynamic.values())
      list.addAll(map.get(dynamics));
    // ---
    int myInt = list.stream().mapToInt(String::length).max().orElse(0);
    for (String string : list) {
      String pad = string + "                                                       ";
      printStream.println("reg." + pad.substring(0, myInt) + "=" + stops.get(string));
    }
    printStream.println();
    for (Dynamic dynamics : Dynamic.values()) {
      printStream.print("set." + (dynamics.toString() + "    ").substring(0, 3) + "=");
      String string = map.get(dynamics).stream().collect(Collectors.joining(" "));
      printStream.println(string);
    }
  }

  // ---
  public static HauptwerkChannel fromFile(File file) {
    PathName filename = PathName.of(file.toPath());
    int channel = Integer.parseInt(filename.title());
    HauptwerkChannel hauptwerkChannel = new HauptwerkChannel(channel);
    Manager manager = new Manager(file.toPath());
    for (Entry<String, String> entry : manager.entrySet()) {
      String string = entry.getKey();
      if (string.startsWith("reg."))
        hauptwerkChannel.stops.put(string.substring(4), Integer.parseInt(entry.getValue()));
    }
    for (Dynamic dynamics : Dynamic.values()) {
      List<String> prep = manager.getListString("set." + dynamics, "", " ");
      List<String> list = prep.stream() //
          .filter(hauptwerkChannel.stops::containsKey) //
          .toList();
      if (prep.size() != list.size())
        System.out.println(file + " inconsistent for " + dynamics);
      hauptwerkChannel.map.get(dynamics).addAll(list);
    }
    return hauptwerkChannel;
  }
}
