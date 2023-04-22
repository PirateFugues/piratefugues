// code by jph
package tpf.gui.row;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.Map.Entry;

import sys.mat.IntRange;
import tpf.eng.Note;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;

class PitchSystem {
  int transpose = 0;
  int ivory_zero;
  double ivory_unit = 2;

  double ivory2piy(double ivory) {
    return ivory_zero - (ivory + transpose) * ivory_unit;
  }
}

/** displays all voices */
public final class ScoreMacroRow extends TickedRow {
  private static final int octave = 7;
  private static final int interval = 2 * octave;
  private static final int ticks_unit_max = 3;

  // NavigableMap<Long, IntRange> myNavigableMap = new TreeMap<>();
  public ScoreMacroRow(ScoreModel myScoreModel) {
    // myScoreModel.myTimer.scheduleAtFixedRate(new TimerTask() {
    // @Override
    // public void run() {
    // if (!myNavigableMap.isEmpty())
    // myJComponent.repaint();
    // }
    // }, 1000, 66);
    // ---
    // myScoreModel.myMacroSubscribers.add(new MacroSubscriber() {
    // @Override
    // public void fireChange(IntRange myIntRange) {
    // myNavigableMap.put(System.nanoTime(), myIntRange);
    // }
    // });
  }

  static double getIvory_unit(int zoom) {
    return (6 + zoom) / 4.0;
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return (int) Math.round((4 * octave + 7) * getIvory_unit(zoom));
  }

  private double getTicks_unit(Dimension dimension) {
    double ticks_unit = dimension.width / //
        (double) Math.max(scoreModel.ticksWithBlank(), scoreModel.myScore.measure());
    return Math.min(ticks_unit, ticks_unit_max);
  }

  @Override
  protected void renderMeasureLines(Graphics2D graphics) {
    graphics.setColor(getMeasureColor());
    Dimension dimension = jComponent_getSize();
    double ticks_unit = getTicks_unit(dimension);
    double unit = ticks_unit * scoreModel.myScore.measure();
    double width = ticks_unit / ticks_unit_max;
    for (int ticks : new IntRange(scoreModel.measuresWithBlank()))
      graphics.fill(new Rectangle2D.Double(ticks * unit, 0, width, dimension.height));
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    Dimension dimension = jComponent_getSize();
    final double ticks_unit = getTicks_unit(dimension);
    final int zoom = abstractPlugin.zoom();
    // ---
    // {
    // long sec = 1000000000L;
    // long tic = System.nanoTime() - sec;
    // myNavigableMap.headMap(tic).clear();
    // // double scale = 1.0/myNavigableMap.size();
    // double scale = 0.3;
    // for (Entry<Long, IntRange> myEntry : myNavigableMap.entrySet()) {
    // double delta = Math.min((myEntry.getKey() - tic) / (double) sec, 1) * scale;
    // IntRange myIntRange = myEntry.getValue();
    // myGraphics.setColor(myScoreModel.myDisplayConfiguration.getColor(0, .9, 1, delta));
    // myGraphics.fill(new Rectangle2D.Double( //
    // myIntRange.min * ticks_unit, 0, myIntRange.getWidth() * ticks_unit, myDimension.height));
    // }
    // }
    // myGraphics.setColor(Color.black);
    // myGraphics.drawString("" + myNavigableMap.size(), 10, 10);
    // ---
    renderTowerMacro(graphics, ticks_unit);
    // ---
    graphics.setColor(getMeasureColor());
    PitchSystem pitchSystem = new PitchSystem();
    pitchSystem.transpose = scoreModel.transpose;
    pitchSystem.ivory_zero = dimension.height / 2;
    pitchSystem.ivory_unit = getIvory_unit(zoom);
    for (int c0 = -interval; c0 <= interval; c0 += octave)
      graphics.fill(new Rectangle2D.Double(0, pitchSystem.ivory2piy(c0), dimension.width, .5));
    // ---
    // if (!myKeySignature.myDiatonicScale.containsTone(myNote.myTone)) {
    // String myString = myNote.myTone.getAccidental();
    // BEGIN: draw notes
    final double width = ticks_unit / ticks_unit_max;
    for (Voice voice : scoreModel.myScore.voices)
      for (Entry<Integer, Torrent> myEntry : voice) {
        int ticks = myEntry.getKey();
        Torrent torrent = myEntry.getValue();
        if (torrent.attributes.isAppended()) {
          IntRange intRange = torrent.getIvoryRange();
          graphics.setColor(scoreModel.displayConfiguration.getColor( //
              torrent.attributes, .9, 1, .25));
          graphics.fill(new Rectangle2D.Double( //
              ticks * ticks_unit, pitchSystem.ivory2piy(intRange.max), //
              torrent.ticks() * ticks_unit, (intRange.getWidth() + 1) * pitchSystem.ivory_unit));
        }
        // ---
        graphics.setColor(scoreModel.displayConfiguration.getColor( //
            torrent.attributes, .9, 1, 1));
        for (Note note : torrent) {
          double pix = ticks * ticks_unit;
          Note noteProject = scoreModel.myScore.keySignature.diatonicScale().getNoteFromIvory(note.getTone().ivory().ivory(), 1);
          int accid = note.pitch() - noteProject.pitch();
          double piy = pitchSystem.ivory2piy( //
              note.getTone().ivory().ivory() + (accid * 0.5));
          graphics.fill(new Rectangle2D.Double( //
              pix, piy - 1, width, pitchSystem.ivory_unit + 2));
          graphics.fill(new Rectangle2D.Double( //
              pix, piy, note.getTicks() * ticks_unit, pitchSystem.ivory_unit));
          ticks += note.getTicks();
        }
      }
    // END: draw notes
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      // if ((myMouseEvent.getModifiersEx() & InputEvent.CTRL_DOWN_MASK) == InputEvent.CTRL_DOWN_MASK)
      scoreModel.frameGroup.requestTicksVisible(mouse_ticks);
      break;
    }
  }
}
