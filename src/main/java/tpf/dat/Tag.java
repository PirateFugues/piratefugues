// code by jph
package tpf.dat;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.Encodings;
import ch.alpine.tensor.ext.PathName;

/** Tag stores musedata type and file name. Tag uniquely identifies a score in the database. */
public class Tag implements Comparable<Tag> {
  /** @param string is for instance "User_Selfmade.prelude"
   * @return */
  public static Tag fromString(String string) {
    int index = string.indexOf('.');
    try {
      return Tag.from( //
          Musedatas.of(string.substring(0, index)), //
          string.substring(index + 1));
    } catch (Exception exception) {
      System.out.println("tag creation failed: " + string);
    }
    return null;
  }

  public static Optional<Tag> from(File file) {
    return Musedatas.allValues().stream() // some redundancy going on here
        .filter(musedata -> musedata.directory.equals(file.getParentFile())) //
        .map(musedata -> from(musedata, PathName.of(file.toPath()).title())) //
        .findFirst();
  }

  public static Tag from(Musedata musedata, String title) {
    return musedata.getTagStream() //
        .filter(tag -> tag.title.equalsIgnoreCase(title)) //
        .findFirst() //
        .orElse(null);
  }

  public static Tag findByTitle(String title) {
    List<Tag> list = findAllByTitle(title);
    if (1 < list.size()) {
      // throw runtime exception! or return null, check what's best...
      String string = title + " matches " + list.size() + " scores";
      new RuntimeException(string).printStackTrace();
      System.out.println(string);
      list.forEach(System.out::println);
    }
    return list.isEmpty() ? null : list.get(0);
  }

  public static List<Tag> findAllByTitle(String title) {
    return Musedata.toTagStream(Musedatas.allValues()) //
        .filter(tag -> tag.title.equalsIgnoreCase(title)) //
        .collect(Collectors.toList());
  }

  // ---
  public final Musedata musedata;
  public final String title;
  public final File file;

  /** @param musedata
   * @param file points to an existing resource, otherwise an exception is thrown */
  public Tag(Musedata musedata, File file) {
    this.musedata = musedata;
    this.file = file;
    this.title = PathName.of(file.toPath()).title();
    if (!file.exists())
      throw new RuntimeException(file + " does not exist");
  }

  public Encoding getEncoding() {
    return Encodings.INSTANCE.getEncoding(file.toPath()).orElseThrow();
  }

  public String title() {
    return title;
  }

  @Override
  public int compareTo(Tag tag) {
    final int cmp = musedata.compareTo(tag.musedata);
    return cmp != 0 //
        ? cmp
        : title.toLowerCase().compareTo(tag.title.toLowerCase());
  }

  @Override
  public boolean equals(Object object) {
    Tag tag = (Tag) object;
    // TODO TPF can simplify
    return tag == null //
        ? false
        : musedata.equals(tag.musedata) && title.equalsIgnoreCase(tag.title);
  }

  @Override
  public int hashCode() {
    return musedata.hashCode() + title.toLowerCase().hashCode(); // corresponds to equalsIgnoreCase
  }

  @Override
  public String toString() {
    return musedata + "." + title;
  }
}
