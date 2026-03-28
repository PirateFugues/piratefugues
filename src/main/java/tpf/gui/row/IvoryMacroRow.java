// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.util.Map.Entry;

import ch.alpine.sonata.Attributes;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.PitchRange;
import ch.alpine.sonata.ScaleTranspose;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.scr.Scores;
import ch.alpine.sonata.utl.Normalization;
import sys.mat.IntRange;
import tpf.cfg.TpfLocal;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.mid.vst.MidiCompiler;

public class IvoryMacroRow extends TickedRow {
  // TODO TPF ivoryMacroRow is pretty wrong, since not chromatic but ivory!
  static final int margin = 1;
  private final VoiceModel voiceModel;
  private final int pitch_unit = 2; // also used as ivory_unit, but macroRow uses this as pitch unit!
  int pitch_zero; // for performance: assign "pitch_zero=getPitch_zero();" in render()

  public IvoryMacroRow(VoiceModel voiceModel) {
    this.voiceModel = voiceModel;
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    // TODO TPF this is wrong, but should depend on ivory!
    return scoreModel.clefBoundsModel.getPitchRange(voiceModel.voice.clef).getWidth() + margin + margin;
  }

  int getPitch_zero() { // where c0 is
    PitchRange pitchRange = scoreModel.clefBoundsModel.getPitchRange(voiceModel.voice.clef);
    return margin + pitchRange.max();
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    renderTowerMacro(graphics, ticks_unit);
    pitch_zero = getPitch_zero();
    // int pitch_zero_transpose = getPitch_zero() - myScoreModel.transpose; // minus, to move zero up if transpose > 0
    Dimension dimension = jComponent_getSize();
    graphics.setColor(getMeasureColor());
    graphics.drawLine(0, pitch_zero, dimension.width, pitch_zero);
    // ---
    PitchRange pitchRange = scoreModel.clefBoundsModel.getPitchRange(voiceModel.voice.clef);
    int span = pitchRange.getWidth();
    // FIXME TPF not sure why transpose==0
    int upper = pitchRange.max(); // myVoiceModel.myVoice.myClef.getPitchRange().max;
    // int piw = span;
    for (Entry<Integer, Torrent> entry : voiceModel.voice) {
      Torrent torrent = entry.getValue();
      Attributes attributes = torrent.attributes;
      int beg = entry.getKey();
      int len = entry.getValue().ticks();
      int pix = beg * ticks_unit;
      IntRange intRange = torrent.getIvoryRange();
      Color color = scoreModel.displayConfiguration.getColor(attributes, .8, 1, 1);
      graphics.setColor(ColorUtil.withAlpha(color, 48));
      if (attributes.isAppended())
        graphics.fill3DRect(pix, pitch_zero - upper * pitch_unit, len * ticks_unit, span * pitch_unit + 1, true);
      else
        graphics.fillRect(pix, pitch_zero - upper * pitch_unit, len * ticks_unit, span * pitch_unit + 1);
      graphics.setColor(ColorUtil.alpha064(color));
      if (attributes.isAppended())
        graphics.fill3DRect(pix, pitch_zero - intRange.max() * pitch_unit - 1, //
            len * ticks_unit, intRange.getWidth() * pitch_unit + 2, true); // pitch_zero_transpose
      // else
      // myGraphics.fillRect(pix, pitch_zero_transpose - max * pitch_unit - 1, len * ticks_unit, (max - min+1) * pitch_unit + 2);
    }
    // ---
    // BEGIN: draw notes
    graphics.setFont(new Font(Font.DIALOG_INPUT, Font.PLAIN, 10));
    int offset = pitch_zero;
    int ticks = 0;
    FontMetrics fontMetrics = graphics.getFontMetrics();
    for (Entry<Integer, Torrent> entry : voiceModel.voice) {
      ticks = entry.getKey();
      Torrent torrent = entry.getValue();
      Attributes attributes = torrent.attributes;
      for (Note note : torrent) {
        int pix = ticks * ticks_unit;
        int piy = pitch_zero - note.tone().ivory().ivory() * pitch_unit; // pitch_zero_transpose
        Color color = scoreModel.displayConfiguration.getColor(attributes, .8, 1, 192 / 255.);
        graphics.setColor(color);
        // myGraphics.fillRect(pix, piy - 1, pix, piy + 1);
        graphics.fillRect(pix, piy, note.ticks() * ticks_unit, pitch_unit);
        ticks += note.ticks();
      }
      if (torrent.attributes.isAppended())
        try {
          int index = torrent.attributes.getIndex();
          Torrent material = scoreModel.repertoire.getByIndex(index);
          int delta = Normalization.estimateIvoryDelta(torrent, material);
          KeySignature keySignature = scoreModel.myScore.keySignature;
          Note note = new Note(keySignature.diatonicScale().getTone(keySignature.tonic()), 1);
          ScaleTranspose scaleTranspose = new ScaleTranspose(keySignature.diatonicScale());
          note = scaleTranspose.transpose(note, delta);
          // KeySignature myKeySignature = myScoreModel.myScore.myKeySignature.incrementByTonic(res);
          String myString = note.tone().diatoneAlter().toStringUnicode() + " " + delta;
          if (fontMetrics.stringWidth(myString) < torrent.ticks() * ticks_unit || true) {
            // myGraphics.setColor(myTorrent.myAttributes.myColor.darker());
            graphics.drawString(myString, entry.getKey() * ticks_unit, offset);
          }
        } catch (Exception exception) {
          exception.printStackTrace();
        }
    }
    // END: draw notes
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1: {
      Entry<Integer, Torrent> entry = voiceModel.voice.getEntryOver(mouse_ticks);
      scoreModel.frameGroup.requestTicksVisible( //
          entry == null || !entry.getValue().attributes.isAppended() ? mouse_ticks : entry.getKey());
      // Entry<Integer, Torrent> myEntry = myVoiceModel.myVoice.getEntryOver(mouse_ticks);
      // myScoreModel.myFrameGroup.requestTicksVisible(myEntry == null ? mouse_ticks : myEntry.getKey());
      break;
    }
    case MouseEvent.BUTTON2:
      if (TpfLocal.INSTANCE.getMidiPut().isRunning())
        TpfLocal.INSTANCE.getMidiPut().stopSequencers();
      else {
        Entry<Integer, Torrent> entry = voiceModel.voice.getEntryOver(mouse_ticks);
        if (entry != null) {
          Score score = Scores.create(1);
          score.voices.get(0).navigableMap.put(0, entry.getValue());
          score.bpm = scoreModel.myScore.bpm == null ? Score.bpm_fallback : scoreModel.myScore.bpm; // probably not necessary to check for null
          score.quarter = scoreModel.myScore.quarter;
          TpfLocal.INSTANCE.getMidiPut().startSequence(MidiCompiler.play(score));
        }
      }
      break;
    }
  }
}
