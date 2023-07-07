// code by jph
package tpf.plg;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;

import javax.swing.ImageIcon;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JToolBar;

import eng.Clef;
import eng.Voice;
import eng.enc.utl.ChordCoverage;
import eng.enc.utl.CoverageBundle;
import mid.MidiInstrument;
import sys.mat.IntRange;
import tpf.eng.mod.ScoreClipboard;
import tpf.eng.mod.VoiceModel;
import tpf.gui.ComponentFactory;
import tpf.gui.MeasureCounter;
import tpf.gui.row.FilterTowerRow;
import tpf.gui.row.StackHeaderRow;
import tpf.gui.row.TowerBuilderRow;
import tpf.syn.bld.StackBuilder;

public final class TowerPlugin extends StackPlugin {
  public static final ImageIcon icon_view = ComponentFactory.getIcon("icon.eye.png");

  @Override
  public StackBuilder getStackBuilder() {
    return scoreModel.towerBuilder;
  }

  private void add(Collection<VoiceModel> collection) {
    addAbstractRow(new FilterTowerRow(collection, getStackBuilder()));
  }

  @Override
  public void designDetails(JToolBar jToolBar) {
    MidiInstrument prev_channel = null;
    Clef prev_clef = null;
    Collection<VoiceModel> collection = new LinkedList<>();
    for (VoiceModel voiceModel : scoreModel.voiceModelList) {
      Voice voice = voiceModel.voice;
      if (!voice.midiInstrument.equals(prev_channel) || !voice.clef.equals(prev_clef)) {
        if (!collection.isEmpty()) {
          add(collection);
          collection = new LinkedList<>();
        }
        prev_channel = voice.midiInstrument;
        prev_clef = voice.clef;
      }
      addAbstractRow(new StackHeaderRow(voiceModel, getStackBuilder()));
      collection.add(voiceModel);
    }
    if (!collection.isEmpty())
      add(collection);
    // ---
    addAbstractRow(new TowerBuilderRow(scoreModel.towerBuilder));
  }

  @Override
  public void completePopupMenu(JPopupMenu jPopupMenu, final int beg, final int end) {
    final MeasureCounter measureCounter = scoreModel.getMeasureCounter();
    IntRange ticksRange = new IntRange(beg, end);
    // {
    // JMenuItem myJMenuItem = new JMenuItem("transpose " + myMeasureCounter.textInterval(beg, end), icon_view);
    // myJMenuItem.addActionListener(new ActionListener() {
    // @Override
    // public void actionPerformed(ActionEvent myActionEvent) {
    // // to-do: determine what transpose algorithm should finally do / transpose score excerpt/selection block-wise
    // -----
    // // (leave this code, because it demos how to install a singleton tower)
    // -----
    // ScoreArray myScoreArrayCopy = myScoreModel.mySnapshot.myScoreArray.extract(beg, end);
    // HashSet<ScoreArray> myHashSet = new HashSet<>();
    // for (int delta = -36; delta <= 36; ++delta) {
    // Projection myProjection = Condition.BOUNDING.getNewProjection();
    // myProjection.myScoreModel = myScoreModel;
    // ScoreArray myScoreArray = myScoreArrayCopy.transpose(delta);
    // myProjection.update(ScoreImages.create(myScoreModel.myScore, myScoreArray, beg));
    // if (myProjection.pass())
    // myHashSet.add(myScoreArray);
    // }
    // StackBuilder myStackBuilder = getStackBuilder();
    // Tower myTower = new Tower(myStackBuilder, beg, myScoreArrayCopy, myHashSet, false);
    // myStackBuilder.myStack_push(myTower);
    // }
    // });
    // myJMenuItem.setEnabled(myScoreModel.canEditTorrents() && end <= myScoreModel.myScore.ticks());
    // myJPopupMenu.add(myJMenuItem);
    // }
    // myJPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("chord instances as short filter " + measureCounter.textInterval(ticksRange), //
          ComponentFactory.getIcon("icon.fun.png"));
      jMenuItem.addActionListener(myActionEvent -> {
        CoverageBundle coverageBundle = new CoverageBundle(scoreModel.scoreChordsInstance);
        scoreModel.myScore.triad.putAll(ticksRange.capMap(coverageBundle.projectOnsets()));
        scoreModel.fireChange(beg, end);
      });
      jMenuItem.setEnabled(scoreModel.canEditTorrents());
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("chord instances as long filter " + measureCounter.textInterval(ticksRange), //
          ComponentFactory.getIcon("icon.fun.png"));
      jMenuItem.addActionListener(actionEvent -> {
        CoverageBundle coverageBundle = new CoverageBundle(scoreModel.scoreChordsInstance);
        for (Entry<Integer, NavigableMap<Integer, List<ChordCoverage>>> myEntry : ticksRange.capMap(coverageBundle.navigableMap).entrySet()) {
          final int ticks_beg = myEntry.getKey();
          Entry<Integer, List<ChordCoverage>> myLast = myEntry.getValue().lastEntry();
          final int ticks_end = myLast.getKey();
          List<ChordCoverage> list = myLast.getValue();
          if (list.size() == 1) {
            ChordCoverage chordCoverage = list.get(0);
            for (int ticks = ticks_beg; ticks < ticks_end; ++ticks)
              scoreModel.myScore.triad.put(ticks, chordCoverage.getChord().triad());
          }
        }
        scoreModel.fireChange(beg, end);
      });
      jMenuItem.setEnabled(scoreModel.canEditTorrents());
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      // TODO TPF indicate
      JMenuItem jMenuItem = new JMenuItem("insert chords from clipboard", ComponentFactory.getIcon("icon.pst.gif"));
      jMenuItem.addActionListener(actionEvent -> scoreModel.pasteChord(beg));
      jMenuItem.setEnabled(ScoreClipboard.global.hasContent(scoreModel.myScore.voices()));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("clear chords " + measureCounter.textInterval(ticksRange), //
          ComponentFactory.ICON_TRASH);
      jMenuItem.addActionListener(actionEvent -> {
        ticksRange.capMap(scoreModel.myScore.triad).clear();
        scoreModel.fireChange(0, 0);
      });
      // myScoreModel.canEditTorrents() &&
      jMenuItem.setEnabled(!ticksRange.capMap(scoreModel.myScore.triad).isEmpty());
      jPopupMenu.add(jMenuItem);
    }
  }
}
