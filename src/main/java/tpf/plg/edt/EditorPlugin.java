// code by jph
package tpf.plg.edt;

import java.awt.Dimension;
import java.io.IOException;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;

import javax.swing.JButton;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;

import sys.gui.ComponentFactory;
import sys.gui.SpinnerLabel;
import sys.mat.IntRange;
import tpf.HcSvntDracones;
import tpf.dat.Exports;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.enc.ExportParam;
import tpf.eng.Note;
import tpf.eng.mod.ScoreClipboard;
import tpf.eng.mod.TagModel;
import tpf.eng.mod.VoiceModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.ScoreOps;
import tpf.eng.mus.Voice;
import tpf.eng.sca.ChromaticScale;
import tpf.eng.sca.DiatonicScale;
import tpf.gui.MeasureCounter;
import tpf.gui.TicksRange;
import tpf.gui.dat.CreateDialog;
import tpf.gui.row.TextRow;
import tpf.plg.ScorePlugin;
import tpf.prj.bas.Conditioner;
import tpf.syn.ten.TensionInlay;
import tpf.syn.ten.TensionMatcher;
import tpf.syn.ten.TensionRegion;
import tpf.utl.Duplicates;
import tpf.utl.Rhythm;

public class EditorPlugin extends ScorePlugin {
  boolean pdf_fused = false;

  @Override
  public void design(JToolBar jToolBar) {
    // {
    // JButton myJButton = new JButton("asdf");
    // myJButton.addActionListener(a -> {
    // HeptaMenu myHeptaMenu = new HeptaMenu(Hepta.fromType(3), KeySignature.C) {
    // @Override
    // public void selectedAction(Hepta myHepta) {
    // System.out.println("selected: " + myHepta.toString());
    // }
    // };
    // myHeptaMenu.south(myJButton);
    // });
    // myJToolBar.add(myJButton);
    // }
    // {
    // SpinnerLabel<FlattenPolicy> mySpinnerLabel = new SpinnerLabel<FlattenPolicy>() {
    // @Override
    // public void spinnerAction(FlattenPolicy myFlattenPolicy) {
    // myScoreModel.myFlattenPolicy = myFlattenPolicy;
    // }
    // };
    // List<FlattenPolicy> myList = Arrays.asList(FlattenPolicy.values());
    // Collections.reverse(myList);
    // mySpinnerLabel.setList(myList);
    // mySpinnerLabel.setValueSafe(myScoreModel.myFlattenPolicy);
    // mySpinnerLabel.addToComponent(myJToolBar, new Dimension(50, 28), "flatten policy");
    // }
    // ---
    appendNoteEditorSpinner();
    jToolBar.addSeparator();
    // ---
    {
      JToggleButton jToggleButton = ComponentFactory.getJToggleButton("icon.bra.png", "show tangens extensions"); // icon.tre.gif
      jToggleButton.setSelected(scoreModel.displayConfiguration.extension);
      jToggleButton.addActionListener(myActionEvent -> {
        scoreModel.displayConfiguration.extension = jToggleButton.isSelected();
        scoreModel.requestTickedRepaint();
      });
      jToolBar.add(jToggleButton);
    }
    // {
    // JToggleButton myJToggleButton = ComponentFactory.getJToggleButton("icon.xmb.gif", "show
    // Voice1Div statistics");
    // myJToggleButton.setSelected(myScoreModel.myDisplayConfiguration.voice1Div);
    // myJToggleButton.addActionListener(myActionEvent -> {
    // myScoreModel.myDisplayConfiguration.voice1Div = myJToggleButton.isSelected();
    // myScoreModel.requestTickedRepaint();
    // });
    // myJToolBar.add(myJToggleButton);
    // }
    // ---
    {
      SpinnerLabel<BundleInfo> spinnerLabel = new SpinnerLabel<>(myBundleInfo -> {
        scoreModel.displayConfiguration.bundleInfo = myBundleInfo;
        scoreModel.requestTickedRepaint();
      });
      spinnerLabel.setArray(BundleInfo.values());
      spinnerLabel.setValueSafe(scoreModel.displayConfiguration.bundleInfo);
      spinnerLabel.setMenuHover(true);
      spinnerLabel.addToComponentReduced(jToolBar, new Dimension(16 * 5, 28), "show what in voice header row");
    }
    jToolBar.addSeparator();
    {
      if (scoreModel instanceof TagModel) {
        TagModel tagModel = (TagModel) scoreModel;
        {
          JButton jButton = ComponentFactory.getJButton("icon.sty.png", "configure export parameters");
          jButton.addActionListener(myActionEvent -> {
            Set<ExportParam> set = ExportParam.getRelevant(tagModel.myScore, EnumSet.allOf(ExportParam.class));
            Exports.showExportOptionsDialog(set, tagModel);
          });
          jToolBar.add(jButton);
        }
        {
          LilypondSaveSubscriber lilypondPreview = new LilypondSaveSubscriber(tagModel);
          lilypondPreview.addToComponentReduced(jToolBar);
        }
        jToolBar.addSeparator();
      }
    }
  }

