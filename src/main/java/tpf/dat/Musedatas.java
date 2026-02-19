// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import tpf.cfg.GlobalPtr;

public enum Musedatas {
  ;
  /** keys are lowerCase! use mapKey for consistency */
  private static final Map<String, Musedata> MAP = new LinkedHashMap<>(); // for lookup by name

  // not case-sensitive
  private static String mapKey(String string) {
    return string.toLowerCase();
  }

  static {
    new DatabaseIndex(GlobalPtr.GLOBAL.getDataRoots()) {
      @Override
      public void invokeMusedata(String string, File directory, String description) {
        if (!MAP.containsKey(mapKey(string))) {
          MAP.put(mapKey(string), //
              new Musedata(string, directory, description, MAP.size()));
        } else
          new RuntimeException("duplicate index " + directory.toString()).printStackTrace();
      }
    };
  }

  // TODO TPF should return optional!
  public static Musedata of(String string) {
    return MAP.get(mapKey(string));
  }

  public static List<Musedata> valuesOf(Collection<String> collection) {
    collection.stream() //
        .filter(myString -> !MAP.containsKey(mapKey(myString))) //
        .map(myString -> "unavailable musedata " + myString) //
        .forEach(System.out::println);
    return MAP.values().stream() //
        .filter(myMusedata -> collection.contains(myMusedata.toString())) //
        .collect(Collectors.toList());
  }

  public static Collection<Musedata> allValues() {
    return Collections.unmodifiableCollection(MAP.values());
  }

  public static Stream<Musedata> official() {
    return allValues().stream().filter(Musedata::isOfficial);
  }
}
