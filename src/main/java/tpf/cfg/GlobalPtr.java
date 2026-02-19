// code by jph
package tpf.cfg;

import java.io.File;
import java.util.List;

import ch.alpine.bridge.ref.ann.FieldExistingFile;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.sonata.utl.MidiDevSelection;

@ReflectionMarker
public class GlobalPtr {
  public static final GlobalPtr GLOBAL = LocalStatic.resourceLocator().tryLoad(new GlobalPtr());
  // ---
  public final ScoreDirectory database = new ScoreDirectory();
  public final ScoreDirectory scores = new ScoreDirectory();
  // ---
  public final MidiDevSelection midiPutSelection = new MidiDevSelection(true);
  public final MidiDevSelection midiGetSelection = new MidiDevSelection(false);
  // ---
  @FieldExistingFile
  public File lilypond;

  public boolean isValid() {
    return database.isValid() //
        && scores.isValid(); //
  }

  public List<File> getDataRoots() {
    return List.of(database.directory, scores.directory);
  }

  public static boolean check() {
    if (!GLOBAL.isValid())
      DialogFieldsEditor.block(null, GLOBAL, "Configuration").ifPresent(LocalStatic.resourceLocator()::trySave);
    return GLOBAL.isValid();
  }
}
