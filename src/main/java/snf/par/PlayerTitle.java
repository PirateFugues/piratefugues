package snf.par;

import java.util.List;

import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import eng.Dynamic;

@ReflectionMarker
public class PlayerTitle {
  public static final String SILENCE = "Silence";

  public static PlayerTitle silence() {
    return new PlayerTitle();
  }

  // ---
  @FieldSelectionCallback("titles")
  public String name = SILENCE;
  public Dynamic dynamic = Dynamic.MF;

  public List<String> titles() {
    return VoicePlayalongParam.LIST.stream() //
        .map(v -> v.name) //
        .toList();
  }

  public VoicePlayalongParam getPlayer() {
    return VoicePlayalongParam.getPlayer(name);
  }
}
