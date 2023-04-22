// code by jph
package usr.dat.jrp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.LinkedList;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public enum JsonIterator {
  ;
  private static List<String> getStream() {
    try (InputStream inputStream = new FileInputStream(new File(JosquinProject.root, "20160819.jrp.json"))) {
      try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {
        return bufferedReader.lines().collect(Collectors.toList());
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return new LinkedList<>();
  }

  public static NavigableSet<String> getJsonId7() {
    NavigableSet<String> set = new TreeSet<>();
    getStream().stream() //
        .filter(myString -> myString.startsWith("\t\"id\"\t\t:\t\"")) //
        .map(myString -> myString.substring(10, 10 + 7)) //
        .forEach(set::add);
    return set;
  }

  public static NavigableSet<String> getJsonId8() {
    NavigableSet<String> set = new TreeSet<>();
    getStream().stream() //
        .filter(string -> string.startsWith("\t\t{\"id\":\"")) //
        .map(string -> string.substring(9, string.indexOf('\"', 12))) //
        .forEach(set::add);
    {
      Set<String> hash = set.stream() //
          .map(string -> string.substring(0, 7)) //
          .collect(Collectors.toSet());
      Set<String> myJsonHash = getJsonId7();
      myJsonHash.removeAll(hash);
      set.addAll(myJsonHash);
    }
    return set;
  }
}
