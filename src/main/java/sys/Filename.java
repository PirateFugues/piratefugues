// code by jph
package sys;

import java.io.File;
import java.io.Serializable;

public class Filename implements Serializable, Comparable<Filename> {
  private final File file;
  private final String title;
  private final String extension;

  public Filename(File file) {
    this.file = file;
    String string = file.getName();
    int index = string.lastIndexOf('.');
    if (0 <= index) {
      title = string.substring(0, index);
      extension = string.substring(index + 1);
    } else {
      title = string;
      extension = "";
    }
  }

  public File file() {
    return file;
  }

  public String title() {
    return title;
  }

  public String extension() {
    return extension;
  }

  public boolean hasExtension(String string) {
    return extension.equalsIgnoreCase(string);
  }

  /** @param string if null, produces file with title only, for instance to use as a directory
   * @return */
  public File withExtension(String string) {
    return new File(file.getParentFile(), title + (string == null ? "" : "." + string));
  }

  @Override
  public int compareTo(Filename filename) {
    return file.compareTo(filename.file);
  }

  @Override
  public boolean equals(Object object) {
    if (object instanceof Filename) {
      Filename filename = (Filename) object;
      return file.equals(filename.file);
    }
    return false;
  }

  @Override
  public int hashCode() {
    return file.hashCode();
  }
}
