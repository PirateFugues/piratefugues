// code by jph
package tpf.plg.cad;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Optional;

import javax.swing.JViewport;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.enc.utl.ChordCoverage;
import ch.alpine.sonata.enc.utl.CoverageBundle;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.HarmonicType;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.sonata.tri.VerbatimFormat;
import sys.mat.IntRange;
import tpf.dat.BaseMusedataVisitor;
import tpf.dat.MusedataVisitor;
import tpf.dat.Tag;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.gui.row.TickedRow;
import tpf.syn.ten.TensionInlay;

// this is the former harmonyRow paint
// myGraphics.setColor(Colors.withAlpha(new Color(184, 207, 229), 32));
// myGraphics.fillRect(pix, piy, width, height);
// myGraphics.setColor(Colors.withAlpha(Color.darkGray, 128 + 32));
// myGraphics.drawRect(pix, piy, width, height - 1);
// }
// else {
// myGraphics.setColor(Colors.withAlpha(new Color(184, 0, 0), 32));
// myGraphics.fillRect(pix, 0, width, myJComponent_getSize().height);
// }
public abstract class ChordRow extends TickedRow {
  public static final Color separatorLineColor = ColorUtil.alpha064(Color.lightGray);
  static final int row_height_min = 10;
  // ---
  private final int rows;
  protected int row_height;

  ChordRow(int rows) {
    this.rows = rows;
  }

  private boolean flag = true;
  // ---
  private int _total;
  private int count;
  private boolean isActive;

