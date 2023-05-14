// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.owl.demo.order.ParentFileRelation;
import tpf.Local;
import tpf.LocalItem;

public final class Musedata implements Comparable<Musedata> {
  /** keys are lowerCase! use mapKey for consistency */
  private static final Map<String, Musedata> map = new LinkedHashMap<>(); // for lookup by name

  // not case-sensitive
  private static String mapKey(String string) {
    return string.toLowerCase();
  }

  static {
    new DatabaseIndex(Local.getInstance().getDataRoots()) {
      @Override
      public void invokeMusedata(String string, File directory, String description) {
        if (!map.containsKey(mapKey(string))) {
          map.put(mapKey(string), //
              new Musedata(string, directory, description, map.size()));
        } else
          new RuntimeException("duplicate index " + directory.toString()).printStackTrace();
      }
    };
  }

  public static Musedata of(String string) {
    return map.get(mapKey(string));
  }

  public static List<Musedata> valuesOf(Collection<String> collection) {
    collection.stream() //
        .filter(myString -> !map.containsKey(mapKey(myString))) //
        .map(myString -> "unavailable musedata " + myString) //
        .forEach(System.out::println);
    return map.values().stream() //
        .filter(myMusedata -> collection.contains(myMusedata.toString())) //
        .collect(Collectors.toList());
  }

  public static Collection<Musedata> values() {
    return Collections.unmodifiableCollection(map.values());
  }

  // ---
  /** accessed via toString() */
  private final String string;
  public final File directory;
  private final String description;
  private final int ordinal; // for fast sorting

  private Musedata(String string, File directory, String description, int ordinal) {
    this.string = string;
    this.directory = directory;
    if (!directory.isDirectory())
      throw new RuntimeException(directory.toString());
    this.description = description;
    this.ordinal = ordinal;
  }

  public String get1stPart() {
    return string.split("_")[0];
  }

  public String get2ndPart() {
    String[] mySplit = string.split("_");
    return mySplit.length == 1 ? "" : mySplit[1];
  }

  /** @param myDefault
   * @return myDefault unless description is specified */
  public String getDescription(String myDefault) {
    return description == null ? myDefault : description;
  }

  public boolean isKeyModeComplete() {
    return !getTagStream() //
        .anyMatch(tag -> tag.getEncoding().hasKeyModeDatabaseRequest() && KeyModeDatabase.INSTANCE.getKeyMode(tag, true) == null);
  }

  /** returns a sorted set with {@link Tag}s associated to resources in the musedata directory */
  public Stream<Tag> getTagStream() {
    return directory.exists() ? Stream.of(directory.listFiles(new ImportFileFilter())) //
        .map(myFile -> new Tag(this, myFile)).sorted() : Stream.empty(); //
  }

  public List<Tag> getTagList() {
    return getTagStream().collect(Collectors.toList());
  }

  public Stream<String> getPrefixes() {
    OptionalInt optionalInt = getTagStream() //
        .mapToInt(tag -> {
          int index = tag.title.indexOf("_");
          return 0 < index ? index : tag.title.length();
        }) //
        .min();
    if (optionalInt.isPresent()) {
      int min = optionalInt.getAsInt();
      return getTagStream() //
          .map(tag -> tag.title.substring(0, min)) //
          .distinct(); //
    }
    return Stream.empty();
  }

  @Override
  public String toString() {
    return string;
  }

  @Override
  public int compareTo(Musedata musedata) {
    return Integer.compare(ordinal, musedata.ordinal);
  }

  public static Stream<Tag> toTagStream(Collection<Musedata> collection) {
    return collection.stream().flatMap(Musedata::getTagStream);
  }

  public boolean isOfficial() {
    return ParentFileRelation.INSTANCE.test(Local.getInstance().getFile(LocalItem.Database), directory);
  }

  public static Stream<Musedata> official() {
    return values().stream().filter(Musedata::isOfficial);
  }
}
