// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.Map.Entry;
import java.util.NavigableMap;

import sys.col.Colors;
import sys.mat.OrderedTuple;
import tpf.eng.mod.VoiceModel;
import tpf.eng.mus.ScoreEntry;
import tpf.gui.TicksRange;
import tpf.syn.InlayBuffer;

/** row displays information associated to single voice */
public abstract class StaffHeaderRow extends TickedRow {
  protected static final Color nada_insertionColor = new Color(220, 240, 200);
  static final Color emptyColor = new Color(192, 192, 0, 192);
  // ---
  protected final VoiceModel voiceModel;

  public StaffHeaderRow(VoiceModel voiceModel) {
    this.voiceModel = voiceModel;
    scoreModel = voiceModel.scoreModel;
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    renderMeasureHelper(graphics, MeasureRow.measureHelperColor); // ???
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 10 + zoom * 2;
  }

  // -------------------------------------------
  void renderTowers(Graphics2D graphics) {
    final int height = jComponent_getSize().height;
    // ---
    if (scoreModel.towerModel.myTowerMap.isEmpty()) {
      graphics.setColor(emptyColor);
      int pix = ticks_unit * voiceModel.cursor_ticks + ticks_unit / 2;
      graphics.drawRect(pix - 1, 0, 2, height - 1);
    }
  }

  // used by inlatHdr, EdtHdr
  protected void renderInlayBufferSize(Graphics2D graphics, Color color) {
    final int height = jComponent_getSize().height;
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, height));
    TicksRange ticksRange = abstractPlugin.getTicksRange();
    NavigableMap<Integer, InlayBuffer> navigableMap = OrderedTuple.cutMap( //
        scoreModel.inlayBuilder.injectionMap.subMap( //
            ScoreEntry.ticksMark(ticksRange.min), //
            ScoreEntry.ticksMark(ticksRange.max)),
        voiceModel.getIndex());
    // TicksRange myTicksRange = myAbstractPlugin.getTicksRange((NavigableSet<Integer>) myNavigableMap.keySet()); // risk of concurrent exception
    for (Entry<Integer, InlayBuffer> entry : ticksRange.capMap(navigableMap).entrySet()) {
      InlayBuffer inlayBuffer = entry.getValue();
      renderInlaySize(graphics, color, height, entry.getKey(), inlayBuffer);
    }
    // myNavigableMap.entrySet().stream().filter(e -> myTicksRange.inRange(e)).forEach(
  }

  private void renderInlaySize(Graphics2D graphics, Color color, int height, int ticks, InlayBuffer inlayBuffer) {
    int pix = ticks * ticks_unit;
    int value = inlayBuffer.upperBoundSize();
    Shape shape = new Rectangle(pix, 0, ticks_unit, height);
    addShape(ShapeType.INLAY_SIZE, inlayBuffer, new ScoreEntry(ticks, voiceModel.getIndex()), shape);
    graphics.setPaint(new GradientPaint(pix, 0, Colors.alpha064(Color.gray), pix + ticks_unit, height, Colors.alpha064(Color.white)));
    graphics.fill(shape);
    graphics.setColor(color);
    String string = "" + value;
    int width = graphics.getFontMetrics().stringWidth(string);
    graphics.drawString(string, pix + (ticks_unit - width) / 2, height - 2);
  }
}
