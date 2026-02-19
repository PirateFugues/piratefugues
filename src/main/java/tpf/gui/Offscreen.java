// code by jph
package tpf.gui;

import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;

import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.sca.Ceiling;
import ch.alpine.tensor.sca.Floor;
import sys.dat.Manager;
import tpf.eng.mod.ScoreModel;
import tpf.gui.win.AbstractFrame;
import tpf.gui.win.WindowType;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.prj.bas.Condition;

// TODO TPF name is too generic
public enum Offscreen {
  ;
  // ??? see MonoEvolution how to ideally take pictures
  /** no blank measures are added
   * 
   * @param manager typically TagModel.manager, or new Manager()
   * @param score
   * @param zoom
   * @param plugin
   * @param beg
   * @param end
   * @param append
   * @return */
  public static BufferedImage scoreView( //
      Manager manager, Score score, int zoom, Plugin plugin, int beg, int end, boolean append) {
    int ticks_unit = ScorePlugin.getTicks_unit(zoom, score.measure());
    // ---
    final int pix = beg * ticks_unit;
    final int width = (end - beg) * ticks_unit + (append ? 1 : 0);
    // ---
    ScoreModel scoreModel = new ScoreModel(manager, score, Condition.scoremodelDefault);
    AbstractFrame abstractFrame = WindowType.customizedFrame(plugin.toString(), scoreModel, Collections.singleton(plugin));
    abstractFrame.setPlugin(plugin);
    abstractFrame.setZoom(zoom); // could take all properties from manager, otherwise PROBLEMS if not copied!?
    scoreModel.fireChange(0, score.ticks());
    BufferedImage bufferedImage = abstractFrame.getAbstractPlugin().getImage(pix, width);
    scoreModel.destroy();
    return bufferedImage;
  }

  public static List<BufferedImage> scoreView( //
      Score score, int zoom, Plugin plugin, int measuresPerLine, boolean append) {
    ScoreModel scoreModel = new ScoreModel(new Manager(), score, Condition.scoremodelDefault);
    int measure = score.measure();
    int measures = score.measures();
    Scalar fraction = Rational.of(measures, measuresPerLine);
    int f_total = Floor.intValueExact(fraction) * measuresPerLine;
    int c_total = Ceiling.intValueExact(fraction) * measuresPerLine;
    scoreModel.setBlank(c_total - f_total);
    // ---
    AbstractFrame abstractFrame = WindowType.composer.createAbstractFrame(scoreModel);
    abstractFrame.setPlugin(plugin);
    abstractFrame.setZoom(zoom);
    scoreModel.fireChange(0, score.ticks());
    int ticks_unit = abstractFrame.getTicks_unit();
    final int width = measuresPerLine * measure * ticks_unit + (append ? 1 : 0);
    List<BufferedImage> list = new LinkedList<>();
    for (int c0 = 0; c0 < score.measures(); c0 += measuresPerLine)
      list.add(abstractFrame.getAbstractPlugin().getImage(c0 * measure * ticks_unit, width));
    scoreModel.destroy(); // in order to close model but not to manifest any changes
    return list;
  }

  public static BufferedImage macroView(Score score, int zoom, Plugin plugin) {
    ScoreModel scoreModel = new ScoreModel(new Manager(), score, Condition.scoremodelDefault);
    AbstractFrame abstractFrame = WindowType.customizedFrame("lib", scoreModel, EnumSet.of(plugin));
    // myAbstractFrame.setPlugin(myPlugin);
    abstractFrame.setZoom(zoom);
    scoreModel.fireChange(0, score.ticks());
    int measure = score.measure();
    int total_ticks = score.measures() * measure;
    BufferedImage bufferedImage = abstractFrame.getAbstractPlugin().getImage(0, total_ticks * abstractFrame.getTicks_unit() + 1);
    scoreModel.destroy();
    return bufferedImage;
  }
}
