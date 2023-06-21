package tpf.cfg;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;

@ReflectionMarker
public class Local {
  public static final Local GLOBAL = LocalStatic.resourceLocator().tryLoad(new Local());
  // ---
  public final ScoreDirectory database = new ScoreDirectory();
  public final ScoreDirectory scores = new ScoreDirectory();
  // ---
  public File git;
  public File lilypond;
  public File pianoteq;
  public File lame;

  public boolean isValid() {
    return database.isValid() //
        && scores.isValid(); //
  }

  public List<File> getDataRoots() {
    return Arrays.asList(database.directory, scores.directory);
  }

  public static boolean check() {
    if (!GLOBAL.isValid())
      DialogFieldsEditor.show(null, GLOBAL, null, true, LocalStatic.resourceLocator()::trySave);
    return GLOBAL.isValid();
  }
}
