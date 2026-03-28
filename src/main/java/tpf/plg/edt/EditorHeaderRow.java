// code by jph
package tpf.plg.edt;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.SortedMap;

import ch.alpine.sonata.Note;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.io.NativeNoteFormat;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.utl.Normalization;
import sys.mat.IntRange;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.col.ShapeType;
import tpf.gui.row.ConditionRow;
import tpf.gui.row.NumberRow;
import tpf.plg.Plugin;
import tpf.plg.ScorePlugin;
import tpf.prj.ExchangeProjection;
import tpf.prj.ScoreEntryProjection;
import tpf.prj.TrackingProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;
import tpf.syn.bld.IvoryLineup;
import tpf.syn.tan.Tangents;
import tpf.syn.tan.TangentsVoice;

public class EditorHeaderRow extends HooksHeaderRow {
  /** @param voiceModel should not be {@link MaterialModel} */
  public EditorHeaderRow(VoiceModel voiceModel, ScorePlugin scorePlugin) {
    super(voiceModel);
    appendInlayBuilderSubscriber(voiceModel, scorePlugin);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    super.renderShapes(graphics);
    switch (scoreModel.displayConfiguration.bundleInfo) {
    case NONE:
      break;
    case TANGENTS:
      renderTangents(graphics);
      break;
    case TRACKING:
      renderScoreEntryProjection(graphics, (TrackingProjection) scoreModel.conditionMap.get(Condition.Tracking), true);
      break;
    case EXCHANGE:
      renderScoreEntryProjection(graphics, (ExchangeProjection) scoreModel.conditionMap.get(Condition.Exchange), false);
      break;
    }
    renderTrackingIssues(graphics);
    renderInlayBufferSize(graphics, ColorUtil.alpha064(Color.gray));
    renderIvoryDelta(graphics);
    renderTangentsExtends(graphics);
  }

