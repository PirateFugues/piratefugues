package snf;

import java.io.File;
import java.util.List;
import java.util.stream.Stream;

import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import tpf.cfg.LocalStatic;

@ReflectionMarker
public class SinfoniettaParam {
  @FieldSelectionCallback("piece")
  public String piece = "Bach_ViolinKeyboardSonatas.bwv1018_3";

  @ReflectionMarker
  public static List<String> piece() {
    File root = LocalStatic.getBranch("pages");
    return Stream.of(root.listFiles()).map(File::getName).sorted().toList();
  }

  public File pieceFolder() {
    return new File(LocalStatic.getBranch("pages"), piece);
  }

  public PagesContainer createPagesContainer() {
    return PagesContainer.get(pieceFolder());
  }
}
