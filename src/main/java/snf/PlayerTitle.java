package snf;

import java.util.List;

import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.ArgMin;
import ch.alpine.tensor.ext.EditDistance;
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
    return VoicePlayalongParam.LIST.stream().map(v -> v.name).toList();
  }

  public VoicePlayalongParam getPlayer() {
    int index = ArgMin.of(VoicePlayalongParam.LIST.stream() //
        .map(v -> v.name) //
        .map(EditDistance.function(name)) //
        .toList());
    return VoicePlayalongParam.LIST.get(index);
  }
}
