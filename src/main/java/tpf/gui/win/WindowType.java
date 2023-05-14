// code by jph
package tpf.gui.win;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import tpf.eng.mod.GitTagModel;
import tpf.eng.mod.ScoreModel;
import tpf.plg.Plugin;

public enum WindowType {
  composer(EnumSet.of(Plugin.Editor, Plugin.Inlay, Plugin.Tower, Plugin.Fugal, Plugin.Piano)), //
  macro(EnumSet.of(Plugin.Keyboard, Plugin.Public, Plugin.Macro)), //
  library(EnumSet.of(Plugin.Config, Plugin.Style, Plugin.Musedata, Plugin.Criteria, Plugin.Cadence, Plugin.Rating, Plugin.Version)), //
  ;

  /** unmodifiable */
  final Set<Plugin> set;

  private WindowType(Set<Plugin> set) {
    this.set = Collections.unmodifiableSet(set);
  }

  public AbstractFrame createAbstractFrame(ScoreModel scoreModel) {
    Set<Plugin> myCopy = EnumSet.copyOf(set);
    if (!(scoreModel instanceof GitTagModel))
      myCopy.remove(Plugin.Version);
    return customizedFrame(toString(), scoreModel, set);
  }
  // static AbstractFrame createSquare(ScoreModel myScoreModel) {
  // return customizedFrame("square", myScoreModel, EnumSet.of(Plugin.Measure, Plugin.Karaoke, Plugin.Selector));
  // }

  // could take in list instead of set
  public static AbstractFrame customizedFrame(String string, ScoreModel scoreModel, Set<Plugin> set) {
    return new AbstractFrame(scoreModel, set) {
      @Override
      public String getWindowName() {
        return string;
      }
    };
  }
}
