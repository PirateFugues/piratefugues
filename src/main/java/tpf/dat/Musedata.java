// code by jph
package tpf.dat;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.bridge.io.ParentFileQ;
import ch.alpine.sonata.enc.ImportFileFilter;
import tpf.cfg.GlobalPtr;

public final class Musedata implements Comparable<Musedata> {
  /** accessed via toString() */
  private final String string;
  public final File directory;
  private final String description;
  private final int ordinal; // for fast sorting

  Musedata(String string, File directory, String description, int ordinal) {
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
    return directory.exists()
        ? Stream.of(directory.listFiles(new ImportFileFilter())) //
            .map(myFile -> new Tag(this, myFile)).sorted()
        : Stream.empty(); //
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
    return ParentFileQ.test(GlobalPtr.GLOBAL.database.directory, directory);
  }
}
