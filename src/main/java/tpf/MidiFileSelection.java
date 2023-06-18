// code by jph
package tpf;

import java.io.File;

import ch.alpine.bridge.ref.ann.FieldExistingFile;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
public class MidiFileSelection {
  @FieldExistingFile
  public File file = HomeDirectory.file();
}
