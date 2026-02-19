// code by jph
package tpf.plg.fug;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.List;
import java.util.Optional;

import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.Scale;
import tpf.eng.mod.VoiceModel;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.gui.row.FilterTowerRow;
import tpf.syn.bld.FugalBuilder;
import tpf.syn.bld.Seed;
import tpf.syn.bld.StackBuilder;

class FugalRow extends FilterTowerRow {
  private static final Color seedShading = new Color(255, 128, 0, 128);
  // ---
  private Seed seedPressed = null;
  private Ivory ivoryPressed = null;
  private Point pointPressed = null;

  FugalRow(List<VoiceModel> voiceModelList, StackBuilder stackBuilder) {
    super(voiceModelList, stackBuilder);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // ---
    FugalBuilder fugalBuilder = scoreModel.fugalBuilder;
    if (fugalBuilder.configuration_mode())
      for (Seed seed : fugalBuilder.seedSet)
        if (seed.scoreEntry.voice() == getFirstVoiceModel().getIndex()) {
          int lup = pitch2pixel(seed.getPitchRange().max()) - ivory_unit; // / 2
          int ldn = pitch2pixel(seed.getPitchRange().min()) + ivory_unit; // / 2
          Rectangle myRectangle = new Rectangle(seed.scoreEntry.ticks() * ticks_unit, lup, ticks_unit, ldn - lup + 1);
          addShape(ShapeType.FUGALSEED, seed, seed.scoreEntry, myRectangle);
          // ---
          graphics.setColor(seedShading);
          graphics.fill3DRect(myRectangle.x, myRectangle.y, myRectangle.width, myRectangle.height, true);
          // ---
          renderVariations(graphics, seed.scoreEntry.ticks(), fugalBuilder.startPitches(seed));
          renderPitchFilter(graphics, seed.scoreEntry.ticks(), seed.pitch);
        }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    super.lazyClicked(mouseEvent);
    // ---
    if (scoreModel.fugalBuilder.configuration_mode()) {
      boolean myBoolean = false;
      int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
      int white = getWhite(mouseEvent.getPoint());
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1: // left
        scoreModel.fugalBuilder.addSeed(getFirstVoiceModel().getIndex(), mouse_ticks, white);
        myBoolean = true;
        break;
      case MouseEvent.BUTTON3: // left
        myBoolean = scoreModel.fugalBuilder.seedSet.remove(mouse_ticks);
        break;
      }
      if (myBoolean)
        scoreModel.requestTickedRepaint();
    }
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    // super.mousePressed(myMouseEvent); note edit
    Scale scale = scoreModel.myScore.keySignature.dodecatonicScale();
    if (scoreModel.fugalBuilder.configuration_mode()) {
      seedPressed = null;
      Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.FUGALSEED);
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        Seed seed = (Seed) shapeObject.object;
        seedPressed = seed;
        ivoryPressed = scale.getIvory(seed.pitch);
        pointPressed = mouseEvent.getPoint();
      }
    }
  }

  @Override
  public void lazyDragged(MouseEvent mouseEvent) {
    // super.mouseDragged(myMouseEvent);
    Scale scale = scoreModel.myScore.keySignature.dodecatonicScale();
    if (scoreModel.fugalBuilder.configuration_mode())
      if (seedPressed != null) {
        VoiceModel voiceModel = getFirstVoiceModel();
        int piy = pointPressed.y - mouseEvent.getPoint().y;
        PitchRange pitchRange = scoreModel.clefBoundsModel.getPitchRange(voiceModel.voice.clef);
        int lower = scale.getTone(pitchRange.min()).ivory().white();
        int upper = scale.getTone(pitchRange.max()).ivory().white();
        seedPressed.pitch = Math.min(Math.max(lower, ivoryPressed.add(piy / ivory_unit).white()), upper);
        scoreModel.requestTickedRepaint();
      }
  }

  // @Override
  // public void mouseReleased(MouseEvent myMouseEvent) {
  // }
  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    super.mouseWheelMoved_Plain(mouseWheelEvent, mouse_ticks, wheelRotation);
    // ---
    if (scoreModel.fugalBuilder.configuration_mode()) {
      Optional<ShapeObject> optional = getShapeAt(mouseWheelEvent.getPoint(), ShapeType.FUGALSEED);
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        Seed seed = (Seed) shapeObject.object;
        seed.pitch_width = Math.min(Math.max(0, seed.pitch_width - wheelRotation), 7);
        scoreModel.fugalBuilder.ivory_width_default = seed.pitch_width;
        scoreModel.requestTickedRepaint();
      }
    }
  }
}
