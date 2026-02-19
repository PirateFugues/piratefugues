// code by jph
package tpf.gui.row;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Shape;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ch.alpine.sonata.Clef;
import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.ScoreEntry;
import ch.alpine.sonata.Stem;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.mid.cmp.AudioConfiguration;
import ch.alpine.sonata.scr.Score;
import sys.dat.BivariateMap;
import sys.mat.IntRange;
import tpf.eng.mod.AdvAudioModel;
import tpf.eng.mod.VoiceModel;
import tpf.gui.BridgesRender;
import tpf.gui.ClefMenu;
import tpf.gui.Colors;
import tpf.gui.ComponentFactory;
import tpf.gui.StemIcon;
import tpf.gui.col.ShapeType;
import tpf.gui.eng.AbstractBeam;
import tpf.gui.eng.AbstractRender;
import tpf.gui.eng.ModernRender;
import tpf.gui.eng.RenderAttributes;
import tpf.prj.StalemateProjection;
import tpf.prj.bas.Condition;
import tpf.prj.bas.Conditioner;

// FIXME TPF when clicking ornament over free space -> note might be inserted!
public abstract class MultiVoiceRow extends StaffRow {
  static final Color tangentsColor = Colors.GLOBAL.GOLD;
  // ---
  protected List<VoiceModel> voiceModelList = new ArrayList<>();

