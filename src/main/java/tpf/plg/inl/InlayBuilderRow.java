// code by jph
package tpf.plg.inl;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.util.NavigableSet;
import java.util.TreeSet;

import tpf.eng.mod.ScoreModel;
import tpf.gui.ColorUtil;
import tpf.gui.row.BuilderRow;
import tpf.syn.bld.InlayBuilderSubscriber;

class InlayBuilderRow extends BuilderRow {
  Integer lastTicks = null;
  NavigableSet<Integer> lastSet = new TreeSet<>();
  InlayBuilderSubscriber inlayBuilderSubscriber = new InlayBuilderSubscriber() {
    @Override
    public void searchStatus(boolean changed, NavigableSet<Integer> myNavigableSet, Integer myTicks) {
      lastSet = myNavigableSet;
      lastTicks = myTicks;
      if (changed)
        jComponent.repaint();
    }

    @Override
    public void detectedAt(int ticks, int voice) {
      // n.a.
    }

    @Override
    public void stateChanged(boolean searching) {
      jComponent.repaint();
    }
  };

  InlayBuilderRow(ScoreModel scoreModel) {
    scoreModel.inlayBuilderSubscribers.add(inlayBuilderSubscriber);
  }

  @Override
  protected final void renderShapes(Graphics2D graphics) {
    Dimension dimension = jComponent_getSize();
    // ---
    final boolean active = scoreModel.inlayBuilder.isSearching();
    if (active) {
      graphics.setPaint(new GradientPaint(0, 0, ColorUtil.alpha064(Color.WHITE), 0, dimension.height, ColorUtil.alpha128(Color.green)));
      for (int ticks : abstractPlugin.getTicksRange().capSet(lastSet))
        graphics.fillRect(ticks * ticks_unit, 0, ticks_unit, dimension.height);
      // ---
      if (!lastSet.isEmpty() && lastTicks != null) {
        int ticks = lastTicks;
        String myString = "\u21E7"; // "\u21B1";
        int width = graphics.getFontMetrics().stringWidth(myString);
        graphics.setFont(new Font(Font.DIALOG, Font.BOLD, dimension.height));
        graphics.setColor(ColorUtil.alpha192(Color.gray));
        graphics.drawString(myString, //
            ticks * ticks_unit + (ticks_unit - width) / 2, //
            dimension.height - 1);
      }
    } else {
      final boolean nonempty = scoreModel.repertoire.getMaximumTicks().isPresent();
      showMessage(graphics, "inlay search task active=" + active + ", or motif set empty=" + !nonempty);
    }
  }
}
