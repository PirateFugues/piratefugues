// code by jph
package tpf.plg.pia;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

import tpf.gui.row.StackBuilderRow;
import tpf.syn.bld.PianoBuilder;

public class PianoBuilderRow extends StackBuilderRow {
  public static final Color builderShading = new Color(64, 64, 255, 64);
  // ---
  final PianoBuilder pianoBuilder;

  public PianoBuilderRow(PianoBuilder pianoBuilder) {
    super(pianoBuilder);
    this.pianoBuilder = pianoBuilder;
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    if (!pianoBuilder.sortedMap.isEmpty()) {
      int beg = pianoBuilder.sortedMap.firstKey();
      int end = pianoBuilder.sortedMap.lastKey();
      int ticks_unit = abstractPlugin.getTicks_unit();
      graphics.setColor(builderShading);
      graphics.fill3DRect(beg * ticks_unit, 0, (end - beg + 1) * ticks_unit, jComponent_getSize().height, true);
    }
    // ---
    super.renderShapes(graphics);
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    if (scoreModel.canEditTorrents()) {
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        if (mouse_ticks < scoreModel.ticksWithBlank())
          stackBuilder.stepForward(mouse_ticks - 1, null);
        break;
      }
    } else {
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        pianoBuilder.advance();
        break;
      case MouseEvent.BUTTON2: {
        // myStackBuilder.finalizeStack(); // untested
        boolean myBoolean = stackBuilder.clearStack();
        if (myBoolean)
          stackBuilder.clearConfiguration();
        jComponent.repaint();
        break;
      }
      case MouseEvent.BUTTON3:
        pianoBuilder.stepBack();
        break;
      }
    }
  }
}
