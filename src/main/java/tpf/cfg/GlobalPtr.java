// code by jph
package tpf.cfg;

import java.io.File;
import java.util.List;
import java.util.Optional;

import ch.alpine.bridge.ref.ann.FieldExistingFile;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.sonata.utl.MidiDevSelection;
import ch.alpine.tensor.ext.HomeDirectory;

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
  public File lilypond = HomeDirectory.Downloads.resolve("").toFile();

  public boolean isValid() {
    return database.isValid() //
        && scores.isValid(); //
  }

  public List<File> getDataRoots() {
    return List.of(database.directory, scores.directory);
  }

  public static boolean check() {
    if (!GLOBAL.isValid()) {
      Optional<GlobalPtr> optional = DialogFieldsEditor.block(null, GLOBAL, "Configuration");
      if (optional.isPresent()) {
        LocalStatic.INSTANCE.resourceLocator().trySave(optional.orElseThrow());
      } else
        IO.println("object not available");
    }
    return GLOBAL.isValid();
  }
}
