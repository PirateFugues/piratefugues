// code by jph
package tpf.plg.mus;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javax.swing.JComponent;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.tri.Triad;
import tpf.dat.cad.CadenceSheaf;
import tpf.dat.cad.CadenceStatic;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ColorUtil;

class CadenceStats {
  public static final int step = 2;
  final ScoreModel scoreModel;
  final JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics graphics) {
      Dimension dimension = getSize();
      graphics.setColor(ColorUtil.alpha064(Color.gray));
      graphics.fillRect(0, 0, dimension.width, dimension.height);
      CadenceSheaf cadenceSheaf = scoreModel.getCadenceSheaf();
      final List<Triad> list = cadenceSheaf.labelList();
      {
        Color color = scoreModel.displayConfiguration.palette.getColor(scoreModel.myScore.keyMode().ordinal() - 1, 1, 1, .5);
        graphics.setColor(color);
        int pix = 0;
        for (Triad triad : list) {
          int myInt = (int) (3 * Math.log(1 + cadenceSheaf.myTotal().get(triad)));
          graphics.fillRect(pix, dimension.height - myInt, step, myInt);
          pix += step;
        }
        graphics.setColor(ColorUtil.alpha192(Color.blue));
        String string = "" + cadenceSheaf.myTotal().get(list.get(0));
        FontMetrics fontMetrics = graphics.getFontMetrics();
        int wid = (dimension.width - fontMetrics.stringWidth(string));
        graphics.drawString(string, wid, 10);
      }
      // ---
      Set<KeyMode> set = EnumSet.allOf(KeyMode.class);
      set.remove(scoreModel.myScore.keyMode());
      {
        for (KeyMode keyMode : set) {
          CadenceSheaf cadenceSeparate = CadenceStatic.getDatabase().of(keyMode);
          Color color = scoreModel.displayConfiguration.palette.getColor(keyMode.ordinal() - 1, 1, 1, .7);
          graphics.setColor(color);
          int pix = 0;
          for (Triad triad : cadenceSeparate.labelList()) {
            int myInt = (int) (3 * Math.log(1 + cadenceSeparate.myTotal().get(triad)));
            graphics.drawLine(pix, dimension.height - myInt, pix + step, dimension.height - myInt);
            pix += step;
          }
        }
      }
    }
  };

  CadenceStats(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    jComponent.setPreferredSize(new Dimension(Theory.uniform.size() * step, 28));
  }
}
