// code by jph
package tpf.plg.edt;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.JViewport;

import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.Figure;
import ch.alpine.sonata.FiguredBass;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Suffix;
import ch.alpine.sonata.Tone;
import ch.alpine.sonata.utl.FiguredTones;
import sys.mat.IntRange;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.gui.row.TickedRow;
import tpf.plg.cad.ChordRow;

public class FiguredBassRow extends TickedRow {
  final VoiceModel voiceModel;
  final KeyListener keyListener = new KeyAdapter() { // TODO TPF extract to abstract class
    @Override
    public void keyPressed(KeyEvent keyEvent) {
      Point point = jComponent.getMousePosition();
      if (point != null) {
        int mouse_ticks = getTicksFromPoint(point);
        char chr = keyEvent.getKeyChar();
        if (chr == '!') {
          voiceModel.voice.fbass.put(mouse_ticks, new FiguredBass());
          fireChange(mouse_ticks);
        }
        if (chr == '#') {
          Figure figure = new Figure(3, Suffix.INCR);
          if (!voiceModel.voice.fbass.containsKey(mouse_ticks))
            voiceModel.voice.fbass.put(mouse_ticks, new FiguredBass());
          FiguredBass figuredBass = voiceModel.voice.fbass.get(mouse_ticks);
          figuredBass.insert(figure);
          fireChange(mouse_ticks);
        }
        if (chr == '&') {
          Figure figure = new Figure(3, Suffix.DECR);
          if (!voiceModel.voice.fbass.containsKey(mouse_ticks))
            voiceModel.voice.fbass.put(mouse_ticks, new FiguredBass());
          FiguredBass figuredBass = voiceModel.voice.fbass.get(mouse_ticks);
          figuredBass.insert(figure);
          fireChange(mouse_ticks);
        }
        if ('1' <= chr && chr <= '9') {
          int number = chr - '0';
          Figure figure = new Figure(number);
          if (!voiceModel.voice.fbass.containsKey(mouse_ticks))
            voiceModel.voice.fbass.put(mouse_ticks, new FiguredBass());
          FiguredBass figuredBass = voiceModel.voice.fbass.get(mouse_ticks);
          figuredBass.insert(figure);
          fireChange(mouse_ticks);
        }
      }
    }
  };

  public FiguredBassRow(VoiceModel voiceModel) {
    this.voiceModel = voiceModel;
    jComponent.addKeyListener(keyListener);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    drawSeparatorLine(graphics);
    int height = jComponent_getSize().height;
    graphics.setFont(new Font(Font.DIALOG, Font.BOLD, 1 + height / 3));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    IntRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) voiceModel.voice.fbass.keySet());
    for (Entry<Integer, FiguredBass> entry : ticksRange.capMap(voiceModel.voice.fbass).entrySet()) {
      final int ticks = entry.getKey();
      int pix = ticks * ticks_unit + 2;
      FiguredBass figuredBass = entry.getValue();
      if (figuredBass.isDefault()) {
        // TODO TPF breaks paradigm
        graphics.setColor(ColorUtil.alpha064(Color.yellow));
        graphics.fillRect(pix, 0, ticks_unit - 1, height);
      }
      graphics.setColor(scoreModel.displayConfiguration.getColor(new Attributes(), .9, 1, 1));
      Note note = voiceModel.voice.getNote(ticks, false);
      Stream<String> stream;
      if (note == null) {
        stream = figuredBass.figuresReversed().stream().map(Figure::toString);
      } else {
        FiguredTones figuredTones = new FiguredTones(voiceModel.scoreModel.myScore.keySignature, note.tone());
        stream = figuredBass.figuresReversed().stream().map(figuredTones::getConventionalString);
      }
      int piy = 0;
      int width = 0;
      for (String string : stream.collect(Collectors.toList())) {
        piy += height / 3;
        width = Math.max(width, fontMetrics.stringWidth(string));
        graphics.drawString(string, pix, piy);
      }
      {
        Rectangle rectangle = new Rectangle(pix, 0, width, piy);
        addShape(ShapeType.FIGUREDBASS, figuredBass, new ScoreEntry(ticks, voiceModel.getIndex()), rectangle);
      }
    }
  }

  /** TODO TPF function copied from ChordRow
   * 
   * @param graphics */
  protected void drawSeparatorLine(Graphics2D graphics) {
    JViewport jViewport = abstractPlugin.jViewport;
    Point point = jViewport.getViewPosition();
    graphics.setColor(ChordRow.separatorLineColor);
    graphics.drawLine(point.x, 0, point.x + jViewport.getWidth(), 0);
  }

  @Override
  public final void mouseMoved(MouseEvent mouseEvent) {
    super.mouseMoved(mouseEvent);
    Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), ShapeType.FIGUREDBASS);
    if (optional.isEmpty()) {
      jComponent.setToolTipText(null);
    } else {
      ShapeObject shapeObject = optional.orElseThrow();
      FiguredBass figuredBass = (FiguredBass) shapeObject.object;
      int ticks = shapeObject.scoreEntry.ticks();
      Note note = voiceModel.voice.getNote(ticks, false);
      if (note != null) {
        FiguredTones figuredTones = new FiguredTones(voiceModel.scoreModel.myScore.keySignature, note.tone());
        jComponent.setToolTipText(figuredBass.figuresReversed().stream() //
            .map(figuredTones::getTone) //
            .map(Tone::toString) //
            .collect(Collectors.joining(" ")));
      }
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    // TODO TPF get FB from shapes
    Note note = voiceModel.voice.getNote(mouse_ticks, false);
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      if (note == null) {
        scoreModel.displayConfiguration.flashString("no note in voice");
      } else {
        // FiguredBassInsertMenu figuredBassInsertMenu = new FiguredBassInsertMenu( //
        // voiceModel.scoreModel.myScore.keySignature, //
        // voiceModel.voice.fbass.get(mouse_ticks), note.tone()) {
        // @Override
        // public void selectedAction(FiguredBass figuredBass) {
        // voiceModel.voice.fbass.put(mouse_ticks, figuredBass);
        // fireChange(mouse_ticks);
        // }
        // };
        // figuredBassInsertMenu.atMouse(jComponent); // TODO TPF placement not ideal
      }
      break;
    case MouseEvent.BUTTON3:
      voiceModel.voice.fbass.remove(mouse_ticks);
      fireChange(mouse_ticks);
      break;
    }
  }

  private void fireChange(int mouse_ticks) {
    scoreModel.fireChange(mouse_ticks, mouse_ticks + 1); // TODO TPF not sure if rightregion
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return (8 + zoom) * 3;
  }
}
