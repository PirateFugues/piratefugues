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

import sys.Filename;
import sys.Manager;
import tpf.eng.mus.Dynamics;

public class HauptwerkChannel {
  final int channel;
  /** Different tones are produced by engaging sets of pipes, each with a particular tonal quality.
   * Such a set of pipes is termed a rank, and usually has one pipe for each key on the keyboard or pedalboard.
   * The rank is engaged and disengaged with a switch on the console called a stop.
   * The stop switches on the console are usually physically either draw-knobs (push-off, pull-on) or tabs. */
  final Map<String, Integer> stops = new HashMap<>();
  final Map<Dynamics, Collection<String>> map = new EnumMap<>(Dynamics.class);

  HauptwerkChannel(int channel) {
    this.channel = channel;
    for (Dynamics dynamics : Dynamics.values())
      map.put(dynamics, new ArrayList<>());
  }

  boolean isEmpty() {
    return stops.isEmpty();
  }

  void clear() {
    stops.clear();
    for (Dynamics dynamics : Dynamics.values())
      map.get(dynamics).clear();
  }

  public Map<String, Integer> getStops() {
    return Collections.unmodifiableMap(stops);
  }

  public Set<Integer> getNrpnFor(Dynamics dynamics) {
    Set<Integer> set = new HashSet<>();
    for (Dynamics ref : Dynamics.values())
      if (ref.leq(dynamics))
        for (String string : map.get(ref))
          set.add(stops.get(string));
    return set;
  }

  public Dynamics getDynamics(String string) {
    for (Entry<Dynamics, Collection<String>> entry : map.entrySet())
      if (entry.getValue().contains(string))
        return entry.getKey();
    return null;
  }

  public void writeTo(PrintStream printStream) {
    List<String> list = new LinkedList<>();
    for (Dynamics dynamics : Dynamics.values())
      list.addAll(map.get(dynamics));
    // ---
    int myInt = list.stream().mapToInt(String::length).max().orElse(0);
    for (String string : list) {
      String pad = string + "                                                       ";
      printStream.println("reg." + pad.substring(0, myInt) + "=" + stops.get(string));
    }
    printStream.println();
    for (Dynamics dynamics : Dynamics.values()) {
      printStream.print("set." + (dynamics.toString() + "    ").substring(0, 3) + "=");
      StringBuilder stringBuilder = new StringBuilder();
      map.get(dynamics).forEach(s -> stringBuilder.append(s + " "));
      printStream.println(stringBuilder.toString().trim());
    }
  }

  // ---
  public static HauptwerkChannel fromFile(File myFile) {
    Filename filename = new Filename(myFile);
    int channel = Integer.parseInt(filename.title());
    HauptwerkChannel hauptwerkChannel = new HauptwerkChannel(channel);
    Manager manager = new Manager(myFile);
    for (Entry<String, String> entry : manager.entrySet()) {
      String string = entry.getKey();
      if (string.startsWith("reg."))
        hauptwerkChannel.stops.put(string.substring(4), Integer.parseInt(entry.getValue()));
    }
    for (Dynamics dynamics : Dynamics.values()) {
      List<String> prep = manager.getListString("set." + dynamics, "", " ");
      List<String> list = prep.stream() //
          .filter(hauptwerkChannel.stops::containsKey) //
          .collect(Collectors.toList());
      if (prep.size() != list.size())
        System.out.println(myFile + " inconsistent for " + dynamics);
      hauptwerkChannel.map.get(dynamics).addAll(list);
    }
    return hauptwerkChannel;
  }
}
