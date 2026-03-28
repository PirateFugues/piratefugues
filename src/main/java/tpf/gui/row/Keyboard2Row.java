// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Map;
import java.util.Map.Entry;

import javax.swing.ImageIcon;

import ch.alpine.sonata.Joint;
import ch.alpine.sonata.Link;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.jnt.ScoreJoint0;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ColorUtil;
import tpf.gui.ComponentFactory;

// make this part of libraryFrame
public class Keyboard2Row extends AbstractRow {
  static final ImageIcon keyboard = ComponentFactory.getIcon("cover/pics.keyboard.png");
  static final int pitch_unit = 7;

  // public Map<Integer, Integer> myMap = new HashMap<>();
  public Keyboard2Row(ScoreModel scoreModel) {
    ticks_unit = 2;
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 515;
  }

  int getPitch(int pitch) {
    return (12 * 3 + 1 - pitch) * pitch_unit;
  }

  @Override
  protected void render(Graphics2D graphics) {
    int width = jComponent_getSize().width;
    graphics.drawImage(keyboard.getImage(), 0, 0, jComponent); // if this goes to the panel, the image export will not feature keyboard !
    // ---
    graphics.setColor(ColorUtil.alpha128(Color.GREEN));
    ScoreJoint0 scoreJoint0 = new ScoreJoint0(scoreModel.snapshot.scoreArray, 0, scoreModel.snapshot.scoreArray.ticks()); // not tested
    scoreJoint0.reduce();
    Map<Integer, Integer> map = scoreJoint0.getPitchMap();
    int max = 0;
    for (int cmp : map.values())
      max = Math.max(cmp, max);
    for (Entry<Integer, Integer> entry : map.entrySet()) {
      int sub = Math.min(entry.getValue() * 255 / max, 255);
      graphics.setColor(ColorUtil.alpha064(new Color(255 - sub, 255 - sub, 255)));
      graphics.fillRect(45, getPitch(entry.getKey()) - 2, width - 45, 5);
    }
    int ticks = 0;
    for (Joint joint : scoreJoint0.navigableMap.values()) {
      for (Relation relation : joint) {
        int pitch = relation.integer0;
        graphics.setColor(relation.link == Link.LIVE ? Color.RED : Color.GREEN);
        graphics.fillRect(45 + ticks * ticks_unit, getPitch(pitch) - 2, ticks_unit, 5);
      }
      ++ticks;
    }
    // for (Entry<Integer, Integer> myEntry : myMap.entrySet())
    // myGraphics.fillRect(45, getPitch(myEntry.getKey()) - 2, myEntry.getValue() / 5, 5);
    // myGraphics.setColor(colorAlpha(Color.magenta));
    // for (int c0 = 0; c0 < 24; ++c0) {
    // int piy = getPitch(c0);
    // myGraphics.drawLine(40, piy, 50, piy);
    // }
  }
}
