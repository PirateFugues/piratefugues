// code by jph
package tpf.plg.mus;

import java.awt.Dimension;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;

import eng.gui.ComponentFactory;
import sys.col.Colors;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.MusedataVisitor;
import tpf.dat.Tag;
import tpf.eng.sub.StackSubscriber;
import tpf.gui.dat.BulkMenu;
import tpf.plg.PlainPlugin;
import tpf.syn.Tower;
import tpf.syn.bld.TowerEvent;

public class MusedataPlugin extends PlainPlugin {
  BulkMenu bulkMenu;
  final JLabel jLabel = new JLabel(ComponentFactory.getIcon("icon.box.png")); // the design is flawed , SwingConstants.LEFT
  // ---
  Collection<JButton> jButtons = new LinkedList<>(); // TODO TPF this is never used :-(
  /** index for repainting the rows while database is re-loaded */
  private Map<Musedata, MusedataRow> map = new HashMap<>();
  /** manages all GUI elements of {@link MusedataPlugin} during database update */
  MusedataVisitor musedataVisitor = new MusedataVisitor() {
    // long tic;
    int count = 0;

    @Override
    public void beforeAll(int total) {
      repaint();
      setButtonsEnabled(false);
      scoreModel.displayConfiguration.flashString("database query " + total + "...");
      // tic = System.nanoTime();
    }

    @Override
    public void beforeEach(Musedata musedata) {
      count = 0;
    }

    @Override
    public void visit(Tag tag) {
      MusedataRow musedataRow = map.get(tag.musedata);
      musedataRow.myInteger = count;
      musedataRow.jComponent.repaint();
      ++count;
    }

    @Override
    public void afterEach(Musedata musedata) {
      MusedataRow musedataRow = map.get(musedata);
      musedataRow.myInteger = null;
      musedataRow.jComponent.repaint();
    }

    @Override
    public void afterAll() {
      // System.out.println(String.format("load time%8.2f", (System.nanoTime() - tic) * 1e-9));
      repaint();
      setButtonsEnabled(true);
    }

    void repaint() {
      for (MusedataRow musedataRow : map.values())
        musedataRow.jComponent.repaint();
    }
  };
  StackSubscriber stackSubscriber = new StackSubscriber() {
    @Override
    public void beforeEmit() {
      // n.a.
    }

    @Override
    public void towerProgress(TowerEvent towerEvent) {
      // n.a.
    }

    @Override
    public void stackChanged(Stack<Tower> stack) {
      setButtonsEnabled(stack.isEmpty());
    }
  };

  private void setButtonsEnabled(boolean myBoolean) {
    jButtons.forEach(jButton -> jButton.setEnabled(myBoolean));
  }

  @Override
  public void design(JToolBar jToolBar) {
    scoreModel.musedataVisitors.add(musedataVisitor);
    scoreModel.pianoBuilder.stackSubscribers.add(stackSubscriber); // otherwise backwards action might cause trouble
    {
      {
        jLabel.setHorizontalAlignment(SwingConstants.LEFT);
        jLabel.setPreferredSize(new Dimension(75, 28));
        jLabel.setToolTipText("number of selected scores");
        jLabel.setBackground(Colors.selectionBrighter);
        jLabel.setOpaque(true);
        // myJPanel.add(myJLabelTotal);
        jToolBar.add(jLabel);
      }
      // ---
      bulkMenu = new BulkMenu(scoreModel.musedataSet, scoreModel);
      jToolBar.add(bulkMenu.getJComponent());
    }
  }

  @Override
  public void designRows() {
    {
      addAbstractRow(new CanonRow(this));
      for (Composer composer : TpfLocal.INSTANCE.composers.allValues())
        for (Musedata musedata : composer.getList())
          appendRow(composer, musedata);
    }
    // ---
    updateToolbar();
    // ---
    updateSelection(scoreModel.musedataSet);
  }

  private void appendRow(Composer composer, Musedata musedata) {
    MusedataRow musedataRow = new MusedataRow(composer, musedata);
    // myMusedataRow.myJCheckBox.setSelected(myScoreModel.myMusedataSet.contains(myMusedata));
    map.put(musedata, musedataRow);
    addAbstractRow(musedataRow);
  }

  @Override
  public int getSeparatorWidth() {
    return 13;
  }

  void updateToolbar() {
    long count = scoreModel.musedataSet.stream().mapToInt(myMusedata -> map.get(myMusedata).count).sum();
    jLabel.setText("" + count);
    bulkMenu.setEnabled(count != 0);
  }

  void repaint() {
    for (MusedataRow musedataRow : map.values())
      musedataRow.jComponent.repaint();
    updateToolbar();
  }

  public void setComposerListed(Composer composer, boolean isListed) {
    for (Musedata musedata : composer.getList())
      map.get(musedata).setListed(isListed);
  }

  public void updateSelection(Set<Musedata> set) {
    // TODO TPF equality/reference check
    if (scoreModel.musedataSet != set) {
      scoreModel.musedataSet.clear();
      scoreModel.musedataSet.addAll(set);
    }
    // ---
    for (Composer composer : TpfLocal.INSTANCE.composers.allValues()) {
      List<Musedata> myCopy = new LinkedList<>(composer.getList());
      myCopy.retainAll(set);
      boolean isListed = !myCopy.isEmpty();
      // for (Musedata myMusedata : myComposer.myList) {
      // if (mySet.contains(myMusedata)) {
      // isListed = true;
      // break;
      // }
      // }
      setComposerListed(composer, isListed);
    }
  }
}