  @Override
  public void designRows() {
    addStandardRows(null);
    // ---
    for (VoiceModel voiceModel : scoreModel.voiceModelList) {
      addAbstractRow(new EditorHeaderRow(voiceModel, this));
      addAbstractRow(new EditorRow(voiceModel));
    }
    {
      final int index = scoreModel.voiceModelList.size() - 1;
      addAbstractRow(new FiguredBassRow(scoreModel.voiceModelList.get(index)));
    }
    addAbstractRow(new TextRow(scoreModel));
    // ---
    registerAudioSubscriber();
  }

  @Override
  public void completePopupMenu(JPopupMenu jPopupMenu, final int beg, final int end) {
    int measure = scoreModel.myScore.measure();
    MeasureCounter myMeasureCounter = scoreModel.getMeasureCounter();
    final TicksRange ticksRange = new TicksRange(beg, end);
    // myJPopupMenu.add(new JLabel("ticks range "+myMeasureCounter.textInterval(beg, end)));
    {
      JMenuItem jMenuItem = new JMenuItem("insert canvas " + myMeasureCounter.textInterval(ticksRange), ComponentFactory.getIcon("icon.ins.png"));
      jMenuItem.addActionListener(myActionEvent -> {
        scoreModel.insertBlank(beg, end);
        revalidate();
      });
      jMenuItem.setEnabled(beg < scoreModel.myScore.ticks());
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    // ---
    {
      JMenuItem jMenuItem = new JMenuItem("cut " + myMeasureCounter.textInterval(ticksRange), ComponentFactory.getIcon("icon.cut.png"));
      jMenuItem.addActionListener(myActionEvent -> {
        scoreModel.cut(beg, end);
        revalidate();
      });
      jMenuItem.setEnabled(end <= scoreModel.snapshot.scoreArray.ticks());
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("copy " + myMeasureCounter.textInterval(ticksRange), ComponentFactory.getIcon("icon.cpy.png"));
      jMenuItem.addActionListener(myActionEvent -> scoreModel.copy(beg, end));
      jMenuItem.setEnabled(end <= scoreModel.snapshot.scoreArray.ticks());
      jPopupMenu.add(jMenuItem);
    }
    // ---
    {
      JMenuItem myJMenuItem = new JMenuItem("paste at " + myMeasureCounter.textLocation(beg), ComponentFactory.getIcon("icon.pst.gif"));
      myJMenuItem.addActionListener(myActionEvent -> {
        scoreModel.paste(beg);
        revalidate();
      });
      myJMenuItem.setEnabled(ScoreClipboard.global.hasContent(scoreModel.myScore.voices()));
      jPopupMenu.add(myJMenuItem);
    }
    jPopupMenu.addSeparator();
    // ---
    {
      JMenu jMenu = new JMenu("remove notes " + myMeasureCounter.textInterval(ticksRange));
      jMenu.setIcon(ComponentFactory.ICON_TRASH);
      for (int voice : new IntRange(scoreModel.myScore.voices())) {
        Voice myVoice = scoreModel.myScore.voices.get(voice);
        JMenuItem jMenuItem = new JMenuItem("voice " + voice);
        jMenuItem.setEnabled(!scoreModel.myScore.voices.get(voice).isEmpty(ticksRange));
        jMenuItem.addActionListener(myActionEvent -> { //
          ShredsFlatten.shred(myVoice);
          new LinkedList<>(myVoice.navigableMap.subMap(beg, end).keySet()) //
              .forEach(myVoice.navigableMap::remove);
          // ---
          new LinkedList<>(myVoice.shake.subMap(beg, end).keySet()) //
              .forEach(myVoice.shake::remove);
          new LinkedList<>(myVoice.press.subMap(beg, end).keySet()) //
              .forEach(myVoice.press::remove);
          new LinkedList<>(myVoice.lyric.subMap(beg, end).keySet()) //
              .forEach(myVoice.lyric::remove);
          new LinkedList<>(myVoice.motif.subMap(beg, end).keySet()) //
              .forEach(myVoice.motif::remove);
          scoreModel.fireChange(beg, end);
        });
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    {
      JMenu jMenu = new JMenu("remove duplicate notes " + myMeasureCounter.textInterval(ticksRange));
      jMenu.setIcon(ComponentFactory.ICON_TRASH);
      for (int voice : new IntRange(scoreModel.myScore.voices())) {
        JMenuItem jMenuItem = new JMenuItem("voice " + voice);
        jMenuItem.setEnabled(!scoreModel.myScore.voices.get(voice).isEmpty(ticksRange));
        jMenuItem.addActionListener(myActionEvent -> {
          Duplicates.removeDuplicateNotes(scoreModel.myScore, voice, ticksRange);
          scoreModel.fireChange(beg, end);
        });
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    {
      JMenu jMenu = new JMenu("remove dynamics " + myMeasureCounter.textInterval(ticksRange));
      jMenu.setIcon(ComponentFactory.ICON_TRASH);
      boolean any = false;
      for (int voice : new IntRange(scoreModel.myScore.voices())) {
        Voice myVoice = scoreModel.myScore.voices.get(voice);
        JMenuItem jMenuItem = new JMenuItem("voice " + voice);
        boolean isEnabled = !ticksRange.capMap(myVoice.press).isEmpty();
        any |= isEnabled;
        jMenuItem.setEnabled(isEnabled);
        jMenuItem.addActionListener(actionEvent -> {
          ticksRange.capMap(myVoice.press).clear();
          scoreModel.requestTickedRepaint();
        });
        jMenu.add(jMenuItem);
      }
      jMenu.addSeparator();
      {
        JMenuItem myJMenuItem = new JMenuItem("all voices");
        myJMenuItem.setEnabled(any);
        myJMenuItem.addActionListener(actionEvent -> {
          scoreModel.myScore.voices.forEach(myVoice -> ticksRange.capMap(myVoice.press).clear());
          scoreModel.requestTickedRepaint();
        });
        jMenu.add(myJMenuItem);
      }
      jMenu.setEnabled(any);
      jPopupMenu.add(jMenu);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("remove text " + myMeasureCounter.textInterval(ticksRange), //
          ComponentFactory.ICON_TRASH);
      jMenuItem.addActionListener(actionEvent -> {
        ticksRange.capMap(scoreModel.myScore.text).clear();
        scoreModel.notifyTextSubscribers();
      });
      jMenuItem.setEnabled(!ticksRange.capMap(scoreModel.myScore.text).isEmpty());
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      // TODO what is all this about again !?
      JMenuItem jMenuItem = new JMenuItem("find tensions musthave " + myMeasureCounter.textInterval(ticksRange), ComponentFactory.getIcon("icon.cnr.png"));
      jMenuItem.setEnabled(false);
      jMenuItem.addActionListener(actionEvent -> {
        TensionRegion myTensionRegion = new TensionRegion(scoreModel.myScore, beg, end, true);
        TensionInlay myTensionInlay = myTensionRegion.getInlay(Conditioner.getInstance().tensionBundle);
        scoreModel.tensionModel.installTension(myTensionInlay);
      });
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("find tensions covering " + myMeasureCounter.textInterval(ticksRange), ComponentFactory.getIcon("icon.cnr.png"));
      jMenuItem.setEnabled(false);
      jMenuItem.addActionListener(actionEvent -> {
        TensionRegion myTensionRegion = new TensionRegion(scoreModel.myScore, beg, end, false);
        TensionInlay myTensionInlay = myTensionRegion.getInlay(Conditioner.getInstance().tensionBundle);
        scoreModel.tensionModel.installTension(myTensionInlay);
      });
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("dialog tensions covering " + myMeasureCounter.textInterval(ticksRange), ComponentFactory.getIcon("icon.cnr.png"));
      jMenuItem.setEnabled(false);
      jMenuItem.addActionListener(actionEvent -> {
        TensionRegion myTensionRegion = new TensionRegion(scoreModel.myScore, beg, end, false);
        scoreModel.searchThread(new TensionMatcher(myTensionRegion));
      });
      jPopupMenu.add(jMenuItem);
    }
    // ---
    jPopupMenu.addSeparator();
    {
      JMenu jMenu = new JMenu("project " + myMeasureCounter.textInterval(ticksRange));
      jMenu.setIcon(ComponentFactory.getIcon("icon.neu.png"));
      {
        ChromaticScale chromaticScale = scoreModel.myScore.keySignature.chromaticScale();
        JMenuItem jMenuItem = new JMenuItem("to chromatic scale " + chromaticScale.map.values());
        jMenuItem.addActionListener(actionEvent -> applyNoteMap(myNote -> chromaticScale.projectNote(myNote), beg, end));
        jMenu.add(jMenuItem);
      }
      {
        DiatonicScale diatonicScale = scoreModel.myScore.keySignature.diatonicScale();
        JMenuItem jMenuItem = new JMenuItem("to diatonic scale " + diatonicScale.map.values());
        jMenuItem.addActionListener(actionEvent -> applyNoteMap(myNote -> diatonicScale.projectNote(myNote), beg, end));
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    // ---
    // {
    // JMenuItem myJMenuItem = new JMenuItem("check momentum " + myMeasureCounter.textInterval(beg,
    // end), ComponentFactory.getIcon("icon.ara.png"));
    // myJMenuItem.addActionListener(myActionEvent -> {
    // ScoreArray myScoreArray = myScoreModel.mySnapshot.myScoreArray.extract(beg, end);
    // NavigableMap<Integer, Triad> myNavigableMap = new
    // ChordLookup(Theory.uniform).getTriadMap(myScoreArray, false);
    // TriadFormat myTriadFormat = new ChromaticFormat(myScoreModel.myScore.myKeySignature, new
    // ChromaticAscii());
    // for (Entry<Integer, Triad> myEntry : myNavigableMap.entrySet())
    // System.out.println(myEntry.getKey() + " " + myTriadFormat.format(myEntry.getValue()));
    // });
    // myJPopupMenu.add(myJMenuItem);
    // }
    {
      JMenuItem jMenuItem = new JMenuItem("manual update " + myMeasureCounter.textInterval(ticksRange), ComponentFactory.getIcon("icon.ara.png"));
      jMenuItem.addActionListener(myActionEvent -> scoreModel.fireChange(beg, end));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    // ---
    final int beg_floor = (beg / measure) * measure;
    {
      {
        JMenuItem jMenuItem = new JMenuItem("relax rythm " + myMeasureCounter.textInterval(ticksRange.withMin(beg_floor)), //
            ComponentFactory.getIcon("icon.gob.png"));
        jMenuItem.addActionListener(myActionEvent -> {
          // ??? what does relax do actually
          int myInt = Rhythm.relax(scoreModel.myScore, beg_floor, end);
          if (0 < myInt) {
            // Factorization.factor(myScoreModel.myScore);
            scoreModel.fireChange(beg, end);
          }
        });
        jPopupMenu.add(jMenuItem);
      }
      // ---
      jPopupMenu.addSeparator();
    }
    if (scoreModel instanceof TagModel) {
      TagModel tagModel = (TagModel) scoreModel;
      final String myTitle = String.format("%s_%03d_%03d", //
          tagModel.sourceTag.title, //
          myMeasureCounter.measureOf(beg), //
          myMeasureCounter.measureOf(end));
      {
        JMenuItem jMenuItem = new JMenuItem("clone into new score " + myMeasureCounter.textInterval(ticksRange), //
            ComponentFactory.getIcon("icon.lid.gif"));
        jMenuItem.addActionListener(myActionEvent -> {
          Score score = ScoreOps.clonePart(scoreModel.myScore, beg, end);
          CreateDialog createDialog = new CreateDialog("Save part as ...");
          createDialog.setTitle(myTitle, true);
          createDialog.setVoices(score.voices(), false);
          if (createDialog.showBlocking()) {
            Tag tag = createDialog.touchScore(score);
            try {
              HcSvntDracones.addFrames(tag);
            } catch (IOException e) {
              // TODO Auto-generated catch block
              e.printStackTrace();
            }
          }
        });
        jPopupMenu.add(jMenuItem);
      }
      // ---
      {
        JMenuItem jMenuItem = new JMenuItem("midi exports " + myMeasureCounter.textInterval(ticksRange), Encoding.MIDI.imageIcon);
        jMenuItem.addActionListener(myActionEvent -> Exports.midis(scoreModel, tagModel.sourceTag.title, myTitle));
        jPopupMenu.add(jMenuItem);
      }
    }
  }

  // TODO not efficiently implemented: could copy tone and ticks instead
  private void applyNoteMap(Function<Note, Note> function, int beg, int end) {
    for (Voice myVoice : scoreModel.myScore.voices)
      for (Entry<Integer, Note> myEntry : myVoice.getNoteMapAbsolute().subMap(beg, end).entrySet())
        myVoice.setNote(myEntry.getKey(), function.apply(myEntry.getValue()));
    scoreModel.fireChange(beg, end);
  }

  @Override
  public final int getJComponentWidth() {
    return (scoreModel.myScore.measures() + scoreModel.displayConfiguration.blank) * scoreModel.myScore.measure() * getTicks_unit();
  }
}
