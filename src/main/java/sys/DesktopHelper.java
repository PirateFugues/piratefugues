// code by jph
package sys;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;

public enum DesktopHelper {
  ;
  /** invokes file open action.
   * for folders this is usually the explorer/nautilus
   * for txt files this is the text editor
   * etc.
   * 
   * @param path */
  public static void open(Path path) {
    if (Desktop.isDesktopSupported())
      try {
        Desktop.getDesktop().open(path.toFile());
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  /** @param string is address in browser
   * @throws URISyntaxException
   * @throws IOException */
  public static void browse(String string) {
    if (Desktop.isDesktopSupported())
      try {
        Desktop.getDesktop().browse(new URI(string));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  /** NOT SUPPORTED EVEN ON STANDARD PC
   * 
   * @param file */
  public static void browseFileDirectory(File file) {
    if (Desktop.isDesktopSupported())
      try {
        Desktop.getDesktop().browseFileDirectory(file);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }
}
