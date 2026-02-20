// code by jph
package tpf.cfg;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import ch.alpine.bridge.io.ResourceLocator;
import sys.dat.Manager;
import tpf.ThePirateFugues;

public enum LocalStatic {
  INSTANCE;

  public final ResourceLocator resourceLocator = ResourceLocator.of(ThePirateFugues.class);

  public File getBranch(String string) {
    Path path = resourceLocator.resolve(string);
    try {
      Files.createDirectories(path);
    } catch (IOException e) {
      e.printStackTrace();
    }
    return path.toFile();
  }

  public static ResourceLocator resourceLocator() {
    return INSTANCE.resourceLocator;
  }

  public Manager getUserManager(String string) {
    return new Manager(resourceLocator.properties(string));
  }

  public Manager getUserManager(Class<?> cls) {
    return new Manager(resourceLocator.properties(cls));
  }

  public File getProcessFile(Class<?> cls) {
    String myString = String.format("%08x_%s.all", System.nanoTime(), cls.getCanonicalName());
    File myFile = new File(getBranch("process"), myString);
    myFile.deleteOnExit();
    return myFile;
  }

  public static String getCredits() {
    return "code by jph, artwork and sound by mm";
  }

  public static String getYears() {
    return "2003, 2013, 2023";
  }

  public static String getLink() {
    // TODO TPF
    return "http://djtascha.de/the-pirate-fugues/";
  }
}
