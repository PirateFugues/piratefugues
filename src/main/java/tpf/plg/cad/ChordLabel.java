// code by jph
package tpf.plg.cad;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;
import javax.swing.SwingConstants;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.math.SI;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.mid.MidiLive;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.cho.ChordScore;
import ch.alpine.sonata.tri.cho.ChordScoreEmit;
import sys.mat.IntRange;
import tpf.HcSvntDracones;
import tpf.cfg.TpfLocal;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ColorUtil;
import tpf.gui.ComponentFactory;
import tpf.mid.vst.VirtualStudio;

class ChordLabel implements LazyMouseListener {
  public static Image image_beg = ComponentFactory.getIcon("icon.twe.png").getImage();
  public static Image image_end = ComponentFactory.getIcon("icon.fin.png").getImage();
  // ---
  final ScoreModel scoreModel;
  private Triad triad = null;
  public JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics myGraphics_) {
      Graphics2D graphics = (Graphics2D) myGraphics_;
      Dimension dimension = jComponent.getSize();
      // ---
      if (isSelected()) {
        graphics.setColor(ColorUtil.alpha128(ColorUtil.GLOBAL.SELECTION));
        graphics.fill3DRect(0, 0, dimension.width - 2, dimension.height, true);
      } else //
      if (inSelection()) {
        graphics.setColor(ColorUtil.alpha128(Color.green));
        graphics.fillRect(0, 0, dimension.width - 1, dimension.height);
      }
      // ---
      graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      graphics.setFont(new Font(Font.DIALOG, Font.BOLD, dimension.height - 1)); // used to be -2
      // FontMetrics myFontMetrics = myGraphics.getFontMetrics();
      // myScoreModel.myCadenceModel.myTriadText
      // .getTriadFormat(myKeySignature, myKeyMode)
      String myAppear = scoreModel.cadenceModel.getTriadFormat().format(triad);
      if (myAppear == null) {
        System.out.println(triad + " does not represent chord");
      } else {
        // int pix = (myDimension.width - myFontMetrics.stringWidth(myAppear)) / 2;
        // renderString(myGraphics, myAppear, new Rectangle(pix, 0, 0, myDimension.height - 3));
        graphics.setColor(Color.darkGray);
        renderChars(graphics, myAppear, new Rectangle(0, dimension.height - 2, dimension.width, 1), SwingConstants.CENTER);
        // myGraphics.drawString(myAppear, pix, myDimension.height - 3);
        if (triad.equals(scoreModel.cadenceModel.myBeg))
          graphics.drawImage(image_beg, 0, (dimension.height - 16) / 2, jComponent);
        if (triad.equals(scoreModel.cadenceModel.myEnd))
          graphics.drawImage(image_end, dimension.width - 16, (dimension.height - 16) / 2, jComponent);
        // ---
        graphics.setColor(ColorUtil.alpha064(Color.WHITE));
        graphics.drawLine(0, dimension.height - 1, dimension.width, dimension.height - 1);
      }
    }
  };

  ChordLabel(ScoreModel scoreModel) {
    this.scoreModel = scoreModel;
    new LazyMouse(this).addListenersTo(jComponent);
  }

  protected boolean isSelected() {
    return triad.equals(scoreModel.cadenceModel.getSelectedTriad());
  }

  protected boolean inSelection() {
    return scoreModel.cadenceModel.chordSelector.list.contains(triad);
  }

  public void setTriad(Triad triad) { // sheaf format
    this.triad = triad;
    jComponent.repaint();
  }

  public static void renderString(Graphics2D graphics, String string, Rectangle rectangle) {
    int pix = rectangle.x;
    int piy = rectangle.y + rectangle.height - 1;
    graphics.setColor(Color.darkGray);
    // myGraphics.drawString(myString, pix + 1, piy + 1);
    renderChars(graphics, string, new Rectangle(pix + 1, piy + 1, 0, 1), SwingConstants.LEFT);
    graphics.setColor(Color.gray);
    // myGraphics.drawString(myString, pix - 1, piy - 1);
    renderChars(graphics, string, new Rectangle(pix - 1, piy - 1, 0, 1), SwingConstants.LEFT);
    graphics.setColor(Color.WHITE);
    // myGraphics.drawString(myString, pix, piy);
    renderChars(graphics, string, new Rectangle(pix, piy, 0, 1), SwingConstants.LEFT);
  }

  public static void renderChars(Graphics2D graphics, String string, Rectangle rectangle, int align) {
    int pix = 0;
    int piy = rectangle.y + rectangle.height - 1;
    FontMetrics fontMetrics = graphics.getFontMetrics();
    char[] myChars = string.toCharArray();
    int[] deltas = new int[myChars.length];
    int space;
    int width = 0;
    for (int off : IntRange.positive(myChars.length)) {
      char myChar = myChars[off];
      switch (myChar) {
      case '\u266D': // b
        space = fontMetrics.charsWidth(myChars, off, 1);
        pix -= space / 3;
        width = space * 3 / 4;
        break;
      case '\u266F': // #
        space = fontMetrics.charsWidth(myChars, off, 1);
        pix -= space / 3;
        width = space * 4 / 5;
        break;
      case '\u00D7': // x
        space = fontMetrics.charsWidth(myChars, off, 1);
        pix -= space / 3;
        width = space * 3 / 4;
        break;
      default:
        width = fontMetrics.charsWidth(myChars, off, 1);
        break;
      }
      deltas[off] = pix;
      // myGraphics.drawString("" + myChar, pix, piy);
      pix += width;
    }
    int total = pix;
    switch (align) {
    case SwingConstants.CENTER:
      pix = rectangle.x + (rectangle.width - total) / 2;
      break;
    case SwingConstants.LEFT:
    default:
      pix = rectangle.x;
      break;
    }
    for (int off : IntRange.positive(myChars.length))
      graphics.drawString("" + myChars[off], pix + deltas[off], piy);
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    if (triad != null)
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        scoreModel.cadenceModel.toggleBeg(triad);
        break;
      case MouseEvent.BUTTON2: {
        scoreModel.playbackModel.restoreSilence();
        // ---
        scoreModel.cadenceModel.toggleSelected(triad);
        VirtualStudio virtualStudio = HcSvntDracones.getVirtualStudio();
        ChordScore chordScore = virtualStudio.createChordScore();
        virtualStudio.getNrpnFor(chordScore.channel, Dynamic.MF).forEach( // ??? dynamics value is debatable
            nrpn -> new MidiLive(TpfLocal.INSTANCE.getMidiPut()).sendNrpnAndData(virtualStudio.nrpn_channel, nrpn, 0x7f));
        Score score = ChordScoreEmit.singleChord( //
            scoreModel.myScore, //
            triad.set(), //
            chordScore, //
            scoreModel.audioModel.getNormalVelocity() //
        );
        final int duration = score.quarter;
        int last = -1;
        {
          final int defaultChannel = virtualStudio.getDefaultChannel();
          for (Voice voice : score.voices) {
            Torrent torrent = voice.navigableMap.get(0);
            last = scoreModel.playbackModel.playLive( //
                torrent.first().tone().pitch(), torrent.attributes.velocity, defaultChannel);
          }
          final int playLive_final = last;
          new Thread(() -> {
            try {
              long myLong = SI.MILLISECONDS.longValue(scoreModel.myScore.seconds(duration));
              Thread.sleep(Math.min(myLong, 800));
            } catch (Exception exception) {
              exception.printStackTrace();
            }
            if (playLive_final == scoreModel.playbackModel.playLive_index) {
              scoreModel.playbackModel.restoreSilence();
              virtualStudio.getNrpnFor(chordScore.channel, Dynamic.MF).forEach( //
                  nrpn -> new MidiLive(TpfLocal.INSTANCE.getMidiPut()).sendNrpnAndData(virtualStudio.nrpn_channel, nrpn, 0));
            }
          }).start();
        }
        break;
      }
      case MouseEvent.BUTTON3:
        scoreModel.cadenceModel.toggleEnd(triad);
        break;
      }
    jComponent.repaint();
  }
}
