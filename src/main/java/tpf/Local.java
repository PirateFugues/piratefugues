package tpf;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
public class Local {
  public static final Local GLOBAL = ThePirateFugues.RESOURCE_LOCATOR.tryLoad(new Local());
  // ---
  public final BaseDirectory database = new BaseDirectory();
  public final BaseDirectory user = new BaseDirectory();
  public final BaseDirectory scores = new BaseDirectory();
  public final BaseDirectory _transient = new BaseDirectory();
  public File git;
  public File lilypond;
  public File pianoteq;
  public File lame;

  public List<File> getDataRoots() {
    return Arrays.asList(database.directory, scores.directory);
  }
  // ---
}
