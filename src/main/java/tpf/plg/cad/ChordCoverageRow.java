// code by jph
package tpf.plg.cad;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableSet;

import javax.swing.JButton;
import javax.swing.JPanel;

import sys.col.Colors;
import sys.gui.ComponentFactory;
import tpf.eng.Chord;
import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.Triad;
import tpf.eng.dia.ChromaticHeptaUnicode;
import tpf.eng.dia.Hepta;
import tpf.eng.dia.HeptaFormat;
import tpf.eng.dia.HeptaMatcher;
import tpf.eng.hrm.ChordCoverage;
import tpf.eng.hrm.CoverageBundle;
import tpf.eng.mus.ScoreEntry;
import tpf.eng.mus.Voice;
import tpf.eng.sca.Scale;
import tpf.eng.sca.TriadScale;
import tpf.gui.TicksRange;
import tpf.gui.eng.TriadTextMenu;
import tpf.gui.row.ShapeObject;
import tpf.gui.row.ShapeType;
import tpf.prj.bas.Conditioner;
import tpf.syn.ten.TensionInlay;

public class ChordCoverageRow extends ChordRow {
  /** In our experience, 5 rows leaves room for all chords. Anyways, in case of lack of space there is a warning. */
  public ChordCoverageRow() {
    super(5);
    // ---
    JPanel jPanelE = new JPanel(new BorderLayout());
    {
      JButton jButton = createSmallButton(ComponentFactory.getIcon("icon.hrp.png"), "chord label type");
      jButton.setBackground(Color.white);
      jButton.addActionListener(myActionEvent -> //
      new TriadTextMenu(scoreModel).showRight(jButton, jButton.getBounds(), scoreModel.cadenceModel.triadText));
      jPanelE.add("Center", jButton);
    }
    {
      JButton jButton = createSmallButton(ComponentFactory.getIcon("icon.srl.png"), "auto scroll (or press f)");
      jButton.addActionListener(myActionEvent -> scoreModel.auto_scroll = true);
      jPanelE.add("South", jButton);
    }
    jPanel.add("East", jPanelE);
  }

  @Override
  protected CoverageBundle getCoverageBundle() {
    return new CoverageBundle(scoreModel.scoreChordsAmbience);
  }

