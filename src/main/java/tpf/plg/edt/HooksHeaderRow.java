// code by jph
package tpf.plg.edt;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.EnumSet;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Optional;

import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.scr.Score;
import sys.gui.MouseUtil;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreClipboard;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.gui.row.StaffHeaderRow;
import tpf.plg.Plugin;
import tpf.prj.TrackingProjection;
import tpf.prj.bas.Conditioner;
import tpf.syn.EditorInlay;
import tpf.syn.InlayBuffer;
import tpf.syn.tan.Tangents;
import tpf.syn.tan.TangentsBundle;
import tpf.syn.tan.TangentsGeodesic;
import tpf.syn.tan.TangentsMatcher;
import tpf.syn.trc.TrackingCurve;
import tpf.syn.trc.TrackingMatcher;

public class HooksHeaderRow extends StaffHeaderRow {
  protected static final Color drawground = ColorUtil.alpha128(Color.WHITE);

  public HooksHeaderRow(VoiceModel voiceModel) {
    super(voiceModel);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    // ---
    renderHooks(graphics);
    // renderRedLine(myGraphics);
  }

  void renderHooks(Graphics2D graphics) {
    final int height = jComponent_getSize().height;
    final int dense = 2 + abstractPlugin.zoom();
    // ---
    IntRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) voiceModel.voice.navigableMap.keySet());
    for (Entry<Integer, Torrent> entry : ticksRange.capMap(voiceModel.voice.navigableMap).entrySet()) {
      int ticks = entry.getKey();
      Torrent torrent = entry.getValue();
      Color color = scoreModel.displayConfiguration.getColor(torrent.attributes, .8, 1, 1);
      int pix = entry.getKey() * ticks_unit;
      graphics.setPaint(new GradientPaint( //
          pix, 0, ColorUtil.alpha192(color), //
          pix + ticks_unit, height, ColorUtil.withAlpha(color, 0)));
      graphics.fillRect(pix, 0, dense, height);
      graphics.fillRect(pix + dense, 0, ticks_unit - dense, dense);
      graphics.setColor(drawground);
      graphics.fillRect(pix + dense, dense, ticks_unit - dense, height - dense);
      // ---
      addShape(ShapeType.TORRENT_HOOK, torrent, new ScoreEntry(ticks, voiceModel.getIndex()), //
          new Rectangle(pix, 0, ticks_unit, height));
    }
  }

  @Override
  public final void lazyClicked(MouseEvent mouseEvent) {
    Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), //
        EnumSet.of(ShapeType.TORRENT_HOOK, ShapeType.TANGENTS_ARROW, ShapeType.TANGENTS_POINT, ShapeType.TRACKING_POINT));
    if (optional.isPresent()) {
      ShapeObject shapeObject = optional.orElseThrow();
      switch (shapeObject.shapeType) {
      case TORRENT_HOOK:
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON1:
          break;
        case MouseEvent.BUTTON2:
          ScoreClipboard.global.copyTorrent((Torrent) shapeObject.object);
          scoreModel.displayConfiguration.flashString("copy");
          break;
        case MouseEvent.BUTTON3:
          int ticks = shapeObject.getTicks();
          Torrent torrent = voiceModel.removeTorrent(ticks);
          if (MouseUtil.withCtrl(mouseEvent)) {
            // DiatonicScale myDiatonicScale = myScoreModel.myScore.myKeySignature.myDiatonicScale;
            // DiatonicVariations myDiatonicVariations = ;
            // DiatonicVariations myDiatonicVariations = new DiatonicVariations(myDiatonicScale, myScoreModel.myInlayBuilder.myVariationSet);
            abstractPlugin.abstractFrame.setPlugin(Plugin.Inlay);
            voiceModel.install(new EditorInlay(ticks, scoreModel.getDiatonicVariations(true).fromSafe(torrent)));
          }
          break;
        }
        break;
      case TANGENTS_ARROW:
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON1:
          tangentsAction(shapeObject.getTicks(), (Tangents) shapeObject.object);
          break;
        case MouseEvent.BUTTON2:
          scoreModel.searchThread(new TangentsMatcher((Tangents) shapeObject.object));
          break;
        }
        break;
      case TANGENTS_POINT:
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON2:
          scoreModel.searchThread(new TangentsMatcher((Tangents) shapeObject.object));
          break;
        }
        break;
      case TRACKING_POINT:
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON2:
          // System.out.println("curve: " + ((TrackingCurve) myShapeObject.myObject));
          TrackingProjection trackingProjection = (TrackingProjection) shapeObject.object;
          TrackingCurve trackingCurve = trackingProjection.curveMap.get(shapeObject.scoreEntry);
          scoreModel.searchThread(new TrackingMatcher( //
              trackingCurve.normalizeCurve(scoreModel.myScore.keySignature), //
              scoreModel.projectionAttributes.tracking_maxlength));
          break;
        }
        break;
      default:
        break;
      }
    } else {
      final int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
      // System.out.println("EDITOR_HEADER click " + (myMouseEvent.getModifiersEx() & (InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK)));
      if (MouseUtil.withCtrl(mouseEvent)) {
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON1:
          ctrlButton1(mouse_ticks);
          break;
        case MouseEvent.BUTTON2:
          splitTorrent(mouse_ticks);
          break;
        }
      } else {
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON2:
          Torrent torrent = ScoreClipboard.global.pasteTorrent();
          if (torrent != null) {
            boolean myBoolean = voiceModel.installTorrent(mouse_ticks, torrent);
            if (!myBoolean)
              scoreModel.displayConfiguration.flashString("does not fit");
          }
          break;
        }
      }
    }
  }

  private void tangentsAction(int ticks, Tangents tangents) {
    Score score = scoreModel.myScore;
    TangentsGeodesic tangentsGeodesic = new TangentsGeodesic(score, voiceModel.voice, ticks);
    Note note = voiceModel.voice.getNote(ticks - 1, false);
    InlayBuffer inlayBuffer = new InlayBuffer();
    tangentsGeodesic.extendAt(inlayBuffer, tangents, TangentsBundle.singleton(scoreModel.tangentsScore), false); // score intrinsic
    if (scoreModel.conditionerTangentsBundle)
      tangentsGeodesic.extendAt(inlayBuffer, tangents, Conditioner.getInstance().tangentsBundle, true); // library
    Integer myNext = voiceModel.voice.navigableMap.higherKey(ticks);
    int end = myNext == null ? Integer.MAX_VALUE : myNext - ticks;
    { // add scale up
      Torrent torrent = new Torrent();
      for (int delta = 1; delta <= 7; ++delta)
        torrent.list.add(new Note(score.keySignature.diatonicScale().getToneFromIvory(note.tone().ivory().add(+delta)), note.ticks()));
      inlayBuffer.add(torrent.cloneUntil(end));
    }
    { // add scale down
      Torrent torrent = new Torrent();
      for (int delta = 1; delta <= 7; ++delta)
        torrent.list.add(new Note(score.keySignature.diatonicScale().getToneFromIvory(note.tone().ivory().add(-delta)), note.ticks()));
      inlayBuffer.add(torrent.cloneUntil(end));
    }
    if (!inlayBuffer.isEmpty()) {
      abstractPlugin.abstractFrame.setPlugin(Plugin.Inlay);
      voiceModel.install(inlayBuffer.toGranyInlay(ticks));
    } else
      System.out.println("empty");
  }

  protected void ctrlButton1(int mouse_ticks) {
    // n.a.
  }

  private void splitTorrent(int mouse_ticks) {
    Note note = voiceModel.voice.getNote(mouse_ticks, true);
    if (note != null && !voiceModel.voice.navigableMap.containsKey(mouse_ticks)) {
      boolean myBoolean = voiceModel.voice.split(mouse_ticks);
      if (myBoolean)
        jComponent.repaint();
    }
  }

  @Override
  public final void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    transposeAction(mouseWheelEvent, -wheelRotation, false);
  }

  @Override
  public final void mouseWheelMoved_Ctrl(MouseWheelEvent mouseWheelEvent, int wheelRotation) {
    transposeAction(mouseWheelEvent, -wheelRotation, true);
  }

  private void transposeAction(MouseWheelEvent mouseWheelEvent, int delta, boolean isChromatic) {
    Optional<ShapeObject> optional = getShapeAt(mouseWheelEvent.getPoint(), ShapeType.TORRENT_HOOK);
    if (optional.isPresent()) {
      ShapeObject shapeObject = optional.orElseThrow();
      Torrent torrent = (Torrent) shapeObject.object;
      if (voiceModel.canTranspose(torrent.list, delta)) {
        KeySignature keySignature = scoreModel.myScore.keySignature;
        try {
          // Scale scale = isChromatic ? keySignature.chromaticScale()
          // : AdaptedDiatonic.create(keySignature.diatonicScale(), torrent.list.stream().map(n -> n.tone()));
          // new ScaleTranspose(scale).transposeInstance(torrent, delta);
          // int ticks = shapeObject.getTicks();
          // scoreModel.fireChange(ticks, ticks + torrent.ticks());
        } catch (Exception exception) {
          throw new RuntimeException(exception);
        }
      }
    }
  }
}
