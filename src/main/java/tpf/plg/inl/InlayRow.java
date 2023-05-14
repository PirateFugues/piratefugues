// code by jph
package tpf.plg.inl;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Stack;

import ch.alpine.tensor.ext.Integers;
import sys.mat.OrderedTuple;
import tpf.eng.Note;
import tpf.eng.mod.VoiceModel;
import tpf.eng.mus.Attributes;
import tpf.eng.mus.Relation;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.gui.TicksRange;
import tpf.gui.row.MultiVoiceRow;
import tpf.gui.row.ShapeObject;
import tpf.gui.row.ShapeType;
import tpf.plg.ScorePlugin;
import tpf.syn.Inlay;
import tpf.syn.InlayBuffer;
import tpf.syn.Torrent;

class InlayPreview {
  ScoreEntry scoreEntry;
  Attributes attributes;
  Inlay inlay;
}

/** supports only one voice */
public final class InlayRow extends MultiVoiceRow {
  InlayPreview inlayPreview = null;

  public InlayRow(VoiceModel voiceModel, ScorePlugin scorePlugin) {
    super(Arrays.asList(voiceModel));
    appendInlayBuilderSubscriber(voiceModel, scorePlugin);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    getIvory_zero();
    VoiceModel voiceModel = getFirstVoiceModel();
    // ---
    int height = jComponent_getSize().height;
    renderDynamics(graphics, voiceModel, false, height);
    // ---
    // BEGIN: shading of inlay areas
    for (Inlay inlay : voiceModel.myInlayMap.values())
      for (int ticks : inlay.variations.keySet()) {
        Integer ticks_next = inlay.variations.higherKey(ticks);
        ticks_next = ticks_next == null ? inlay.getOffset() + inlay.total_ticks : ticks_next;
        int size = inlay.getVariationsSize(ticks);
        if (0 < size) {
          graphics.setColor(size == 1 ? shading_single : shading_multi);
          graphics.fillRect(ticks * ticks_unit, 0, (ticks_next - ticks) * ticks_unit, height);
        }
      }
    // END: shading of inlay areas
    // ---
    // BEGIN: shading of material; construction of convex hull of motifs
    Rectangle rectangle = abstractPlugin.jViewport_getViewRect();
    final int left = rectangle.x / ticks_unit;
    final int right = (rectangle.x + rectangle.width) / ticks_unit;
    for (Entry<ScoreEntry, Torrent> entry : scoreModel.repertoire.navigableMap.entrySet()) {
      ScoreEntry scoreEntry = entry.getKey();
      if (scoreEntry.voice() == voiceModel.getIndex()) {
        int ticks = scoreEntry.ticks();
        Torrent torrent = entry.getValue();
        boolean notVisible = ticks + torrent.ticks() < left || right < ticks;
        if (!notVisible) {
          List<Point2D> list = new ArrayList<>();
          for (Note note : torrent) {
            int piy = ivory_zero - ivory_unit * note.getTone().ivory().ivory();
            int pix = ticks * ticks_unit;
            ticks += note.getTicks();
            int pjx = ticks * ticks_unit;
            int lev = 2 * ivory_unit;
            list.add(new Point2D.Double(pix, piy - lev));
            list.add(new Point2D.Double(pix, piy + lev));
            list.add(new Point2D.Double(pjx, piy - lev));
            list.add(new Point2D.Double(pjx, piy + lev));
          }
          Stack<Point2D> stack = ConvexHull.grahamScan(list);
          Path2D path2D = new Path2D.Double();
          {
            Point2D point2D = stack.pop();
            path2D.moveTo(point2D.getX(), point2D.getY());
          }
          while (!stack.isEmpty()) {
            Point2D point2D = stack.pop();
            path2D.lineTo(point2D.getX(), point2D.getY());
          }
          path2D.closePath();
          // ---
          graphics.setColor(scoreModel.displayConfiguration.getColor(torrent.attributes, 1, .6, .15));
          graphics.fill(path2D);
          addShape(ShapeType.MOTIF_TORRENT, torrent, scoreEntry, path2D);
        }
      }
    }
    // END: shading of material
    // ---
    super.renderShapes(graphics);
    // ---
    final int boxInterval = getAttributeBoxHeight();
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, boxInterval));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    TicksRange ticksRange = abstractPlugin.getTicksRange();
    NavigableMap<Integer, InlayBuffer> navigableMap = OrderedTuple.cutMap( //
        scoreModel.inlayBuilder.injectionMap.subMap( //
            ScoreEntry.ticksMark(ticksRange.min), //
            ScoreEntry.ticksMark(ticksRange.max)),
        voiceModel.getIndex());
    for (Entry<Integer, InlayBuffer> entry : navigableMap.entrySet()) {
      int index = 0;
      int ticks = entry.getKey();
      for (Entry<Attributes, Integer> attributesEntry : entry.getValue().attributesMap.entrySet()) {
        Attributes attributes = attributesEntry.getKey();
        final int pix = ticks * ticks_unit;
        // int piy = (myScoreModel.myInlayBuilder.stackedDisplay ? index : myAttributes.getIndex()) * boxHeight;
        int piy = index * boxInterval;
        graphics.setColor(scoreModel.displayConfiguration.getColor(attributes, .6, 1, .25));
        Shape shape = new Rectangle2D.Double(pix, piy, ticks_unit, boxInterval - 1);
        graphics.fill(shape);
        addShape(ShapeType.INLAY_ATTRIBUTES, attributes, new ScoreEntry(ticks, voiceModel.getIndex()), shape);
        // myGraphics.setColor(Colors.alpha128(myColor.darker()));
        graphics.setColor(scoreModel.displayConfiguration.getColor(attributes, .9, .55, .5));
        String string = "" + attributesEntry.getValue();
        int width = fontMetrics.stringWidth(string);
        graphics.drawString(string, pix + (ticks_unit - width) / 2, piy + boxInterval - 2);
        ++index;
      }
    }
    // ---
    for (Inlay inlay : voiceModel.myInlayMap.values()) {
      for (Entry<Integer, NavigableSet<Relation>> entry : inlay.variations.entrySet())
        renderVariations(graphics, entry.getKey(), entry.getValue());
      for (Entry<Integer, Integer> entry : inlay.pitchFilter.entrySet())
        renderPitchFilter(graphics, entry.getKey(), entry.getValue());
    }
    // ---
    if (inlayPreview != null)
      shadeTorrents(graphics, inlayPreview.scoreEntry.ticks(), inlayPreview.inlay.finalList, 8 * scoreModel.myScore.measure());
  }

  private int getAttributeBoxHeight() {
    return ivory_unit * 2;
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    // int index = myMouseEvent.getPoint().y / getAttributeBoxHeight();
    VoiceModel voiceModel = getFirstVoiceModel();
    Inlay inlay = voiceModel.getInlayOver(mouse_ticks);
    if (inlay != null) { // has inlay in this area
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
      case MouseEvent.BUTTON3:
        if (inlay.filterToggle(mouse_ticks))
          voiceModel.updateInlay(inlay);
        break;
      }
    } else {
      // no Inlay in this area, so try to install Inlay of a specific attribute
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1: {
        {
          ShapeObject shapeObject = getShapeAt(mouseEvent.getPoint(), EnumSet.of(ShapeType.INLAY_ATTRIBUTES, ShapeType.NOTE));
          if (shapeObject != null) {
            switch (shapeObject.shapeType) {
            case INLAY_ATTRIBUTES:
              // TODO check if ticks == mouse_ticks
              Integers.requireEquals(shapeObject.scoreEntry.ticks(), mouse_ticks);
              InlayBuffer inlayBuffer = scoreModel.inlayBuilder.injectionMap.get(shapeObject.scoreEntry);
              inlay = inlayBuffer.toInlay(mouse_ticks, ((Attributes) shapeObject.object).getIndex());
              if (inlay != null) {
                deinstallPreview();
                voiceModel.install(inlay);
              }
              break;
            case NOTE:
              if (!voiceModel.voice.motif.containsKey(shapeObject.getTicks())) {
                voiceModel.voice.motif.put(shapeObject.scoreEntry.ticks(), Voice.MOTIF_LENGTH_MIN);
                scoreModel.inlayBuilder.resetAll();
                scoreModel.fireChange(0, 0);
              }
              break;
            default:
              break;
            }
          }
        }
        break;
      }
      case MouseEvent.BUTTON2: {
        ShapeObject shapeObject = getShapeAt(mouseEvent.getPoint(), ShapeType.MOTIF_TORRENT);
        if (shapeObject != null) {
          switch (shapeObject.shapeType) {
          case MOTIF_TORRENT:
            scoreModel.searchThread(scoreModel.torrentMatchers.getMatcher(scoreModel.myScore, (Torrent) shapeObject.object));
            break;
          default:
            break;
          }
        }
        break;
      }
      case MouseEvent.BUTTON3: {
        ShapeObject shapeObject = getShapeAt(mouseEvent.getPoint(), ShapeType.MOTIF_TORRENT);
        if (shapeObject != null) {
          ScoreEntry scoreEntry = shapeObject.scoreEntry;
          scoreModel.myScore.voices.get(scoreEntry.voice()).motif.remove(scoreEntry.ticks());
          scoreModel.inlayBuilder.resetAll();
          scoreModel.fireChange(0, 0);
        }
        break;
      }
      }
    }
  }

  private boolean deinstallPreview() {
    boolean repaint = inlayPreview != null;
    inlayPreview = null;
    return repaint;
  }

  @Override
  public void mouseMoved(MouseEvent mouseEvent) {
    ShapeObject shapeObject = getShapeAt(mouseEvent.getPoint(), ShapeType.INLAY_ATTRIBUTES);
    if (shapeObject == null) {
      if (deinstallPreview())
        jComponent.repaint();
    } else {
      ScoreEntry scoreEntry = shapeObject.scoreEntry;
      Attributes attributes = (Attributes) shapeObject.object;
      if (inlayPreview == null || !inlayPreview.scoreEntry.equals(scoreEntry) || inlayPreview.attributes.compareTo(attributes) != 0) {
        inlayPreview = new InlayPreview();
        inlayPreview.scoreEntry = scoreEntry;
        inlayPreview.attributes = attributes;
        InlayBuffer inlayBuffer = scoreModel.inlayBuilder.injectionMap.get(scoreEntry);
        inlayPreview.inlay = inlayBuffer.toInlay(scoreEntry.ticks(), ((Attributes) shapeObject.object).getIndex());
        // System.out.println("repaint ");
        jComponent.repaint();
      }
    }
  }

  @Override
  public void mouseExited(MouseEvent mouseEvent) {
    if (deinstallPreview())
      jComponent.repaint();
    // System.out.println("exited ");
  }

  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    VoiceModel voiceModel = getFirstVoiceModel();
    Inlay inlay = voiceModel.getInlayOver(mouse_ticks);
    if (inlay != null) {
      if (inlay.incrementSelection(mouse_ticks, wheelRotation))
        voiceModel.updateInlay(inlay);
    } else {
      ShapeObject shapeObject = getShapeAt(mouseWheelEvent.getPoint(), ShapeType.MOTIF_TORRENT);
      if (shapeObject != null) {
        int ticks = shapeObject.getTicks();
        int numel = voiceModel.voice.motif.get(ticks);
        int prev = numel;
        numel = Math.max(Voice.MOTIF_LENGTH_MIN, numel - wheelRotation);
        if (prev != numel) {
          voiceModel.voice.motif.put(ticks, numel);
          scoreModel.inlayBuilder.resetAll();
          scoreModel.fireChange(0, 0);
        }
      }
    }
  }

  @Override
  public void mouseWheelMoved_Ctrl(MouseWheelEvent mouseWheelEvent, int wheelRotation) {
    VoiceModel voiceModel = getFirstVoiceModel();
    int mouse_ticks = getTicksFromPoint(mouseWheelEvent.getPoint());
    Inlay inlay = voiceModel.getInlayOver(mouse_ticks);
    if (inlay != null && inlay.incrementSelectionLinear(-wheelRotation))
      voiceModel.updateInlay(inlay);
  }
}