  /** the extra panel helps {@link MaterialRow} to add more components */
  public MultiVoiceRow(Collection<VoiceModel> collection) {
    this.voiceModelList.addAll(collection);
    JPanel jPanelEast = new JPanel(new BorderLayout());
    {
      final JButton jButton;
      if (hasSingleVoice()) {
        jButton = createSmallButton(null, "stem up/down");
        final VoiceModel voiceModel = getFirstVoiceModel();
        jButton.addActionListener(myActionEvent -> {
          voiceModel.stem = voiceModel.stem.toggle();
          jComponent.repaint();
          jButton.setIcon(StemIcon.MAP.get(voiceModel.stem));
        });
        voiceModel.scoreModel.metaSubscribers.add(score -> jButton.setIcon(StemIcon.MAP.get(voiceModel.stem)));
      } else {
        jButton = createSmallButton(ComponentFactory.ICON_NULL, "stems disabled");
        jButton.setEnabled(false);
      }
      jPanelEast.add("North", jButton);
    }
    // ---
    {
      JLabel jLabel = new JLabel();
      jLabel.addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent mouseEvent) {
          ClefMenu clefMenu = new ClefMenu(scoreModel.clefBoundsModel) {
            @Override
            public void action(Clef clef) {
              for (VoiceModel voiceModel : voiceModelList) {
                voiceModel.voice.clef = clef;
                voiceModel.clefSubscribers.forEach(myClefSubscriber -> myClefSubscriber.clefChanged(clef));
              }
              scoreModel.fireChange(0, scoreModel.myScore.ticks());
            }
          };
          clefMenu.showRight(jLabel, jLabel.getBounds(), getFirstVoiceModel().voice.clef);
        }
      });
      VoiceModel voiceModel = getFirstVoiceModel();
      voiceModel.clefSubscribers.add(myClef -> jLabel.setIcon(ClefMenu.MAP.get(voiceModel.voice.clef)));
      voiceModel.scoreModel.metaSubscribers.add(myScore -> jLabel.setIcon(ClefMenu.MAP.get(voiceModel.voice.clef)));
      jPanelEast.add("Center", jLabel);
    }
    // ---
    {
      JButton jButtonPlay = createSmallButton(iconPlay, "play notes in staff");
      jButtonPlay.addActionListener(getPlayActionListener());
      jPanelEast.add("South", jButtonPlay);
    }
    jPanel.add("East", jPanelEast);
  }

  protected int[] getHeightPartition() {
    int[] myInt = new int[voiceModelList.size() + 1];
    int height = jComponent_getSize().height;
    for (int c0 = 1; c0 <= voiceModelList.size(); ++c0)
      myInt[c0] = c0 * height / voiceModelList.size();
    return myInt;
  }

  boolean hasSingleVoice() {
    return voiceModelList.size() == 1;
  }

  protected final VoiceModel getFirstVoiceModel() { // TODO TPF design so that this is only valid for single-voice rows
    // new RuntimeException("choice of voice is not unique!").printStackTrace();
    return voiceModelList.get(0);
  }

  protected final VoiceModel getVoiceModelForIndex(int voice) {
    for (VoiceModel voiceModel : voiceModelList)
      if (voiceModel.getIndex() == voice)
        return voiceModel;
    return null;
  }

  /** finds reasonable {@link VoiceModel} that does not have a {@link Note} at ticks
   * 
   * @param ticks
   * @param ivory
   * @return null if no {@link VoiceModel} was identified */
  // TODO TPF this produces questionable results
  public VoiceModel getVoiceModelFree(int ticks, int ivory) {
    NavigableMap<ScoreEntry, VoiceModel> sortedMap = new TreeMap<>();
    for (VoiceModel voiceModel : voiceModelList) {
      int d_hi = voiceModel.voice.freeAt(ticks); // distance
      boolean isFree = 0 < d_hi;
      if (isFree) {
        int d_lo = d_hi;
        Entry<Integer, Torrent> entry = voiceModel.voice.navigableMap.lowerEntry(ticks);
        if (entry != null)
          d_lo = Math.abs(entry.getKey() + entry.getValue().ticks() - ticks);
        int d_ivory = Integer.MAX_VALUE;
        if (!isFree) {
          Note note = voiceModel.voice.getNote(ticks, false);
          d_ivory = Math.abs(note.tone().ivory().ivory() - ivory);
        }
        ScoreEntry scoreEntry = new ScoreEntry(Math.min(d_lo, d_hi), d_ivory);
        sortedMap.put(scoreEntry, voiceModel);
      }
    }
    return sortedMap.isEmpty() ? null : sortedMap.firstEntry().getValue();
  }

  @Override
  public Clef getStaffClef() {
    return voiceModelList.get(0).voice.clef;
  }

  /** getPlayActionListener is for override by {@link MaterialRow} */
  protected ActionListener getPlayActionListener() {
    return actionEvent -> {
      AudioConfiguration audioConfiguration = scoreModel.audioModel.getAudioConfiguration(new LinkedList<>());
      for (VoiceModel voiceModel : voiceModelList)
        audioConfiguration.voices.add(voiceModel.voice);
      scoreModel.audioModel.togglePlay(audioConfiguration);
    };
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    int incr = (voiceModelList.size() - 1) * (8 + 2 * zoom);
    return (zoom + 3) * (25 + 4) + incr; // this should depend on bounds
  }

  @Override
  public final int getIvory_zero() {
    ivory_unit = abstractPlugin.zoom() + 3; // TODO TPF magic formula
    // ---
    int center_ivory = KeySignature.C.dodecatonicScale().getIvory(getStaffClef().center_ivory.white()).ivory();
    ivory_zero = Math.round(jComponent_getSize().height / 2 + center_ivory * ivory_unit);
    return ivory_zero;
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    getIvory_zero();
    // ---
    Score score = scoreModel.myScore;
    Clef clef = getStaffClef();
    // ---
    staffMeasureHelper(graphics, clef);
    staffMeasureLines(graphics, clef);
    staffMeasureSubdividers(graphics, clef, score);
    // ---
    {
      double width = RenderAttributes.measureLineWidth(abstractPlugin.zoom());
      double back = (width - 1) / 2;
      int ivory = clef.helperLines.last();
      double piy = ivory_zero - ivory_unit * ivory - back;
      double height = width + ivory_unit * 8;
      double alpha = scoreModel.displayConfiguration.colorValue / 15.0; // crappy design
      BufferedImage bufferedImage = scoreModel.displayConfiguration.staffTerminator.getBufferedImage(0.1 + alpha);
      double extent = bufferedImage.getWidth() / (double) bufferedImage.getHeight() * height;
      // I*w/h=x
      int pix = ticks_unit * score.measure() * score.measures() - (int) (extent / 2);
      graphics.drawImage(bufferedImage, pix, (int) piy, (int) extent, (int) height, jComponent);
    }
    // ---
    BridgesRender.renderBridges(graphics, this, voiceModelList.stream().map(VoiceModel::getIndex).collect(Collectors.toSet()));
    // ---
    for (VoiceModel voiceModel : voiceModelList) {
      // final int voice = myVoiceModel.getIndex();
      // renderScoreEntryProjections(myGraphics, myVoiceModel.myVoice, voice);
      renderTorrents(graphics, voiceModel);
    }
  }

  protected boolean drawStems = true; // ScoreRow uses false

  /** @return {1=1, 2=2, 3=2} when quarter=4 */
  private Map<Integer, Integer> groupingMap() {
    Score score = scoreModel.myScore;
    Map<Integer, Integer> map = new HashMap<>();
    int count = 1;
    int order = 1;
    for (int ticks = 1; ticks < score.quarter; ++ticks) {
      map.put(ticks, order);
      ++count;
      if (order <= count) {
        count = 0;
        order *= 2;
        // TODO TPF investigate whether this should be related to division at all
        // right now 1/8 * 2 = 1/4 and bars go like that
      }
    }
    return map;
  }

  protected void renderDynamics(Graphics2D graphics, VoiceModel voiceModel, boolean alignTop, int height) {
    Voice voice = voiceModel.voice;
    final int _voice = voiceModel.getIndex();
    IntRange ticksRange = abstractPlugin.getTicksRange();
    RenderAttributes renderAttributes = createRenderAttributes(voiceModel);
    renderAttributes.height = height;
    renderAttributes.dynamics_alignTop = alignTop;
    AbstractRender abstractRender = scoreModel.displayConfiguration.abstractNotation.supplyRender(renderAttributes);
    {
      Entry<Integer, Dynamic> entry = voice.press.lowerEntry(ticksRange.min());
      if (entry != null) {
        renderAttributes.point2D = new Point2D.Double(abstractPlugin.jViewport_getViewRect().x, 0);
        renderAttributes.dynamics = entry.getValue();
        renderAttributes.dynamics_noHint = false;
        abstractRender.paintDynamics(graphics, renderAttributes);
      }
    }
    for (Entry<Integer, Dynamic> entry : ticksRange.capMap(voice.press).entrySet()) {
      int ticks = entry.getKey();
      renderAttributes.point2D = new Point2D.Double(ticks * ticks_unit, 0);
      renderAttributes.dynamics = entry.getValue();
      renderAttributes.dynamics_noHint = true;
      Shape shape = abstractRender.paintDynamics(graphics, renderAttributes);
      addShape(ShapeType.DYNAMICS, renderAttributes.dynamics, //
          new ScoreEntry(ticks, _voice), shape);
    }
  }

  private void renderTorrents(Graphics2D graphics, VoiceModel voiceModel) {
    Score score = scoreModel.myScore;
    final Voice voice = voiceModel.voice;
    final int _voice = voiceModel.getIndex();
    final int height = jComponent_getSize().height;
    Map<Integer, Integer> groupMap = groupingMap();
    IntRange ticksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) voice.navigableMap.keySet());
    final Font fontAccid = new Font(Font.DIALOG_INPUT, Font.PLAIN, ivory_unit * 4);
    // final Font myFontChord = new Font(Font.DIALOG_INPUT, Font.PLAIN, 3 + pitch_unit * 2);
    graphics.setFont(fontAccid);
    // final int segment = myAbstractBeam.segment;
    final int start = abstractPlugin.jViewport_getViewRect().x / ticks_unit;
    final int stemHeight = scoreModel.displayConfiguration.stemHeight;
    // final int unit = myScore.atom.times(myScore.quarter * 4 * AudioModel.factor).ceil();
    // ---
    RenderAttributes renderAttributes = createRenderAttributes(voiceModel);
    AbstractRender abstractRender = scoreModel.displayConfiguration.abstractNotation.supplyRender(renderAttributes);
    AbstractBeam abstractBeam = scoreModel.displayConfiguration.beamType.supplyBeam(abstractRender, renderAttributes);
    // ---
    final int segment = renderAttributes.segment;
    Collection<Entry<Integer, Torrent>> collection = //
        new LinkedList<>(ticksRange.capMap(voice.navigableMap).entrySet()); // copy for thread safety
    for (Entry<Integer, Torrent> entry : collection) {
      final int ticks_torrent = entry.getKey();
      final Torrent torrent = entry.getValue();
      {
        double del = scoreModel.displayConfiguration.colorGradient * 0.1; // otherwise in 0 ... 10
        renderAttributes.color = scoreModel.displayConfiguration.getColor( //
            torrent.attributes, 1 - del * 0.4, 1, 1);
        renderAttributes.colorDarker = scoreModel.displayConfiguration.getColor( //
            torrent.attributes, 1, 1 - del * 0.7, 1);
      }
      NavigableMap<Integer, Note> navigableMap = torrent.getNoteMapAbsolute(ticks_torrent); // absolute ticks -> Note
      final Stem stem = voiceModel.stem;
      // still need to determine ticks of left frame border since != myTicksRange.min
      final int length = Math.min(ticks_torrent + torrent.ticks(), ticksRange.max()); // prevents overly long torrents to be drawn to the right
      Entry<Integer, Note> myFirst = navigableMap.lowerEntry(start + 1);
      final int first = Math.floorDiv(myFirst == null ? start : myFirst.getKey(), segment) * segment;
      for (int beg = first; beg < length; beg += segment) {
        NavigableMap<Integer, List<Note>> sortedMap = new TreeMap<>();
        for (Entry<Integer, Note> noteEntry : navigableMap.subMap(beg, beg + segment).entrySet()) {
          int ticks = noteEntry.getKey();
          Note note = noteEntry.getValue();
          // boolean inHepta = scoreModel.heptaModel.isToneInsideAt(ticks, note.tone());
          // if (!inHepta) {
          // boolean isImplied = scoreModel.heptaModel.isToneImpliedAt(ticks, note.tone());
          // Point point = getPoint(ticks, note.tone().ivory().ivory());
          // int cen = stem.signature() * 3 * ivory_unit;
          // Shape shape = new Rectangle2D.Double(ticks * ticks_unit, point.y - cen - 2 * ivory_unit, ticks_unit, 4 * ivory_unit);
          // addShape(ShapeType.TONE_NOT_IMPLIED, note, new ScoreEntry(ticks, _voice), shape); // TODO TPF and then modif hepta
          // Color color = isImplied ? new Color(255, 255, 128, 96) : new Color(255, 128, 128, 96);
          // graphics.setColor(color);
          // graphics.fill(shape);
          // }
          // ---
          renderAttributes.ticks = ticks;
          renderAttributes.note = note;
          Point2D point = renderAttributes.point2D = renderAttributes.getNoteCenter(ticks, note);
          abstractRender.paintHead(graphics, renderAttributes);
          {
            int ovr = 1;
            int upr = Math.min(-stem.signature() * stemHeight, -ovr);
            addShape(ShapeType.NOTE, note, new ScoreEntry(ticks, _voice), //
                new Rectangle2D.Double(ticks * ticks_unit, point.getY() + upr * ivory_unit, //
                    note.ticks() * ticks_unit, ivory_unit * (stemHeight + ovr)));
            if (1 == voiceModelList.size()) // does not yield
              addShape(ShapeType.NOTE_SINGLE, note, new ScoreEntry(ticks, _voice), //
                  new Rectangle2D.Double(ticks * ticks_unit, 0, //
                      note.ticks() * ticks_unit, height));
          }
          {
            Ornament ornament = voice.shake.get(ticks);
            if (ornament != null) {
              renderAttributes.ornament = ornament;
              renderAttributes.ornament_canConvert = AdvAudioModel.canConvertOriginal(score, note.ticks(), ornament);
              // final int unit = myOrnament.getUnit(AudioModel.factor, myScore);
              // myRenderAttributes.myOrnament_canConvert = myOrnament.canConvert(myNote.ticks * AudioModel.factor, unit);
              Shape shape = abstractRender.paintOrnament(graphics, renderAttributes);
              addShape(ShapeType.ORNAMENT, ornament, new ScoreEntry(ticks, _voice), shape);
            }
          }
          // ---
          Entry<Integer, List<Note>> lowerEntry = sortedMap.lowerEntry(ticks);
          boolean myBoolean = false;
          if (lowerEntry != null) {
            Note prev = lowerEntry.getValue().get(lowerEntry.getValue().size() - 1);
            myBoolean = groupMap.containsKey(note.ticks()) && groupMap.containsKey(prev.ticks())
                && groupMap.get(note.ticks()).equals(groupMap.get(prev.ticks()));
            if (myBoolean)
              lowerEntry.getValue().add(note);
          }
          if (!myBoolean)
            sortedMap.put(ticks, new LinkedList<>(List.of(note)));
        } // end all notes of segment
        if (drawStems) // ... and beams, flags, ...
          for (Entry<Integer, List<Note>> mySegment : sortedMap.entrySet())
            abstractBeam.drawSegment(graphics, mySegment.getKey(), mySegment.getValue());
      }
    }
  }

  @Deprecated // TODO TPF evaluate function
  private void renderScoreEntryProjections(Graphics2D myGraphics, VoiceModel myVoiceModel) {
    Voice myVoice = myVoiceModel.voice;
    final int voice = myVoiceModel.getIndex();
    RenderAttributes myRenderAttributes = createRenderAttributes(myVoiceModel);
    // ---
    if (!Conditioner.getInstance().isEmpty())
      if (scoreModel.conditionMap.containsKey(Condition.Stalemate)) {
        StalemateProjection myStalemateProjection = (StalemateProjection) scoreModel.conditionMap.get(Condition.Stalemate);
        IntRange myTicksRange = abstractPlugin.getTicksRange((NavigableSet<Integer>) myVoice.navigableMap.keySet());
        myGraphics.setColor(Colors.withAlpha(Color.RED, 96));
        for (int ticks : myTicksRange) {
          ScoreEntry myScoreEntry = new ScoreEntry(ticks, voice);
          if (myStalemateProjection.navigableMap.containsKey(myScoreEntry)) {
            Note note = myVoice.getNote(ticks, false);
            // Pitch myPitch = myScoreModel.mySnapshot.myScoreArray.getPitch(myScoreEntry.voice(), myScoreEntry.ticks());
            if (note != null) {
              Point2D myPoint = myRenderAttributes.getNoteLeft( //
                  myScoreEntry.ticks(), //
                  // myScoreModel.myScore.myKeySignature.myChromaticScale.getTone(myNote.myTone.pitch)
                  note.tone());
              Rectangle2D myRectangle2D = new Rectangle2D.Double( //
                  myPoint.getX(), myPoint.getY() - ivory_unit, //
                  ticks_unit * 0.2, 2 * ivory_unit);
              myGraphics.fill(myRectangle2D);
            }
          }
        }
      }
  }

  /** @param graphics
   * @param ticks
   * @param iterable
   * @param ticks_width only used for gradient */
  protected void shadeTorrents(Graphics2D graphics, final int ticks, Iterable<Torrent> iterable, final int ticks_width) {
    Color color = scoreModel.displayConfiguration.getColorHue(40. / 256, 1, .9, .3); // .25
    int quarter = scoreModel.myScore.quarter;
    Paint paint = new GradientPaint( //
        new Point2D.Float(ticks * ticks_unit, 0), color, // Colors.alpha064(tangentsColor)
        new Point2D.Float((ticks + ticks_width) * ticks_unit, 0), Colors.withAlpha(tangentsColor, 0));
    graphics.setPaint(paint);
    Set<ScoreEntry> myBlock = new HashSet<>();
    NavigableSet<Integer> navigableSet = new TreeSet<>();
    BivariateMap<Integer, Integer, Integer> bivariateMap = new BivariateMap<>(null);
    for (Torrent torrent : iterable) {
      int ticks_local = 0;
      for (Note note : torrent) {
        final int ivory = note.tone().ivory().ivory();
        bivariateMap.put(ticks_local, ivory, //
            bivariateMap.containsKey(ticks_local, ivory) ? //
                Math.min(bivariateMap.get(ticks_local, ivory), note.ticks()) : note.ticks());
        ScoreEntry scoreEntry = new ScoreEntry(ticks + ticks_local, ivory);
        if (myBlock.add(scoreEntry)) {
          // TODO TPF reuse ModernRender.protected_paintHead
          Point point = getPoint(ticks + ticks_local, ivory);
          // Polygon myPolygon = ModernRender.getHeadPolygon(ivory_unit - 1, myPoint.x, myPoint.y);
          Path2D path2D = ModernRender.getHeadPath(ivory_unit - 1, point.x, point.y);
          if (note.ticks() < quarter * 2)
            // myGraphics.fillPolygon(myPolygon);
            graphics.fill(path2D);
          else
            // myGraphics.drawPolygon(myPolygon);
            graphics.draw(path2D);
        }
        ticks_local += note.ticks();
        navigableSet.add(ticks_local);
      }
    }
    // ---
    // TODO TPF this does not go well with gradientPaint!
    // myGraphics.setColor(myColor); // Colors.alpha064(tangentsColor)
    for (Entry<Integer, Map<Integer, Integer>> entry : bivariateMap.entrySet()) {
      int ticks_local = entry.getKey();
      for (Entry<Integer, Integer> subEntry : entry.getValue().entrySet()) {
        int width = subEntry.getValue();
        if (!navigableSet.subSet(ticks_local + 1, ticks_local + width).isEmpty()) {
          int cix = (ticks + ticks_local) * ticks_unit + ticks_unit / 2; // center of note
          int ivory = subEntry.getKey();
          // drawTicks3DRect(myGraphics, cix, ivory, width);
          int ciy = ivory_zero - ivory * ivory_unit;
          graphics.draw(new Rectangle2D.Double( //
              cix + ticks_unit - ticks_unit / 3, ciy - ivory_unit / 2, (width - 2) * ticks_unit + ticks_unit / 2, ivory_unit - 1));
        }
      }
    }
  }
  // private void drawTicks3DRect(Graphics2D myGraphics, int cix, int ivory, int width) {
  // redundant code to AbstractBeam.drawDuration
  // int ciy = ivory_zero - ivory * ivory_unit;
  // myGraphics.draw(new Rectangle2D.Double( //
  // cix + ticks_unit - ticks_unit / 3, ciy - ivory_unit / 2, (width - 2) * ticks_unit + ticks_unit / 2, ivory_unit - 1));
  // myGraphics.draw3DRect(cix + ticks_unit - ticks_unit / 3, ciy - ivory_unit / 2, (ticks - 2) * ticks_unit + ticks_unit / 2, ivory_unit - 1, true);
  // }
}
