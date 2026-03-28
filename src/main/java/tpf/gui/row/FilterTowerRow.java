// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Map.Entry;
import java.util.Optional;

import ch.alpine.sonata.DodecatonicScale;
import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.Pitch;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.ScoreEntry;
import sys.mat.IntRange;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.syn.Tower;
import tpf.syn.bld.StackBuilder;

public class FilterTowerRow extends TowerRow { // for manual click to fix pitch
  private final StackBuilder stackBuilder;

  public FilterTowerRow(Collection<VoiceModel> collection, StackBuilder stackBuilder) {
    super(collection, stackBuilder);
    this.stackBuilder = stackBuilder;
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    super.lazyClicked(mouseEvent); // THIS IS NEW. NOT SURE IF THINGS GET MESSY
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    Tower tower = scoreModel.towerModel.getTowerOver(mouse_ticks);
    if (tower != null) {
      Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), EnumSet.of(ShapeType.NOTE));
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON1:
        case MouseEvent.BUTTON3:
          // if (myTower.filterToggle(getVoiceFromPointY(myMouseEvent).getIndex(), mouse_ticks))
          if (tower.filterToggle(shapeObject.scoreEntry.voice(), mouse_ticks))
            scoreModel.towerModel.install(tower);
          break;
        }
      }
    }
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    getIvory_zero();
    // BEGIN: shading of pitch range
    {
      IntRange ticksRange = abstractPlugin.getTicksRange();
      DodecatonicScale chromaticScale = scoreModel.myScore.keySignature.dodecatonicScale();
      final int height = 1 * ivory_unit;
      for (VoiceModel voiceModel : voiceModelList) {
        int voice = voiceModel.getIndex();
        if (!stackBuilder.voiceSpice.isBlocked(voice)) {
          final Color color = scoreModel.displayConfiguration.getColor(voice, .7, 1, .25);
          for (int ticks : ticksRange) {
            Pitch pitch = scoreModel.snapshot.scoreArray.getPitch(voice, ticks);
            if (pitch == null) {
              final PitchRange pitchRange = stackBuilder.getRange(voice, ticks);
              if (!pitchRange.isEmpty()) {
                final Ivory ivoryMin = chromaticScale.getIvory(pitchRange.min());
                final Point pointMin = getPoint(ticks, ivoryMin.ivory());
                final Ivory ivoryMax = chromaticScale.getIvory(pitchRange.max());
                final Point pointMax = getPoint(ticks, ivoryMax.ivory());
                {
                  graphics.setColor(color);
                  Rectangle rectangle = new Rectangle(ticks * ticks_unit, pointMax.y, ticks_unit, pointMin.y - pointMax.y);
                  graphics.fill(rectangle);
                }
                {
                  Rectangle rectangle = new Rectangle(ticks * ticks_unit, pointMin.y, ticks_unit, height);
                  graphics.setPaint(new GradientPaint( //
                      rectangle.x, rectangle.y, color, //
                      rectangle.x, rectangle.y + rectangle.height, ColorUtil.withAlpha(color, 16)));
                  graphics.fill(rectangle);
                }
                {
                  Rectangle rectangle = new Rectangle(ticks * ticks_unit, pointMax.y - height, ticks_unit, height);
                  graphics.setPaint(new GradientPaint( //
                      rectangle.x, rectangle.y, ColorUtil.withAlpha(color, 16), //
                      rectangle.x, rectangle.y + rectangle.height, color));
                  graphics.fill(rectangle);
                }
              }
            }
          }
        }
      }
    }
    // END: shading of pitch range
    // ---
    super.renderShapes(graphics);
    // ---
    for (Tower tower : scoreModel.towerModel.myTowerMap.values())
      for (VoiceModel voiceModel : voiceModelList) {
        final int voice = voiceModel.getIndex();
        for (Entry<ScoreEntry, Integer> entry : tower.pitchFilter.entrySet())
          if (entry.getKey().voice() == voice)
            renderPitchFilter(graphics, tower.ticks_offset + entry.getKey().ticks(), entry.getValue());
      }
  }
}
