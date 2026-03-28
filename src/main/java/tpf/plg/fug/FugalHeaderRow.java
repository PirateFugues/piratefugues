// code by jph
package tpf.plg.fug;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.row.StackHeaderRow;
import tpf.syn.bld.FugalBuilder;
import tpf.syn.bld.Seed;

class FugalHeaderRow extends StackHeaderRow {
  FugalHeaderRow(VoiceModel voiceModel, FugalBuilder fugalBuilder) {
    super(voiceModel, fugalBuilder);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // ---
    FugalBuilder fugalBuilder = (FugalBuilder) stackBuilder;
    int height = jComponent_getSize().height;
    if (fugalBuilder.configuration_mode()) {
      graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, height));
      // FontMetrics myFontMetrics = myGraphics.getFontMetrics();
      for (Seed seed : fugalBuilder.seedSet)
        if (seed.scoreEntry.voice() == voiceModel.getIndex()) {
          int pix = seed.scoreEntry.ticks() * ticks_unit;
          int size = fugalBuilder.startPitches(seed).size();
          int maxe = fugalBuilder.maxLength(seed);
          graphics.setColor(ColorUtil.alpha064(size == 0 ? Color.red : ColorUtil.GLOBAL.nada_insertionColor));
          graphics.fill3DRect(pix, 0, ticks_unit, height, true);
          graphics.setColor(Color.gray);
          String string = size + " " + maxe;
          // int width = myFontMetrics.stringWidth(myString);
          graphics.drawString(string, pix, height - 2);
        }
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    final int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    FugalBuilder fugalBuilder = (FugalBuilder) stackBuilder;
    int voice = voiceModel.getIndex();
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON2: {
      boolean myBoolean = fugalBuilder.finishRequest(voice, mouse_ticks);
      if (myBoolean) {
        // Factorization.factor(myScoreModel.myScore);
        scoreModel.requestTickedRepaint();
      }
      break;
    }
    }
  }
}
