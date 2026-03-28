// code by jph
package tpf.gui.row;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Rectangle2D;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Map.Entry;
import java.util.Optional;

import ch.alpine.sonata.Dynamic;
import ch.alpine.sonata.Ivory;
import ch.alpine.sonata.Natur;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.Relation;
import ch.alpine.sonata.Stem;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.mid.MidiLive;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.seq.SimpleChannelMap;
import ch.alpine.sonata.tri.Triad;
import sys.mat.IntRange;
import tpf.cfg.TpfLocal;
import tpf.eng.mod.ScoreClipboard;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ColorUtil;
import tpf.gui.DynamicMenu;
import tpf.gui.OrnamentMenu;
import tpf.gui.StringInput;
import tpf.gui.col.ShapeObject;
import tpf.gui.col.ShapeType;
import tpf.gui.eng.ModernRender;
import tpf.plg.edt.NoteEditor;
import tpf.plg.edt.OrnamentMatcher;
import tpf.plg.edt.TextMatcher;

public abstract class TorrentRow extends MultiVoiceRow {
  MouseNote mouseNote = null;

  void setMouseNote(int mouse_ticks, Note note) {
    if (mouseNote == null)
      mouseNote = new MouseNote();
    if (mouseNote.mouse_ticks != mouse_ticks || !mouseNote.note.equals(note)) {
      mouseNote.mouse_ticks = mouse_ticks;
      mouseNote.note = note;
      jComponent.repaint();
    }
  }

  void setMouseNoteNull() {
    boolean myBoolean = mouseNote != null;
    mouseNote = null;
    if (myBoolean)
      jComponent.repaint();
  }

  private Point mousePressed = null;
  private VoiceModel voiceModelPressed = null;
  private Note notePressed = null;
  /** stores duration of created note, for next note */
  private int lastTicks = 1;
  // ---
  private TorrentDrag torrentDrag = null;

  protected TorrentRow(Collection<VoiceModel> collection) {
    super(collection);
  }

  VoiceModel getVoiceFromPointY(MouseEvent mouseEvent) {
    int index = mouseEvent.getPoint().y * voiceModelList.size() / jComponent_getSize().height;
    return voiceModelList.get(index);
  }

