// code by jph
package tpf.plg.inl;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.util.Optional;

import ch.alpine.sonata.Torrent;
import sys.gui.MouseUtil;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.gui.row.StaffHeaderRow;
import tpf.plg.ScorePlugin;
import tpf.syn.Inlay;
import tpf.syn.InlayBuffer;

public class InlayHeaderRow extends StaffHeaderRow {
  public InlayHeaderRow(VoiceModel voiceModel, ScorePlugin scorePlugin) {
    super(voiceModel);
    // ---
    appendInlayBuilderSubscriber(voiceModel, scorePlugin);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // ---
    renderInlayBufferSize(graphics, Color.gray); // for available solutions
    // ---
    renderInlayHeader(graphics); // for installed inlays
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    Inlay inlay = voiceModel.getInlayOver(mouse_ticks);
    if (inlay != null) // has inlay in this area
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        if (MouseUtil.withCtrl(mouseEvent)) {
          inlay.setMaxLength(mouse_ticks - inlay.getOffset());
          voiceModel.updateInlay(inlay);
        }
        voiceModel.finalizeInlay(inlay);
        abstractPlugin.abstractFrame.setPlugin(inlay.switchTo());
        break;
      case MouseEvent.BUTTON3:
        voiceModel.deinstall(inlay);
        abstractPlugin.abstractFrame.setPlugin(inlay.switchTo());
        break;
      }
    else {
      // no inlay in this area, so install inlay
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.INLAY_SIZE);
        if (optional.isPresent()) {
          ShapeObject shapeObject = optional.orElseThrow();
          voiceModel.install(((InlayBuffer) shapeObject.object).toInlay(shapeObject.getTicks()));
        }
        break;
      }
    }
  }

  @Override
  public final void mouseMoved(MouseEvent mouseEvent) {
    Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.INLAY_SIZE);
    if (optional.isPresent()) {
      // ShapeObject shapeObject =
      // InlayBuffer myInlayBuffer = (InlayBuffer) myShapeObject.myObject;
      // System.out.println("here " + myInlayBuffer.myAttributesMap.size());
      // TODO TPF preview
    }
  }

  private void renderInlayHeader(Graphics2D graphics) {
    final int height = jComponent_getSize().height;
    for (Inlay inlay : voiceModel.inlayMap.values()) {
      Torrent torrent = inlay.getSelected();
      int pix = inlay.getOffset() * ticks_unit;
      graphics.setColor(ColorUtil.alpha064(ColorUtil.GLOBAL.insertedHint));
      graphics.fill3DRect(pix, 0, torrent.ticks() * ticks_unit, height, true);
      // ---
      graphics.setColor(Color.gray);
      String myString = inlay.getTitle();
      graphics.drawString(myString, pix + 1, height - 2);
    }
  }
}