  @Override
  protected final void renderShapes(Graphics2D graphics) {
    if (isActive) {
      Color color = ColorUtil.alpha128(Color.cyan);
      graphics.setColor(color);
      Rectangle rectangle = abstractPlugin.jViewport.getViewRect();
      if (_total != 0)
        graphics.fillRect(rectangle.x, 0, Math.floorDiv(rectangle.width * count, _total), jComponent_getSize().height);
    }
    // ---
    enterPaint(graphics);
    // ---
    if (scoreModel.tensionModel.myTensionInlay != null) {
      TensionInlay tensionInlay = scoreModel.tensionModel.myTensionInlay;
      graphics.setColor(ColorUtil.alpha064(Color.yellow));
      Dimension dimension = jComponent_getSize();
      int pix = tensionInlay.beg * ticks_unit;
      int pjx = tensionInlay.end * ticks_unit;
      graphics.fillRect(pix, 0, pjx - pix, dimension.height);
    }
    // ---
    KeySignature keySignature = scoreModel.myScore.keySignature;
    KeyMode keyMode = scoreModel.myScore.keyMode();
    TriadFormat triadFormat = scoreModel.cadenceModel.triadText.getTriadFormat(keySignature, keyMode);
    HarmonicType harmonicType = new HarmonicType(keySignature, keyMode);
    // ---
    graphics.setFont(new Font(Font.DIALOG, Font.BOLD, row_height * 3 / 2 - 3));
    CoverageBundle coverageBundle = getCoverageBundle();
    IntRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) coverageBundle.navigableMap.keySet());
    ticksRange = new IntRange(ticksRange.min() - scoreModel.myScore.measure() * 2, ticksRange.max());
    int[] blocked = new int[rows];
    for (Entry<Integer, NavigableMap<Integer, List<ChordCoverage>>> myEntry : //
    coverageBundle.navigableMap.subMap(ticksRange.min(), ticksRange.max()).entrySet()) {
      int ticks = myEntry.getKey();
      for (Entry<Integer, List<ChordCoverage>> entry : myEntry.getValue().entrySet()) {
        final int end = entry.getKey();
        for (ChordCoverage chordCoverage : entry.getValue()) {
          int row = -1;
          for (int c0 : IntRange.positive(blocked.length))
            if (blocked[c0] <= ticks) {
              row = c0;
              blocked[c0] = Math.max(ticks + 2, end);
              break;
            }
          if (row < 0 && flag) {
            flag = false;
            System.out.println("need more chord rows at ticks=" + ticks);
          }
          // ---
          Chord chord = chordCoverage.getChord();
          Integer myInteger = harmonicType.getType(chord.triad());
          Color color = scoreModel.displayConfiguration.getColorCyclic(myInteger == null ? 6 : myInteger, 1, 1.1, 1);
          Rectangle rectangle = getChordRectangle(ticks, end - ticks, row);
          graphics.setPaint(new GradientPaint( //
              rectangle.x, rectangle.y, ColorUtil.withAlpha(color, 100), //
              rectangle.x, rectangle.y + rectangle.height, ColorUtil.alpha064(color)));
          drawChordShading(graphics, rectangle);
          addShape(ShapeType.CHORD, chordCoverage, new ScoreEntry(ticks, -1), rectangle);
          // ---
          if (end < ticks)
            throw new RuntimeException("ticks=" + ticks + " end=" + end);
          graphics.setColor(ColorUtil.alpha128(color));
          // emphasize parts of chord coverage that have triad, for instance
          for (Entry<Integer, Integer> sub : empasize(chord, ticks, end))
            drawChordShading(graphics, getChordRectangle(sub.getKey(), sub.getValue() - sub.getKey(), row));
          // ---
          // suggestion: scale down font, in case of lack of space to the right
          ChordLabel.renderString(graphics, triadFormat.format(chord.triad()), rectangle);
        }
      }
    }
    // ---
    finishPaint(graphics);
  }

  @Override
  public final void mouseMoved(MouseEvent mouseEvent) {
    ChordCoverage chordCoverage = getChordCoverageAt(mouseEvent.getPoint());
    if (chordCoverage != null) {
      Chord chord = chordCoverage.getChord();
      KeySignature keySignature = scoreModel.myScore.keySignature;
      TriadFormat triadFormat = scoreModel.cadenceModel.triadText.getTriadFormat(keySignature, scoreModel.myScore.keyMode());
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append(triadFormat.format(chord.triad()));
      stringBuilder.append(" = ");
      stringBuilder.append(new VerbatimFormat(keySignature).format(chord.triad()));
      stringBuilder.append(" = ");
      stringBuilder.append(chord.triad().toString());
      jComponent.setToolTipText(stringBuilder.toString());
    } else
      jComponent.setToolTipText(null);
    // ---
    super.mouseMoved(mouseEvent);
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    // selects chord
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON2:
      ChordCoverage chordCoverage = getChordCoverageAt(mouseEvent.getPoint());
      if (chordCoverage != null)
        scoreModel.cadenceModel.toggleSelected(chordCoverage.getChord().triad());
      break;
    }
  }

  protected void enterPaint(Graphics2D graphics) {
    // empty by default
  }

  protected abstract void finishPaint(Graphics2D graphics);

  protected abstract Collection<Entry<Integer, Integer>> empasize(Chord chord, int ticks, int end);

  protected abstract CoverageBundle getCoverageBundle();

  protected final ChordCoverage getChordCoverageAt(Point point) {
    Optional<ShapeObject> optional = getShapeAt(point, ShapeType.CHORD);
    if (optional.isPresent())
      return (ChordCoverage) optional.orElseThrow().object;
    return null;
  }

  @Override
  public final int getPreferredRowHeight(int zoom) {
    row_height = row_height_min + zoom;
    return rows * row_height;
  }

  private Rectangle getChordRectangle(int ticks, int width, int row) {
    return new Rectangle(ticks * ticks_unit + 1, (rows - row - 1) * row_height, width * ticks_unit - 1, row_height);
  }

  private static void drawChordShading(Graphics2D graphics, Rectangle rectangle) {
    graphics.fillRect(rectangle.x, rectangle.y, rectangle.width, rectangle.height);
  }

  protected void drawSeparatorLine(Graphics2D graphics) {
    JViewport jViewport = abstractPlugin.jViewport;
    Point point = jViewport.getViewPosition();
    graphics.setColor(separatorLineColor);
    graphics.drawLine(point.x, 0, point.x + jViewport.getWidth(), 0);
  }

  // ---
  /** to indicate process of loading of database */
  public final MusedataVisitor musedataVisitor = new BaseMusedataVisitor() {
    @Override
    public void beforeAll(int total) {
      count = 0;
      isActive = true;
      _total = total;
    }

    @Override
    public void visit(Tag tag) {
      ++count;
      jComponent.repaint();
    }

    @Override
    public void afterAll() {
      isActive = false;
      jComponent.repaint();
    }
  };
}
