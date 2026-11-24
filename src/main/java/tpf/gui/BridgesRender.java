// code by jph
package tpf.gui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.util.List;
import java.util.Map.Entry;

import ch.alpine.bridge.col.HuePalette;

import java.util.NavigableSet;
import java.util.Set;

import sys.mat.IntRange;
import tpf.gui.eng.ModernRender;
import tpf.gui.row.MultiVoiceRow;
import tpf.utl.lin.Bridge;
import tpf.utl.lin.Bridges;

public enum BridgesRender {
  ;
  public static void renderBridges(Graphics2D graphics, MultiVoiceRow multiVoiceRow, Set<Integer> set) {
    for (Bridges bridges : multiVoiceRow.scoreModel.ivoryProgression.myBridgesList)
      if (1 < bridges.delta_ticks)
        renderBridge(graphics, multiVoiceRow, set, bridges);
  }

  public static void renderBridge(Graphics2D graphics, MultiVoiceRow multiVoiceRow, Set<Integer> set, Bridges bridges) {
    Color color = HuePalette.LUMA.getColor(Math.abs(bridges.type), .8, 1, 0.75);
    Color colorL = HuePalette.LUMA.getColor(Math.abs(bridges.type), .8, 1, 0.5);
    IntRange ticksRange = multiVoiceRow.abstractPlugin.getTicksRange((NavigableSet<Integer>) bridges.navigableMap.keySet());
    for (Entry<Integer, List<Bridge>> entry : bridges.navigableMap.subMap(0, ticksRange.max()).entrySet()) {
      final int ticks = entry.getKey();
      for (Bridge bridge : entry.getValue())
        if (ticksRange.min() < bridge.end) {
          final int size = bridge.list.size() - 1;
          if (1 < size && set.contains(bridge.getVoice()))
            if (!bridge.isTrivial) {
              final int ivory = bridge.ivory;
              Point myPrev = multiVoiceRow.getPoint(ticks, ivory);
              Point myNext = multiVoiceRow.getPoint(ticks + size * bridges.delta_ticks, ivory + size * bridges.delta_ivory);
              float dx = myNext.x - myPrev.x;
              float dy = myNext.y - myPrev.y;
              float nrm = (float) (0.6 * multiVoiceRow.ticks_unit / Math.hypot(dx, dy));
              dx *= nrm;
              dy *= nrm;
              graphics.setPaint(new GradientPaint(myPrev.x, myPrev.y, color, myPrev.x + dx, myPrev.y + dy, colorL, true));
              graphics.drawLine(myPrev.x, myPrev.y, myNext.x, myNext.y);
              int count = 0;
              for (int voice : bridge.list) {
                if (!set.contains(voice)) {
                  graphics.setColor(colorL);
                  Point point = multiVoiceRow.getPoint(ticks + count * bridges.delta_ticks, ivory + count * bridges.delta_ivory);
                  Polygon polygon = ModernRender.getHeadPolygon(multiVoiceRow.ivory_unit, point.x, point.y);
                  graphics.drawPolygon(polygon);
                }
                ++count;
              }
            }
        }
    }
  }
}
