// code by jph
package tpf.plg.cad;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingConstants;

import ch.alpine.sonata.Division;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.HarmonicType;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.sonata.tri.cho.ChordScoreEmit;
import tpf.HcSvntDracones;
import tpf.cfg.TpfLocal;
import tpf.dat.cad.CadenceMatcher;
import tpf.dat.cad.CadenceSheaf;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ColorUtil;
import tpf.gui.row.AbstractRow;
import tpf.mid.vst.MidiCompiler;

public final class CadenceRow extends AbstractRow {
  private ChordLabel chordLabel;
  private List<Triad> list = new ArrayList<>(); // always in sheafFormat
  private int multi;

  public CadenceRow(ScoreModel scoreModel) {
    chordLabel = new ChordLabel(scoreModel);
    jPanel.add(chordLabel.jComponent);
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 14 + zoom;
  }

  @Override
  protected void render(Graphics2D graphics) {
    Dimension dimension = jComponent_getSize();
    if (isSelected()) {
      graphics.setColor(ColorUtil.alpha128(ColorUtil.GLOBAL.SELECTION));
      graphics.fill3DRect(0, 0, dimension.width, dimension.height, true);
    }
    final int spacing = 10; // + myAbstractPlugin.zoom();
    final int box = Math.min(Math.max(20, (dimension.width - 16) / CadenceSheaf.maxlength - spacing), 25);
    TriadFormat triadFormat = scoreModel.cadenceModel.getTriadFormat();
    {
      int pix = 0;
      graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, dimension.height - 2));
      HarmonicType harmonicType = new HarmonicType(scoreModel.myScore.keySignature, scoreModel.myScore.keyMode()); // because these chords are in C/a
      // FontMetrics myFontMetrics = myGraphics.getFontMetrics();
      Chord myCPrev = null;
      int index = 0;
      for (Triad triad : list) {
        Chord chord = scoreModel.getTheory().getChord(triad);
        Integer myInteger = harmonicType.getType(chord.triad());
        Color color = scoreModel.displayConfiguration.palette.getColor(myInteger == null ? 6 : myInteger, .7, 1, .8);
        // HueFromColor hueFromColor = HueFromColor.of(color2);
        // Color color = Hue.of(hueFromColor.hue, .7, 1, .8);
        // scoreModel.displayConfiguration.palette.getColorCyclic(myInteger == null ? 6 : myInteger, .7, 1, .8); // .8
        graphics.setColor(color);
        graphics.fillRect(pix, 0, box, dimension.height);
        if (isSelected() && scoreModel.cadenceModel.chordSelector.selectedIndexMatches(index)) { // draw white frame
          graphics.setColor(Color.WHITE);
          graphics.drawRect(pix, 0, box - 1, dimension.height - 1);
        }
        // myGraphics.setColor(Colors.alpha192(Color.darkGray));
        graphics.setColor(Color.darkGray);
        {
          String myLabel = triadFormat.format(triad);
          // int ind = (box - myFontMetrics.stringWidth(myLabel)) / 2;
          ChordLabel.renderChars(graphics, myLabel, new Rectangle(pix, dimension.height - 3, box, 1), SwingConstants.CENTER);
          // myGraphics.drawString(myLabel, pix + ind, myDimension.height - 3);
        }
        // ---
        if (myCPrev != null) {
          graphics.setColor(ColorUtil.alpha128(Color.lightGray));
          int mid = dimension.height / 2;
          if (myCPrev.hasUnisonFrom(chord))
            graphics.fillRect(pix - spacing, 0, spacing, mid);
          if (myCPrev.hasSemitoneFrom(chord))
            graphics.fillRect(pix - spacing, mid, spacing, dimension.height - mid);
        }
        pix += box + 10;
        myCPrev = chord;
        ++index;
      }
    }
    // ---
    if (0 < multi) {
      graphics.setColor(ColorUtil.alpha128(Color.gray));
      graphics.setFont(new Font(Font.DIALOG, Font.BOLD, dimension.height - 2));
      FontMetrics fontMetrics = graphics.getFontMetrics();
      String myMulti = "" + multi;
      int wid = fontMetrics.stringWidth(myMulti);
      graphics.drawString(myMulti, dimension.width - wid - 2, dimension.height - 3);
    }
    // ---
    // thin separator line
    graphics.setColor(separatorLineColor);
    graphics.drawLine(0, dimension.height - 1, dimension.width, dimension.height - 1);
    // ---
    {
      graphics.rotate(Math.PI / 2);
      int pix = -box - 1;
      graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, 8));
      graphics.setColor(ColorUtil.alpha128(Color.darkGray));
      FontMetrics fontMetrics = graphics.getFontMetrics();
      Triad myPrev = null;
      for (Triad triad : list) {
        if (myPrev != null) {
          int value = scoreModel.getCadenceSheaf().bivariateMap().get(myPrev, triad);
          String myLabel = "" + value;
          int piy = (dimension.height - fontMetrics.stringWidth(myLabel)) / 2; // + 1
          graphics.drawString(myLabel, piy, pix);
          pix -= box + spacing;
        }
        myPrev = triad;
      }
    }
  }

  private boolean isSelected() {
    return scoreModel.cadenceModel.chordSelector.list.equals(list);
  }

  public void setChordId(Triad triad) {
    chordLabel.setTriad(triad);
  }

  public void setCadence(List<Triad> list, int multi) {
    this.list = list;
    this.multi = multi;
  }

  public void repaint() {
    chordLabel.jComponent.repaint();
    jComponent.repaint();
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    if (!list.isEmpty()) {
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        if (!isSelected()) {
          scoreModel.cadenceModel.setSelection(list);
        } else {
          // TriadFormat myTriadFormat = myScoreModel.myCadenceModel.getSheafFormat();
          Score score = new Score();
          score.quarter = 1;
          score.division = Division.simple4;
          int ticks = 0;
          for (Triad triad : list) {
            score.triad.put(ticks, triad);
            ++ticks;
          }
          TpfLocal.INSTANCE.getMidiPut().stopSequencers();
          Score myEmit = ChordScoreEmit.accompaniment( //
              score, HcSvntDracones.getVirtualStudio().createChordScore(), //
              false, scoreModel.audioModel.getNormalVelocity());
          for (Voice voice : myEmit.voices)
            voice.press.put(0, Dynamic.MF);
          // TODO TPF for hauptwerk still does not work, has to go through MidiCompiler/VirtualStudio/AudioModel
          TpfLocal.INSTANCE.getMidiPut().startSequence(MidiCompiler.play(myEmit));
        }
        break;
      case MouseEvent.BUTTON2: // search
        scoreModel.searchThread(new CadenceMatcher(Triad.transposed(list, -scoreModel.myScore.keySignature.tonic())));
        break;
      case MouseEvent.BUTTON3:
        if (isSelected()) {
          scoreModel.cadenceModel.clearSelection();
        }
        break;
      }
    }
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
    if (isSelected())
      scoreModel.cadenceModel.incrementSelection(mouseWheelEvent.getWheelRotation());
  }
}