  @Override
  protected void renderShapes(Graphics2D graphics) {
    getIvory_zero();
    final int height = jComponent_getSize().height;
    {
      setTextFont(graphics, scoreModel.displayConfiguration.lyricsFont);
      switch (voiceModelList.size()) { // some code redundant
      case 1: {
        VoiceModel voiceModel = voiceModelList.get(0);
        int max_texth = renderLyrics(graphics, voiceModel.voice.lyric, voiceModel.getIndex(), false);
        renderDynamics(graphics, voiceModel, false, height - max_texth);
        break;
      }
      case 2: // ---
      {
        {
          VoiceModel voiceModel = voiceModelList.get(0);
          int max_texth = renderLyrics(graphics, voiceModel.voice.lyric, voiceModel.getIndex(), true);
          renderDynamics(graphics, voiceModel, true, max_texth);
        }
        {
          VoiceModel voiceModel = voiceModelList.get(1);
          int max_texth = renderLyrics(graphics, voiceModel.voice.lyric, voiceModel.getIndex(), false);
          renderDynamics(graphics, voiceModel, false, height - max_texth);
        }
        break;
      }
      case 3: // ---
      {
        // TODO TPF not supported
        {
          VoiceModel voiceModel = voiceModelList.get(0);
          // int max_texth =
          renderLyrics(graphics, voiceModel.voice.lyric, voiceModel.getIndex(), true);
          // renderDynamics(myGraphics, myVoiceModel.myVoice, myVoiceModel.getIndex(), true, max_texth);
        }
        {
          // VoiceModel myVoiceModel = myVoiceModelList.get(1);
          // int max_texth = renderLyrics(myGraphics, myVoiceModel, false);
          // renderDynamics(myGraphics, myVoiceModel.myVoice, myVoiceModel.getIndex(), false, height - max_texth);
        }
        break;
      }
      default:
        break;
      }
    }
    // ---
    int voice = 0;
    for (StringInput stringInput : scoreModel.frameGroup.stringInputs) {
      if (stringInput.isVisible())
        for (VoiceModel voiceModel : voiceModelList)
          if (voiceModel.getIndex() == voice) {
            Voice myVoice = voiceModel.voice;
            int ticks = stringInput.getTicksText();
            Note note = myVoice.getNote(ticks, true);
            if (note != null) {
              Point point = getPoint(ticks, note.tone().ivory().ivory());
              int stemHeight = scoreModel.displayConfiguration.stemHeight;
              IntRange intRange = new IntRange(-stemHeight * ivory_unit, 0);
              if (voiceModel.stem.equals(Stem.DN))
                intRange = intRange.translate(stemHeight * ivory_unit);
              intRange = intRange.translate(point.y);
              // ---
              graphics.setColor(scoreModel.displayConfiguration.getColor(voice, 1, .5, .8));
              graphics.fill(new Rectangle2D.Double( //
                  ticks * ticks_unit, intRange.min() - ivory_unit, ticks_unit * .2, intRange.getWidth() + 2 * ivory_unit));
              // ---
              // myGraphics.setColor(myScoreModel.myDisplayConfiguration.getColor(voice, 0.5, 1, .2));
              // myGraphics.fill(new Rectangle2D.Double( //
              // ticks * ticks_unit, myIntRange.min, //
              // myNote.ticks * ticks_unit, myIntRange.getWidth()));
            }
          }
      ++voice;
    }
    // ---
    super.renderShapes(graphics);
    // ---
    if (hasSingleVoice())
      if (scoreModel.towerModel.myTowerMap.isEmpty()) {
        // VoiceModel myVoiceModel = getFirstVoiceModel();
        // if (myScoreModel.myDisplayConfiguration.voice1Div) {
        // Note myNote = myVoiceModel.myVoice.getNote(myVoiceModel.cursor_ticks - 1, false);
        // new Voice1DivVisual().render(myGraphics, myVoiceModel.cursor_ticks, myNote == null ? null : myNote.myTone.pitch, this);
        // }
      }
    // ---
    if (mouseNote != null) {
      graphics.setColor(ColorUtil.alpha128(Color.BLACK));
      Point point = getPoint(mouseNote.mouse_ticks, mouseNote.note.tone().ivory().ivory());
      Polygon polygon = ModernRender.getHeadPolygon(ivory_unit, point.x, point.y);
      graphics.drawPolygon(polygon);
      Score score = scoreModel.myScore;
      if (!score.keySignature.diatonicScale().containsExact(mouseNote.note.tone().diatoneAlter())) { // technically, this is redundant code
        String string = mouseNote.note.tone().diatoneAlter().alter().getAccidentalAbsoluteUnicode();
        Stem stem = Stem.UP; // getFirstVoiceModel().myVoice.myStem;
        int pfy = point.y + (1 - stem.signature() * 3) * ivory_unit;
        graphics.drawString(string, point.x - ivory_unit, pfy);
      }
    }
  }

  @Override
  public void mouseMoved(MouseEvent mouseEvent) {
    Note note = null;
    if (scoreModel.canEditTorrents()) {
      Point point = mouseEvent.getPoint();
      final int mouse_ticks = getTicksFromPoint(point);
      final int ivory = getIvory(point).ivory();
      VoiceModel voiceModel = getVoiceModelFree(mouse_ticks, ivory);
      if (voiceModel != null) {
        note = getChordNote(mouse_ticks, ivory, 1);
        if (note != null)
          setMouseNote(mouse_ticks, note);
      }
    }
    if (note == null)
      setMouseNoteNull();
    // ---
    super.mouseMoved(mouseEvent); // shape handling
  }

