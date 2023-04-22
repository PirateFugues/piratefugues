// code by jph
package tpf.plg.cad;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.Map.Entry;
import java.util.NavigableSet;

import sys.col.Colors;
import tpf.eng.dia.ChromaticHeptaUnicode;
import tpf.eng.dia.Hepta;
import tpf.eng.dia.HeptaFormat;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreEntry;
import tpf.gui.HeptaModifyMenu;
import tpf.gui.TicksRange;
import tpf.gui.row.MeasureRow;
import tpf.gui.row.ShapeObject;
import tpf.gui.row.ShapeType;
import tpf.gui.row.TickedRow;
import tpf.plg.ConditionPlugin;
import tpf.prj.bas.Condition;

public class HeptaFilterRow extends TickedRow {
  protected void enterPaint(Graphics2D graphics) {
    if (abstractPlugin instanceof ConditionPlugin) {
      boolean myBoolean = ((ConditionPlugin) abstractPlugin).getConditionBuilder().conditionSet.contains(Condition.Sevenish);
      if (myBoolean) {
        graphics.setColor(Colors.withAlpha(Colors.gold, 64)); // temporary, concept only
        graphics.fill(abstractPlugin.jViewport.getViewRect());
      }
    }
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    renderMeasureHelper(graphics, MeasureRow.measureHelperColor);
    // ---
    enterPaint(graphics);
    // ---
    Dimension dimension = jComponent_getSize();
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, dimension.height));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    Score score = scoreModel.myScore;
    TicksRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) score.hepta.keySet());
    // myTicksRange = new TicksRange(myTicksRange.min - myScoreModel.myScore.measure() * 2, myTicksRange.max);
    // int[] blocked = new int[rows];
    final int ref = scoreModel.myScore.keySignature.type();
    HeptaFormat heptaFormat = new ChromaticHeptaUnicode(ref);
    for (Entry<Integer, Hepta> entry : score.hepta.subMap(ticksRange.min, ticksRange.max).entrySet()) {
      int ticks = entry.getKey();
      Hepta hepta = entry.getValue();
      int pix = ticks * ticks_unit;
      // myGraphics.drawString("" + myEntry.getValue(), ticks * ticks_unit, 9);
      int index = hepta.getType(ref) - ref;
      String string = heptaFormat.format(hepta); // myDiatoneMap.toPlausibleString(ref, true);
      int width = Math.max(ticks_unit, fontMetrics.stringWidth(string));
      {
        Rectangle rectangle = new Rectangle(pix, 0, width, dimension.height);
        addShape(ShapeType.DIATONE_STRING, hepta, ScoreEntry.ticksMark(ticks), rectangle);
      }
      Color color = scoreModel.displayConfiguration.palette.getColor(index, 1, .5, 1);
      // scoreModel.displayConfiguration.palette.getColorCyclic(index, 1, .5, 1);
      graphics.setColor(color);
      graphics.drawString(string, pix, dimension.height - 2);
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    ShapeObject shapeObject = getShapeAt(mouseEvent.getPoint(), ShapeType.DIATONE_STRING);
    if (shapeObject == null) {
      int ticks = getTicksFromPoint(mouseEvent.getPoint());
      scoreModel.heptaModel.installDefault(ticks);
    } else {
      switch (shapeObject.shapeType) {
      case DIATONE_STRING:
        Hepta hepta = (Hepta) shapeObject.object;
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON1:
          HeptaModifyMenu heptaModifyMenu = new HeptaModifyMenu(hepta, scoreModel.myScore.keySignature) {
            @Override
            public void selectedAction(Hepta hepta) {
              scoreModel.heptaModel.installHepta(shapeObject.scoreEntry.ticks(), hepta);
            }
          };
          heptaModifyMenu.showRelative(jComponent, shapeObject.shape.getBounds());
          break;
        case MouseEvent.BUTTON3:
          scoreModel.heptaModel.remove(shapeObject.getTicks());
          break;
        }
        break;
      default:
        break;
      }
    }
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return ChordRow.row_height_min + zoom;
  }
}
