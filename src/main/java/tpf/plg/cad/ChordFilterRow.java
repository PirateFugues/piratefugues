// code by jph
package tpf.plg.cad;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import javax.swing.ImageIcon;
import javax.swing.JButton;

import sys.col.Colors;
import sys.gui.ComponentFactory;
import sys.gui.MouseUtil;
import tpf.HcSvntDracones;
import tpf.eng.Chord;
import tpf.eng.Figure;
import tpf.eng.FiguredBass;
import tpf.eng.FiguredTones;
import tpf.eng.Natur;
import tpf.eng.Note;
import tpf.eng.Triad;
import tpf.eng.hrm.ChordCoverage;
import tpf.eng.hrm.CoverageBundle;
import tpf.eng.hrm.Theory;
import tpf.eng.mod.AudioConfiguration;
import tpf.eng.mus.Joint;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreJoint;
import tpf.eng.mus.ScoreJoint1;
import tpf.eng.mus.Voice;
import tpf.mid.cho.ChordScoreEmit;
import tpf.plg.ConditionPlugin;
import tpf.plg.Plugin;
import tpf.prj.bas.Condition;
import tpf.syn.Torrent;

/** gui to define chords */
public class ChordFilterRow extends ChordRow {
  static final ImageIcon iconPlay = ComponentFactory.getIcon("icon.pls.png");

  public ChordFilterRow() {
    super(2);
    // ---
    {
      JButton jButton = createSmallButton(iconPlay, "play chords");
      jButton.addActionListener(actionEvent -> //
      scoreModel.audioModel.togglePlay(new AudioConfiguration( //
          new LinkedList<>(), true, false, scoreModel.audioModel.metronome))); // override myScoreModel.myAudioModel.accompany
      jPanel.add("East", jButton);
    }
  }

  @Override
  protected CoverageBundle getCoverageBundle() {
    return CoverageBundle.fromChords(scoreModel.myScore.triad);
  }

  @Override
  protected void enterPaint(Graphics2D graphics) {
    if (abstractPlugin instanceof ConditionPlugin) {
      boolean myBoolean = ((ConditionPlugin) abstractPlugin).getConditionBuilder().conditionSet.contains(Condition.Instance);
      if (myBoolean) {
        graphics.setColor(Colors.withAlpha(Colors.gold, 64)); // temporary, concept only
        graphics.fill(abstractPlugin.jViewport.getViewRect());
      }
    }
  }

  @Override
  protected void finishPaint(Graphics2D graphics) {
    drawSeparatorLine(graphics);
  }

  private int buttonPressed = 0; // stored for drag

  /** invoked through press and drag adds or removes {@link Triad}s from score if necessary, component is repainted */
  private void handleEvent(int button, int ticks) {
    boolean myBoolean = false;
    switch (button) {
    case MouseEvent.BUTTON1: // add
      Triad triad = scoreModel.cadenceModel.getSelectedTriad();
      Triad value = scoreModel.myScore.triad.put(ticks, triad); // may return null
      myBoolean = !triad.equals(value);
      break;
    case MouseEvent.BUTTON3: // remove
      myBoolean |= scoreModel.myScore.triad.remove(ticks) != null;
      break;
    }
    if (myBoolean)
      scoreModel.fireChange(ticks, ticks + 1);
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    super.mousePressed(mouseEvent);
    // ---
    Point point = mouseEvent.getPoint();
    int ticks = getTicksFromPoint(point);
    buttonPressed = mouseEvent.getButton();
    switch (buttonPressed) {
    case MouseEvent.BUTTON1: { // make chord audible
      Triad triad = scoreModel.cadenceModel.getSelectedTriad();
      Score score = ChordScoreEmit.singleChord(scoreModel.myScore, triad.set, //
          HcSvntDracones.getVirtualStudio().createChordScore(), //
          scoreModel.audioModel.getChordVelocity() //
      );
      int defaultChannel = HcSvntDracones.getVirtualStudio().getDefaultChannel();
      for (Voice voice : score.voices) {
        Torrent torrent = voice.navigableMap.get(0);
        scoreModel.playbackModel.playLive(torrent.first().getTone().pitch, torrent.attributes.velocity, defaultChannel);
      }
      break;
    }
    case MouseEvent.BUTTON2: {
      ChordCoverage chordCoverage = getChordCoverageAt(point);
      if (chordCoverage == null) {
        if (MouseUtil.withCtrl(mouseEvent)) {
          // calculate available cadences
          Entry<Integer, Triad> myLo = scoreModel.myScore.triad.lowerEntry(ticks);
          Entry<Integer, Triad> myHi = scoreModel.myScore.triad.higherEntry(ticks);
          if (myLo != null || myHi != null) {
            scoreModel.cadenceModel.setBegEnd( //
                myLo == null ? null : myLo.getValue(), //
                myHi == null ? null : myHi.getValue());
            scoreModel.frameGroup.ensureVisible(Plugin.Cadence);
          }
        } else {
          // calculate available chords
          ScoreJoint scoreJoint = new ScoreJoint1(scoreModel.myScore.voices, 0, 0);
          Entry<Integer, Joint> entry = scoreJoint.navigableMap.lowerEntry(ticks + 1);
          if (entry != null) {
            Set<Natur> set = Natur.fromPitch(entry.getValue().pitchPostUnsortedList()).collect(Collectors.toSet());
            {
              Score score = scoreModel.myScore;
              for (Voice voice : score.voices)
                if (voice.fbass.containsKey(ticks)) {
                  FiguredBass figuredBass = voice.fbass.get(ticks);
                  Note note = voice.getNote(ticks, false);
                  if (note != null) {
                    FiguredTones figuredTones = new FiguredTones(score.keySignature, note.getTone());
                    for (Figure figure : figuredBass.figures())
                      set.add(Natur.fromPitch(figuredTones.getTone(figure).pitch));
                    // System.out.println(mySet);
                  }
                }
            }
            Set<Triad> collection = new HashSet<>();
            if (!scoreModel.cadenceModel.extendedSuggestions)
              for (Chord chord : Theory.uniform.getMusthave(set))
                collection.add(chord.triad);
            // ---
            if (collection.isEmpty() || scoreModel.cadenceModel.extendedSuggestions)
              for (Chord chord : Theory.uniform.getCovering(set))
                collection.add(chord.triad);
            // ---
            if (collection.isEmpty()) {
              scoreModel.displayConfiguration.flashString("empty");
              collection.addAll(Triad.all());
            }
            scoreModel.cadenceModel.setSelectionUnsorted(collection);
            scoreModel.frameGroup.ensureVisible(Plugin.Cadence);
          }
        }
      }
      // else is handled in ChordRow, super function
      break;
    }
    }
    handleEvent(buttonPressed, ticks);
  }

  @Override
  public void lazyDragged(MouseEvent mouseEvent) {
    handleEvent(buttonPressed, getTicksFromPoint(mouseEvent.getPoint()));
  }

  @Override
  public void mouseReleased(MouseEvent mouseEvent) {
    scoreModel.playbackModel.restoreSilence();
  }

  @Override
  public void mouseWheelMoved_Plain(MouseWheelEvent mouseWheelEvent, int mouse_ticks, int wheelRotation) {
    scoreModel.cadenceModel.incrementSelection(wheelRotation);
    scoreModel.frameGroup.ensureVisible(Plugin.Cadence);
  }

  @Override
  protected Collection<Entry<Integer, Integer>> empasize(Chord chord, int ticks, int end) {
    // could be used for something else !?
    return new LinkedList<>();
  }
}