  @Override
  protected void enterPaint(Graphics2D graphics) {
    // BEGIN: render diatoneMaps
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, row_height));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    TicksRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) scoreModel.heptaCoverage.navigableMap.keySet());
    final int ref = scoreModel.myScore.keySignature.type();
    HeptaFormat heptaFormat = new ChromaticHeptaUnicode(ref);
    for (Entry<Integer, Hepta> entry //
    : scoreModel.heptaCoverage.navigableMap.subMap(ticksRange.min, ticksRange.max).entrySet()) {
      int ticks = entry.getKey();
      Hepta hepta = entry.getValue();
      int pix = ticks * ticks_unit;
      boolean isUnique = hepta.isTypeCandidateUnique();
      int index = hepta.getType(ref) - ref;
      {
        TicksRange myRange = scoreModel.heptaCoverage.getTicksRange(ticks);
        // final Color myColor = myScoreModel.myDisplayConfiguration.myPalette.getColorCyclic(index, 1, 1, 1);
        final Color color = scoreModel.displayConfiguration.getColor(index, 1, 1, 1);
        Rectangle rectangle = new Rectangle(pix, 0, (myRange.max - myRange.min) * ticks_unit - 1, 2 * row_height);
        graphics.setPaint(new GradientPaint( //
            rectangle.x, rectangle.y, Colors.withAlpha(color, isUnique ? 96 : 32), //
            rectangle.x, rectangle.y + rectangle.height, Colors.withAlpha(color, 0)));
        graphics.fill(rectangle);
      }
      String string = heptaFormat.format(hepta); // myDiatoneMap.toPlausibleString(ref, true);
      int width = Math.max(ticks_unit, fontMetrics.stringWidth(string));
      {
        Rectangle rectangle = new Rectangle(pix, 0, width, row_height);
        addShape(ShapeType.DIATONE_STRING, hepta, new ScoreEntry(ticks, -1), rectangle);
      }
      // final Color myColor = myScoreModel.myDisplayConfiguration.myPalette.getColorCyclic(index, 1, .5, 1);
      final Color color = scoreModel.displayConfiguration.getColor(index, 1, .5, 1);
      graphics.setColor(color);
      graphics.drawString(string, pix, row_height - 2);
    }
    // END: render diatoneMaps
  }

  @Override
  protected void finishPaint(Graphics2D graphics) {
    if (Conditioner.getInstance().isEmpty())
      drawSeparatorLine(graphics);
    // ---
    if (scoreModel.tensionModel.myTensionInlay != null) {
      TensionInlay tensionInlay = scoreModel.tensionModel.myTensionInlay;
      graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
      graphics.setColor(Color.darkGray);
      graphics.drawString("" + tensionInlay.getIndexString(), tensionInlay.beg * ticks_unit, 12);
      graphics.setColor(Colors.alpha064(Color.cyan));
      // TODO what is this!?
      for (Entry<Integer, List<String>> entry : tensionInlay.maj.entrySet()) {
        int pix = entry.getKey() * ticks_unit;
        int size = entry.getValue().size();
        // myGraphics.drawString("" + myEntry.getValue().size(), pix, 24);
        // int count = 0;
        // myGraphics.setColor(Color.blue);
        // for (String myString : myEntry.getValue()) {
        // int piy = count*3;
        graphics.fillRect(ticks_unit / 4 + pix, 12, ticks_unit / 2, size);
        // ++count;
        // }
      }
    }
  }

  private void rotateChord(ChordCoverage chordCoverage, int ticks, int delta) {
    Chord chord = chordCoverage.getChord();
    Triad triad = chord.triad;
    Entry<Integer, Integer> interval = chordCoverage.navigableMap.lowerEntry(ticks + 1);
    Scale scale = TriadScale.createFrom(triad, scoreModel.myScore.keySignature);
    for (Voice voice : scoreModel.myScore.voices)
      for (int c0 = interval.getKey(); c0 < interval.getValue(); ++c0) {
        boolean exact = c0 != interval.getKey(); // for head ticks look into past
        Note note = voice.getNote(c0, exact);
        if (note != null && triad.set.contains(Natur.fromPitch(note.getTone().pitch)))
          scale.transposeInstance(note, delta);
        // TODO may want to prevent that notes are transposed out of bounds! make option in GUI
      }
    // ---
    scoreModel.fireChange(interval.getKey(), interval.getValue());
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    ShapeObject shapeObject = getShapeAt(mouseEvent.getPoint(), ShapeType.DIATONE_STRING);
    if (shapeObject != null) {
      final int ticks = shapeObject.getTicks();
      switch (shapeObject.shapeType) {
      case DIATONE_STRING:
        final Hepta hepta = (Hepta) shapeObject.object;
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON1:
          scoreModel.heptaModel.installHepta(ticks, hepta);
          break;
        case MouseEvent.BUTTON2:
          scoreModel.searchThread(new HeptaMatcher(hepta));
          break;
        }
        break;
      default:
        break;
      }
    }
    // ---
    if (scoreModel.tensionModel.myTensionInlay != null) {
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        scoreModel.tensionModel.finalizeTension();
        break;
      case MouseEvent.BUTTON3:
        scoreModel.tensionModel.uninstallTension();
        break;
      default:
        break;
      }
    }
  }

  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    Point point = mouseWheelEvent.getPoint();
    int delta = -wheelRotation;
    if (scoreModel.tensionModel.myTensionInlay == null) {
      ChordCoverage chordCoverage = getChordCoverageAt(point);
      if (chordCoverage != null)
        rotateChord(chordCoverage, mouse_ticks, delta);
    } else {
      TensionInlay tensionInlay = scoreModel.tensionModel.myTensionInlay;
      tensionInlay.increment(scoreModel.myScore, delta);
      scoreModel.fireChange(tensionInlay.beg, tensionInlay.end);
    }
  }

  @Override
  protected boolean hasDragCapability() {
    return true;
  }

  @Override
  protected Collection<Entry<Integer, Integer>> empasize(Chord chord, int ticks, int end) {
    return scoreModel.scoreChordsInstance.map.get(chord).navigableMap.subMap(ticks, end).entrySet();
  }
}
