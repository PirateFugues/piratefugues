// code by jph
package sys.gui;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import sys.Filename;

public enum ImageExport {
  ;
  public static void of(File file, BufferedImage bufferedImage) {
    try {
      ImageIO.write(bufferedImage, new Filename(file).extension(), file);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
