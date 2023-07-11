package tpf.pag;

import java.util.List;
import java.util.Objects;

import ch.alpine.bridge.ref.ann.FieldFuse;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;

@ReflectionMarker
public class SoloistParam {
  public String composer = "Bach";
  public String book = "ViolinKeyboardSonatas";
  @FieldSelectionCallback("piece")
  public String piece = "bwv1014";
  @FieldSelectionCallback("mvt")
  public String mvt = "2";
  @FieldFuse
  public Boolean configuration = false;
  @FieldFuse
  public Boolean play = false;

  @ReflectionMarker
  public List<String> piece() {
    Musedata musedata = Musedatas.of(composer + "_" + book);
    return Objects.isNull(musedata) //
        ? List.of()
        : musedata.getTagList().stream() //
            .map(Tag::title) //
            .map(SoloistParam::title_piece) //
            .distinct() //
            .toList();
  }

  @ReflectionMarker
  public List<String> mvt() {
    Musedata musedata = Musedatas.of(composer + "_" + book);
    return Objects.isNull(musedata) //
        ? List.of()
        : musedata.getTagList().stream() //
            .map(Tag::title) //
            .filter(s -> s.startsWith(piece + "_")) //
            .map(s -> s.substring(piece.length() + 1)).toList();
  }

  public static String title_piece(String string) {
    int index = string.indexOf('_');
    return 0 < index//
        ? string.substring(0, index)
        : string;
  }

  public Musedata musedata() {
    return Musedatas.of(composer + "_" + book);
  }

  public Tag tag() {
    return Tag.from(musedata(), piece + (mvt.isBlank() ? "" : "_" + mvt));
  }
}
