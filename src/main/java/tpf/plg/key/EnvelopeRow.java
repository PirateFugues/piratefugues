// code by jph
package tpf.plg.key;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Map.Entry;

import ch.alpine.bridge.swing.SpinnerLabel;
import eng.Ivory;
import eng.PitchRange;
import mid.MidiChannel;
import sys.col.Colors;
import sys.mat.IntRange;
import tpf.eng.mod.VoiceModel;
import tpf.gui.key.Taste;

/** Ambitus = Tonumfang von Thema, Stimme, Instrument */
public final class EnvelopeRow extends TastaturRow {
  final VoiceModel voiceModel;
  final Color color;

  public EnvelopeRow(final VoiceModel voiceModel, Ivory ivoryBeg, Ivory ivoryEnd) {
    super(ivoryBeg, ivoryEnd);
    this.voiceModel = voiceModel;
    int voice = voiceModel.getIndex();
    color = voiceModel.scoreModel.displayConfiguration.palette.getColor(voice);
    // ---
    voiceModel.clefSubscribers.add(clef -> jComponent.repaint());
    // ---
    {
      SpinnerLabel<MidiChannel> midiChannelSpinner = SpinnerLabel.of(MidiChannel.values());
      midiChannelSpinner.setValue(MidiChannel._0);
      midiChannelSpinner.setToolTipText("instrument group of voice, and midi channel if supported by virtual studio");
      midiChannelSpinner.addSpinnerListener(myMidiChannel -> voiceModel.voice.channel = myMidiChannel.ordinal());
      voiceModel.scoreModel.metaSubscribers.add(myScore -> midiChannelSpinner.setValue( //
          MidiChannel.fromOrdinalSafe(voiceModel.voice.channel)));
      jPanel.add("Center", midiChannelSpinner);
    }
  }

  private final PitchRange getPitchRange() {
    return voiceModel.pitchRange;
  }

  private final void setPitchRange(PitchRange pitchRange) {
    voiceModel.pitchRange = pitchRange.intersect(getPitchCover());
  }

  @Override
  protected final void render(Graphics2D graphics) {
    // PerformanceNode.push("render");
    Dimension dimension = jComponent_getSize();
    final int height = dimension.height;
    {
      Dimension extended = new Dimension(dimension);
      extended.height *= 2; // cheeky hack to extend black keys beyond bottom
      renderTastatur(graphics, extended);
    }
    // ---
    PitchRange clefRange = scoreModel.clefBoundsModel.getPitchRange(voiceModel.voice.clef);
    {
      {
        // shade forbidden
        graphics.setColor(Colors.withAlpha(Color.darkGray, 64));
        {
          IntRange intRange = getPixelRange(new PitchRange(getPitchCover().min(), clefRange.min()));
          graphics.fillRect(intRange.min(), 0, intRange.getWidth(), height);
        }
        {
          IntRange intRange = getPixelRange(new PitchRange(clefRange.max(), getPitchCover().max()));
          graphics.fillRect(intRange.min(), 0, intRange.getWidth(), height);
        }
      }
      {
        graphics.setColor(Colors.withAlpha(Color.WHITE, 32));
        IntRange intRange = getPixelRange(clefRange);
        graphics.fillRect(intRange.min(), 0, intRange.getWidth(), height);
      }
    }
    {
      graphics.setColor(Colors.alpha128(color));
      IntRange intRange = getPixelRange(getPitchRange());
      graphics.fillRect(intRange.min(), 0, intRange.getWidth(), height);
      graphics.drawRect(intRange.min(), 0, intRange.getWidth() - 1, height - 1);
    }
    {
      int size = 9;
      graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, size));
      FontMetrics fontMetrics = graphics.getFontMetrics();
      // int piy = myFontMetrics.getHeight();
      VoiceStatistics voiceStatistics = new VoiceStatistics(voiceModel.voice);
      for (Entry<Integer, Long> entry : voiceStatistics.map.entrySet()) {
        int pitch = entry.getKey();
        String string = "" + entry.getValue();
        int width = fontMetrics.stringWidth(string);
        IntRange intRange = getPixelRange(new PitchRange(pitch, pitch + 1));
        int pix = intRange.min() + (intRange.getWidth() - width) / 2;
        graphics.setColor(Colors.alpha128(clefRange.isInside(pitch) ? Color.darkGray : Color.red));
        graphics.drawString(string, pix, (height + size) / 2);
      }
    }
    // PerformanceNode.pop();
  }

  private IntRange getPixelRange(PitchRange pitchRange) {
    Taste tasteMin = tasteMap.higherEntry(pitchRange.min() - 1).getValue();
    Taste tasteMax = tasteMap.lowerEntry(pitchRange.max()).getValue();
    return new IntRange(getLowerX(tasteMin.myTone.pitch()), getUpperX(tasteMax.myTone.pitch()));
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    Taste taste = getTasteOver(mouseEvent.getPoint());
    if (taste != null) {
      switch (mouseEvent.getButton()) {
      case MouseEvent.BUTTON1:
        if (getPitchRange().max() < taste.myTone.pitch())
          setPitchRange(getPitchRange().withMax(taste.myTone.pitch()));
        else
          setPitchRange(getPitchRange().withMin(taste.myTone.pitch()));
        break;
      case MouseEvent.BUTTON3:
        setPitchRange(new PitchRange(Math.min(getPitchRange().min(), taste.myTone.pitch()), taste.myTone.pitch() + 1));
        break;
      }
      jComponent.repaint();
      scoreModel.requestTickedRepaint();
    }
  }

  private Taste tastePressed = null;
  private int offset_pressed = 0;

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    tastePressed = getTasteOver(mouseEvent.getPoint());
  }

  @Override
  public void lazyDragged(MouseEvent mouseEvent) {
    Taste taste = getTasteOver(mouseEvent.getPoint());
    if (tastePressed != null && taste != null) {
      int delta = taste.myTone.pitch() - tastePressed.myTone.pitch();
      if (delta - offset_pressed != 0) {
        setPitchRange(getPitchRange().translate(delta - offset_pressed));
        offset_pressed = delta;
        jComponent.repaint();
        scoreModel.requestTickedRepaint();
      }
    }
  }

  @Override
  public void mouseReleased(MouseEvent mouseEvent) {
    tastePressed = null;
    offset_pressed = 0;
  }

  @Override
  public void mouseWheelMoved(MouseWheelEvent mouseWheelEvent) {
    setPitchRange(getPitchRange().incrementWidth(-mouseWheelEvent.getWheelRotation()));
    jComponent.repaint();
    scoreModel.requestTickedRepaint();
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return 16 + zoom * 1;
  }
}