  /** writes number of delta-ivory next to torrent identified as material
   * for instance 5 means one 5th above */
  private void renderIvoryDelta(Graphics2D graphics) {
    final int height = jComponent_getSize().height;
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, height));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    IntRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) voiceModel.voice.navigableMap.keySet());
    for (Entry<Integer, Torrent> entry : ticksRange.capMap(voiceModel.voice.navigableMap).entrySet()) {
      final Torrent torrent = entry.getValue();
      int pix = entry.getKey() * ticks_unit;
      if (torrent.attributes.isAppended()) {
        Torrent material = scoreModel.repertoire.getByIndex(torrent.attributes.getIndex());
        int delta = Normalization.estimateIvoryDelta(torrent, material);
        String string = "" + delta;
        graphics.setColor(drawground);
        graphics.fillRect(pix + ticks_unit, 0, fontMetrics.stringWidth(string), height);
        graphics.setColor(scoreModel.displayConfiguration.getColor(torrent.attributes, 1, .7, 1));
        graphics.drawString(string, pix + ticks_unit, height - fontMetrics.getMaxDescent());
      }
    }
  }

  private void renderTangentsExtends(Graphics2D graphics) {
    final int height = jComponent_getSize().height;
    int zoom = abstractPlugin.abstractFrame.zoom;
    // int voice = myVoiceModel.getIndex();
    graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, height + 8 + zoom));
    FontMetrics fontMetrics = graphics.getFontMetrics();
    // NavigableSet<Integer> myNavigableSet = TangentsVoice.extendables(myVoiceModel.myVoice);
    IntRange ticksRange = abstractPlugin.getTicksRange();
    TangentsVoice tangentsVoice = new TangentsVoice(scoreModel.myScore.division, voiceModel.voice); // here, so that updated while dragging note
    NavigableSet<Integer> navigableSet = tangentsVoice.extendables();
    for (int ticks : navigableSet.subSet(ticksRange.min(), ticksRange.max())) {
      Tangents tangents = tangentsVoice.getLowerTransit(ticks); // TODO TPF THIS IS BEST DECIDED/precomputed elsewhere
      Shape shape = new Rectangle(ticks * ticks_unit, 0, ticks_unit, height);
      addShape(ShapeType.TANGENTS_ARROW, tangents, new ScoreEntry(ticks, voiceModel.getIndex()), shape); // the null is probably not final
      graphics.setColor(ColorUtil.alpha128(Color.WHITE));
      graphics.fill(shape);
      graphics.setColor(Color.lightGray);
      String string = "\u00BB"; // right-pointing double angle quotation mark
      int ofs = (ticks_unit - fontMetrics.stringWidth(string)) / 2;
      graphics.drawString(string, ticks * ticks_unit + ofs, height - zoom / 2); // \u00BB \uFFEB
    }
  }

  private void renderTangents(Graphics2D graphics) {
    if (!Conditioner.getInstance().isEmpty()) {
      final int height = NumberRow.rowHeight(abstractPlugin.zoom()); // myJComponent_getSize().height;
      graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, height + 2));
      int voice = voiceModel.getIndex();
      IntRange ticksRange = abstractPlugin.getTicksRange();
      for (Entry<Integer, Tangents> entry : scoreModel.tangentsScore.tangentsVoices.get(voice) //
          .navigableMap.subMap(ticksRange.min(), ticksRange.max()).entrySet()) {
        final int ticks = entry.getKey();
        final Tangents myTangents = entry.getValue();
        final int ticks_offset = ticks * ticks_unit;
        Shape myShape = new Rectangle(ticks_offset, 0, ticks_unit, height);
        addShape(ShapeType.TANGENTS_POINT, myTangents, new ScoreEntry(ticks, voice), myShape); // the null is probably not final
        int value = Conditioner.getInstance().tangentsBundle.count(myTangents);
        String myString = "" + value;
        graphics.setColor(NumberRow.getDefaultShading(value));
        graphics.fill(myShape);
        graphics.setColor(NumberRow.getDefaultFontColor(value));
        graphics.drawString(myString, ticks_offset + 1, height); // - myFontMetrics.getMaxDescent()
      }
    }
  }

  // used by StckHdr, EdtHdr
  private void renderScoreEntryProjection(Graphics2D graphics, ScoreEntryProjection<?> scoreEntryProjection, boolean atNotes) {
    if (!Conditioner.getInstance().isEmpty()) {
      final int height = NumberRow.rowHeight(abstractPlugin.zoom()); // myJComponent_getSize().height;
      graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, height + 2));
      int voice = voiceModel.getIndex();
      // ScoreEntryProjection<?> myScoreEntryProjection = (TrackingProjection) myScoreModel.myConditionMap.get(Condition.Tracking);
      IntRange ticksRange = abstractPlugin.getTicksRange();
      Collection<ScoreEntry> collection;
      synchronized (scoreEntryProjection.navigableMap) { // this needs equivalent elsewhere
        collection = new LinkedList<>( //
            scoreEntryProjection.navigableMap.subMap( //
                ScoreEntry.ticksMark(ticksRange.min()), //
                ScoreEntry.ticksMark(ticksRange.max())).keySet());
      }
      Map<Integer, Note> map = voiceModel.voice.getNoteMapAbsolute(); // TODO TPF not efficient
      FontMetrics fontMetrics = graphics.getFontMetrics();
      for (ScoreEntry scoreEntry : collection)
        if (scoreEntry.voice() == voice) {
          final int value = scoreEntryProjection.getInteger(scoreEntry);
          final String string = "" + value;
          final int ticks = atNotes ? map.get(scoreEntry.ticks()).ticks() : 1;
          final int width = Math.min(Math.max(ticks_unit, fontMetrics.stringWidth(string) + 1), ticks * ticks_unit);
          final int ticks_offset = scoreEntry.ticks() * ticks_unit;
          Shape shape = new Rectangle(ticks_offset, 0, width, height);
          addShape(ShapeType.TRACKING_POINT, scoreEntryProjection, scoreEntry, shape);
          // ---
          graphics.setColor(NumberRow.getDefaultShading(value));
          graphics.fill(shape);
          graphics.setColor(NumberRow.getDefaultFontColor(value));
          graphics.drawString(string, ticks_offset + 1, height);
        }
    }
  }

  // used by StckHdr, EdtHdr
  protected void renderTrackingIssues(Graphics2D graphics) {
    if (!Conditioner.getInstance().isEmpty())
      if (scoreModel.conditionMap.containsKey(Condition.Tracking)) {
        final int height = jComponent_getSize().height;
        graphics.setFont(new Font(Font.DIALOG, Font.PLAIN, height));
        FontMetrics fontMetrics = graphics.getFontMetrics();
        int voice = voiceModel.getIndex();
        TrackingProjection trackingProjection = (TrackingProjection) scoreModel.conditionMap.get(Condition.Tracking);
        IntRange ticksRange = abstractPlugin.getTicksRange();
        Collection<Entry<ScoreEntry, Integer>> collection;
        synchronized (trackingProjection.navigableMap) { // this needs equivalent elsewhere
          collection = new LinkedList<>( //
              trackingProjection.navigableMap.subMap(ScoreEntry.ticksMark(ticksRange.min()), ScoreEntry.ticksMark(ticksRange.max())).entrySet());
        }
        for (Entry<ScoreEntry, Integer> entry : collection) {
          ScoreEntry scoreEntry = entry.getKey();
          if (scoreEntry.voice() == voice) {
            int value = entry.getValue();
            int pix = scoreEntry.ticks() * ticks_unit;
            if (0 == value) {
              graphics.setPaint(new GradientPaint(0, 0, ColorUtil.alpha064(Color.WHITE), 0, height, ConditionRow.issueColor));
              graphics.fillRect(pix, 0, ticks_unit, height);
              graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, height));
              graphics.setColor(Color.gray);
              String myString = "t";
              int width = fontMetrics.stringWidth(myString);
              graphics.drawString(myString, pix + (ticks_unit - width) / 2, height - 2);
            }
          }
        }
      }
  }

  @Override
  protected void ctrlButton1(int mouse_ticks) {
    ivoryLineup(mouse_ticks);
  }

  // Deprecated
  private void ivoryLineup(int mouse_ticks) {
    Score score = scoreModel.myScore;
    if (score.triad.containsKey(mouse_ticks) && voiceModel.voice.getEntryOver(mouse_ticks) == null) {
      System.out.println("WHAT IS THIS");
      Note seed = NativeNoteFormat.INSTANCE.parseNote("c0 1");
      {
        Entry<Integer, Torrent> entry = voiceModel.voice.navigableMap.lowerEntry(mouse_ticks);
        if (entry != null)
          seed = entry.getValue().last();
      }
      Entry<Integer, Torrent> myHi = voiceModel.voice.navigableMap.higherEntry(mouse_ticks);
      SortedMap<Integer, Triad> sortedMap = myHi == null ? score.triad.tailMap(mouse_ticks) : score.triad.subMap(mouse_ticks, myHi.getKey());
      int first = mouse_ticks; // mySortedMap.firstKey();
      Chord chord = Theory.uniform.getChord(sortedMap.get(first));
      int ticks = 1 < sortedMap.size() ? sortedMap.tailMap(first + 1).firstKey() : first + 1;
      IvoryLineup ivoryLineup = new IvoryLineup(score.keySignature, seed, chord, ticks - mouse_ticks);
      for (Entry<Integer, Triad> entry : sortedMap.tailMap(first + 1).entrySet()) {
        int now = entry.getKey();
        Integer myInteger = score.triad.higherKey(now);
        if (200 < ivoryLineup.inlayBuffer.upperBoundSize())
          break;
        if (myInteger == null)
          myInteger = now + 1;
        if (myHi != null)
          myInteger = Math.min(myHi.getKey(), myInteger);
        ivoryLineup.feed(Theory.uniform.getChord(entry.getValue()), myInteger - now);
      }
      if (!ivoryLineup.inlayBuffer.isEmpty()) {
        abstractPlugin.abstractFrame.setPlugin(Plugin.Inlay);
        voiceModel.install(ivoryLineup.inlayBuffer.toGranyInlay(mouse_ticks));
      } else
        System.out.println("empty");
    }
  }
}
