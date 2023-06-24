// code by jph
package tpf.gui.eng;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import tpf.gui.ttf.NotationFont;
import tpf.gui.ttf.NotationFonts;

// @XmlJavaTypeAdapter(AbstractNotationAdapter.class)
@ReflectionMarker
public abstract class AbstractNotation {
  private static List<AbstractNotation> list = new ArrayList<>();
  static {
    list.add(CoreNotation.instance);
    for (NotationFont notationFont : NotationFonts.allValues())
      list.add(new FontNotation(notationFont));
  }

  public static List<AbstractNotation> allValues() {
    return Collections.unmodifiableList(list);
  }

  private static Optional<AbstractNotation> valueOfUnsafe(String string) {
    return list.stream() //
        .filter(abstractNotation -> abstractNotation.toString().equalsIgnoreCase(string)) //
        .findAny();
  }

  public static AbstractNotation valueOf(String string) {
    return valueOfUnsafe(string).orElse(getDefault());
  }

  public static AbstractNotation getDefault() {
    return list.get(0);
  }

  public abstract AbstractRender supplyRender(RenderAttributes renderAttributes);
}