  @Override
  public void mouseExited(MouseEvent mouseEvent) {
    setMouseNoteNull();
    // ---
    super.mouseExited(mouseEvent); // shape handling
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    if (scoreModel.canEditTorrents()) {
      final int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
      VoiceModel voiceModel;
      Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), //
          EnumSet.of(ShapeType.NOTE, ShapeType.NOTE_SINGLE));
      voiceModel = optional.isEmpty() //
          ? getVoiceModelFree(mouse_ticks, getIvory(mouseEvent.getPoint()).ivory())
          : getVoiceModelForIndex(optional.orElseThrow().scoreEntry.voice());
      if (voiceModel != null) {
        scoreModel.selectedVoiceIndex = voiceModel.getIndex();
        mousePressed = mouseEvent.getPoint();
        Note note = voiceModel.voice.getNote(mouse_ticks, false); // check for overlapping note
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON1: // left: add single note
          if (note == null) { // space is free => add new note
            for (int c0 = 1; c0 < lastTicks; ++c0)
              if (voiceModel.voice.getNote(mouse_ticks + c0, false) != null) {
                lastTicks = c0;
                break;
              }
            int mouse_ivory = getIvory(mouseEvent.getPoint()).ivory();
            notePressed = getNoteHint(mouse_ticks, mouse_ivory, lastTicks);
            voiceModel.installNote(mouse_ticks, notePressed);
            SimpleChannelMap simpleChannelMap = new SimpleChannelMap(scoreModel.myScore.voices);
            new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play( //
                Relation.live(notePressed.tone().pitch()), //
                scoreModel.audioModel.getNormalVelocity(), //
                simpleChannelMap.channel(voiceModel.voice.midiInstrument));
          } else { // note exists already => mark instance for dragging
            torrentDrag = new TorrentDrag( //
                voiceModel.voice.getEntryOver(mouse_ticks).getValue(), //
                voiceModel.voice.navigableMap.lowerKey(mouse_ticks + 1), //
                mouse_ticks);
          }
          voiceModelPressed = voiceModel;
          break;
        case MouseEvent.BUTTON2: { // middle: no action
          // Entry<Integer, Torrent> myEntry = myVoiceModel.myVoice.getEntryOver(mouse_ticks);
          // if (myEntry == null)
          // getFirstVoiceModel().cursor_ticks = mouse_ticks;
          // myJComponent.repaint(); // this repaints cursor pos is in header row?!
          break;
        }
        case MouseEvent.BUTTON3: // right: delete note
          // myVoiceModel.removeNote(mouse_ticks);
          break;
        }
      } else {
        System.out.println("no voice identified");
      }
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    // System.out.println("lazyClicked");
    if (scoreModel.canEditTorrents() && notePressed == null) {
      // System.out.println("myNotePressed " + myNotePressed);
      Optional<ShapeObject> optional = getShapeAt(mouseEvent.getPoint(), EnumSet.of( //
          ShapeType.ORNAMENT, ShapeType.DYNAMICS, ShapeType.LYRIC, //
          ShapeType.TONE_NOT_IMPLIED, ShapeType.NOTE));
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        final int ticks = shapeObject.scoreEntry.ticks();
        final int voice = shapeObject.scoreEntry.voice();
        VoiceModel voiceModel = getVoiceModelForIndex(voice);
        switch (shapeObject.shapeType) {
        case ORNAMENT:
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON1:
            // myVoiceModel.installOrnament(ticks); // overwrite existing ornament with selected ornament
            OrnamentMenu ornamentMenu = new OrnamentMenu() {
              @Override
              public void action(Ornament ornament) {
                voiceModel.installOrnament(ticks, ornament);
              }
            };
            ornamentMenu.showRight(jComponent, shapeObject.shape.getBounds(), voiceModel.getOrnamentSelected());
            break;
          case MouseEvent.BUTTON2:
            scoreModel.searchThread(new OrnamentMatcher(EnumSet.of((Ornament) shapeObject.object)));
            break;
          case MouseEvent.BUTTON3:
            voiceModel.removeOrnament(ticks);
            break;
          }
          break;
        case DYNAMICS:
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON1:
            // myVoiceModel.installDynamics(ticks);
            DynamicMenu dynamicsMenu = new DynamicMenu() {
              @Override
              public void action(Dynamic dynamics) {
                voiceModel.installDynamics(ticks, dynamics);
              }
            };
            dynamicsMenu.showRight(jComponent, shapeObject.shape.getBounds(), voiceModel.getDynamicsSelected());
            break;
          case MouseEvent.BUTTON3:
            voiceModel.removeDynamics(ticks);
            break;
          }
          break;
        case LYRIC:
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON1:
            scoreModel.setNoteEditor(NoteEditor.LYRICS);
            scoreModel.frameGroup.stringInputs.get(voice).setQueryAt(ticks);
            break;
          case MouseEvent.BUTTON2:
            TextMatcher.userQuery(scoreModel, mouseEvent.getLocationOnScreen());
            break;
          case MouseEvent.BUTTON3:
            scoreModel.myScore.voices.get(voice).lyric.remove(ticks);
            jComponent.repaint();
            break;
          }
          break;
        case NOTE:
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON1:
            switch (scoreModel.displayConfiguration.noteEditor) {
            case ORNAMENT:
              voiceModel.installOrnament(ticks);
              scoreModel.audioModel.ensureSelected(ticks, ticks + ((Note) shapeObject.object).ticks());
              break;
            case DYNAMICS:
              voiceModel.installDynamics(ticks);
              scoreModel.audioModel.ensureSelected(ticks, ticks + ((Note) shapeObject.object).ticks());
              break;
            case LYRICS:
              scoreModel.frameGroup.stringInputs.get(voice).setQueryAt(ticks);
              scoreModel.audioModel.ensureSelected(ticks, ticks + ((Note) shapeObject.object).ticks());
              break;
            default:
              break;
            }
            break;
          case MouseEvent.BUTTON3:
            voiceModel.removeOrnament(ticks);
            voiceModel.removeNote(ticks);
            break;
          }
          break;
        case TONE_NOT_IMPLIED:
          switch (mouseEvent.getButton()) {
          case MouseEvent.BUTTON1:
            Note note = (Note) shapeObject.object;
            // scoreModel.heptaModel.installTone(ticks, note.tone());
            // System.out.println();
            break;
          }
          break;
        default:
          break;
        }
      } else {
        switch (mouseEvent.getButton()) {
        case MouseEvent.BUTTON2:
          // redundant code and functionality, see HooksHeaderRow
          final int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
          Torrent torrent = ScoreClipboard.global.pasteTorrent();
          if (torrent != null) {
            boolean myBoolean = voiceModelList.get(0).installTorrent(mouse_ticks, torrent);
            if (!myBoolean)
              scoreModel.displayConfiguration.flashString("does not fit");
          }
          break;
        }
      }
    }
    // {
    // final int mouse_ticks = getTicksFromPoint(myMouseEvent.getPoint());
    // System.out.println("here");
    // int voice = getVoiceFromPointY(myMouseEvent).getIndex();
    // PitchRange myPitchRange = myScoreModel.mySnapshot.myScoreArray.forVoice(voice, mouse_ticks);
    // System.out.println("voice " + voice);
    // System.out.println(myPitchRange.toFriendlyString());
    // }
  }

  private Note super_getNoteHint(int mouse_ticks, int mouse_ivory, int ticks) {
    Ivory ivory = Ivory.from(mouse_ivory);
    return new Note(scoreModel.myScore.keySignature.diatonicScale().getToneFromIvory(ivory), lastTicks);
  }

  private Note getNoteHint(int mouse_ticks, int mouse_ivory, int ticks) {
    Note note = getChordNote(mouse_ticks, mouse_ivory, ticks);
    return note == null ? super_getNoteHint(mouse_ticks, mouse_ivory, ticks) : note;
  }

  private Note getChordNote(int mouse_ticks, int mouse_ivory, int ticks) {
    Score score = scoreModel.myScore;
    if (score.triad.containsKey(mouse_ticks)) {
      Triad triad = score.triad.get(mouse_ticks);
      for (Natur natur : triad.set()) {
        Note note = new Note(score.keySignature.dodecatonicScale().getTone(natur.ordinal()), ticks);
        final int delta = mouse_ivory - note.tone().ivory().ivory();
        if (delta % 7 == 0) {
          note.setTone(note.tone().transposeByOctaves(delta / 7));
          return note;
        }
      }
    }
    return null;
  }

  @Override
  public void lazyDragged(MouseEvent mouseEvent) {
    if (scoreModel.canEditTorrents()) {
      int mouse_ticks = getTicksFromPoint(mouseEvent.getPoint());
      if (notePressed != null) { // change ticks of new note
        int beg = getTicksFromPoint(mousePressed);
        boolean myBoolean = true;
        for (int c0 = beg + 1; c0 <= mouse_ticks; ++c0) {
          Note note = voiceModelPressed.voice.getNote(c0, false);
          myBoolean &= note == null || note == notePressed;
        }
        if (myBoolean) {
          int ticks = Math.max(0, mouse_ticks - beg) + 1;
          if (notePressed.ticks() != ticks) {
            voiceModelPressed.cursor_ticks = mouse_ticks + 1;
            notePressed.setTicks(ticks);
            lastTicks = ticks;
            // myVoiceModelPressed.fireChange(beg, beg + myNotePressed.ticks);
            scoreModel.requestTickedRepaint();
          }
        }
      }
      if (torrentDrag != null) { // change location of instance
        boolean flag_change = false;
        flag_change |= torrentDrag.handleEvent(mouse_ticks, voiceModelPressed.voice);
        {
          int mouse_shift = (mousePressed.y - mouseEvent.getY()) / (5 * ivory_unit);
          if (mouse_shift != 0 && //
              voiceModelPressed.canTranspose(torrentDrag.torrent.list, mouse_shift * 12)) {
            mousePressed.y -= mouse_shift * (5 * ivory_unit);
            torrentDrag.torrent.transposeByOctave(mouse_shift);
            flag_change |= true;
          }
        }
        if (flag_change)
          scoreModel.requestTickedRepaint();
      }
    }
  }

  @Override
  public void mouseReleased(MouseEvent mouseEvent) {
    // System.out.println("mouseReleased");
    // int mouse_ticks = getTicksFromPoint(myMouseEvent.getPoint());
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      if (notePressed != null) {
        SimpleChannelMap simpleChannelMap = new SimpleChannelMap(scoreModel.myScore.voices);
        new MidiLive(TpfLocal.INSTANCE.getMidiPut()).play(Relation.kill(notePressed.tone().pitch()), //
            scoreModel.audioModel.getNormalVelocity(), //
            simpleChannelMap.channel(voiceModelPressed.voice.midiInstrument));
        // ---
        int beg = getTicksFromPoint(mousePressed);
        int end = beg + notePressed.ticks();
        voiceModelPressed.cursor_ticks = end;
        // ---
        scoreModel.audioModel.ensureSelected(beg, end);
        scoreModel.fireChange(beg, end); // previously used to pass mouse_ticks
        // ---
        notePressed = null;
        // myJComponent.repaint();
      }
      if (torrentDrag != null) {
        IntRange intRange = torrentDrag.getIntRangeCover();
        torrentDrag = null;
        // ---
        scoreModel.fireChange(intRange.min(), intRange.max());
      }
      // if (myVoiceModelPressed != null) // previously myScoreModel.canEditTorrents()
      // myVoiceModelPressed.fireChange(null, null, true); // previously used to pass mouse_ticks
      voiceModelPressed = null;
      break;
    }
  }

  @Override
  public void mouseWheelMoved_Ctrl(MouseWheelEvent mouseWheelEvent, int wheelRotation) {
    if (scoreModel.canEditTorrents()) {
      Optional<ShapeObject> optional = getShapeAt(mouseWheelEvent.getPoint(), //
          EnumSet.of(ShapeType.NOTE, ShapeType.NOTE_SINGLE));
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        int ticks = shapeObject.scoreEntry.ticks();
        int voice = shapeObject.scoreEntry.voice();
        VoiceModel voiceModel = getVoiceModelForIndex(voice);
        Note note = (Note) shapeObject.object;
        Entry<Integer, Torrent> entry = voiceModel.voice.navigableMap.lowerEntry(ticks + 1);
        int end = entry.getKey() + entry.getValue().ticks();
        if (wheelRotation == 1) {
          if (1 < note.ticks()) {
            note.setTicks(note.ticks() - 1);
            scoreModel.fireChange(ticks, end);
          }
        } else // wheelRotation == -1
        if (0 < voiceModel.voice.freeAt(end)) {
          note.setTicks(note.ticks() + 1);
          scoreModel.fireChange(ticks, end + 1);
        }
      }
    }
  }

  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    if (scoreModel.canEditTorrents()) {
      Optional<ShapeObject> optional = getShapeAt(mouseWheelEvent.getPoint(), //
          EnumSet.of(ShapeType.ORNAMENT, ShapeType.DYNAMICS, ShapeType.NOTE, ShapeType.NOTE_SINGLE));
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        int ticks = shapeObject.scoreEntry.ticks();
        int voice = shapeObject.scoreEntry.voice();
        VoiceModel voiceModel = getVoiceModelForIndex(voice);
        switch (shapeObject.shapeType) {
        case ORNAMENT:
          scoreModel.setNoteEditor(NoteEditor.ORNAMENT);
          voiceModel.rotateOrnament(ticks, wheelRotation);
          break;
        case DYNAMICS:
          scoreModel.setNoteEditor(NoteEditor.DYNAMICS);
          voiceModel.rotateDynamics(ticks, -wheelRotation);
          break;
        case NOTE:
        case NOTE_SINGLE:
          voiceModel.increment(ticks, (Note) shapeObject.object, -wheelRotation, false);
          break;
        default:
          break;
        }
      }
    }
  }

  @Override
  public void mouseWheelMovedShift(MouseWheelEvent mouseWheelEvent, int wheelRotation) {
    // code is redundant to mouseWheelMovedPlain: true and false are only difference
    if (scoreModel.canEditTorrents()) {
      Optional<ShapeObject> optional = getShapeAt(mouseWheelEvent.getPoint(), //
          EnumSet.of(ShapeType.NOTE, ShapeType.NOTE_SINGLE));
      if (optional.isPresent()) {
        ShapeObject shapeObject = optional.orElseThrow();
        int ticks = shapeObject.scoreEntry.ticks();
        int voice = shapeObject.scoreEntry.voice();
        VoiceModel voiceModel = getVoiceModelForIndex(voice);
        voiceModel.increment(ticks, (Note) shapeObject.object, -wheelRotation, true);
      }
    }
  }
}
