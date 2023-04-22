// code by jph
package tpf.gui.dat;

import java.awt.Color;
import java.awt.Dimension;
import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.gui.ComponentFactory;
import sys.gui.StandardMenu;
import tpf.HcSvntDracones;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.eng.mod.TagModel;
import tpf.eng.mus.Score;
import tpf.prj.bas.Condition;
import tpf.prj.mat.MatchDialog;
import tpf.prj.mat.MatchList;

public class PirateMenu extends StandardMenu {
  public static JButton createJButton(TagSelector tagSelector, List<String> recent) {
    JButton jButton = ComponentFactory.getJButton("icon.pl1.png", "create new, open, import, ...");
    jButton.setBackground(Color.gray);
    jButton.addActionListener(myActionEvent -> new PirateMenu(tagSelector, recent).south(jButton));
    return jButton;
  }

  // ---
  private static final int max_elements = 30;
  final TagSelector tagSelector;
  private final List<String> recent; // managed outside of class
  // private JButton myJButton = ComponentFactory.getJButton("icon.cls.gif", "view directory");

  PirateMenu(TagSelector tagSelector, List<String> recent) {
    this.tagSelector = tagSelector;
    this.recent = recent;
  }

  // public abstract Musedata getSelectedMusedata();
  @Override
  public void design(JPopupMenu jPopupMenu) {
    {
      JMenuItem jMenuItem = new JMenuItem("create new score", ComponentFactory.getIcon("icon.lid.gif"));
      jMenuItem.addActionListener(myActionEvent -> {
        CreateDialog createDialog = new CreateDialog("Create new score");
        createDialog.setMusedata(tagSelector.getSelectedMusedata(), true);
        if (createDialog.showBlocking()) {
          Tag tag = createDialog.touchEmpty();
          tagSelector.selectionPerformed(tag); // score might have been created
        }
      });
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("find tag", ComponentFactory.getIcon("icon.tfd.png"));
      jMenuItem.addActionListener(myActionEvent -> {
        TagFilterDialog tagFilterDialog = new TagFilterDialog();
        if (tagFilterDialog.showBlocking())
          tagSelector.selectionPerformed(tagFilterDialog.getSelectedTag()); // score might have been created
      });
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenu jMenu = new JMenu("opened recently");
      jMenu.setIcon(ComponentFactory.getIcon("icon.atl.gif"));
      Dimension dimension = jMenu.getPreferredSize();
      dimension.height += 2;
      jMenu.setPreferredSize(dimension);
      Iterator<String> iterator = recent.subList(0, Math.min(max_elements, recent.size())).iterator();
      while (iterator.hasNext()) {
        String string = iterator.next();
        Tag tag = Tag.fromString(string);
        if (tag == null)
          iterator.remove();
        else
          jMenu.add(TagSelectorMenu.createJMenuItem(tagSelector, tag));
      }
      jMenu.addSeparator();
      JMenuItem jMenuItem = new JMenuItem("clear list", ComponentFactory.ICON_TRASH);
      jMenuItem.addActionListener(actionEvent -> recent.clear());
      jMenu.add(jMenuItem);
      jMenu.setEnabled(!recent.isEmpty());
      jPopupMenu.add(jMenu);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("import score", ComponentFactory.getIcon("icon.hln.gif"));
      jMenuItem.addActionListener(actionEvent -> {
        new TagImportDialog() {
          @Override
          public void openTagAction(Tag myTag, Score myScore) {
            // selectionPerformed(myTag); // score might have been imported
            // HcSvntDracones.fromTag(myTag)
            // TODO EASY need to check if tag is in map of hxSunt...
            try {
              HcSvntDracones.standardFrames(TagModel.create(myTag, myScore, Condition.scoremodelDefault));
            } catch (IOException e) {
              // TODO Auto-generated catch block
              e.printStackTrace();
            }
          }
        }.show(jPopupMenu);
      });
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      // Musedata myMusedata = myTagSelector.getSelectedMusedata();
      JMenuItem jMenuItem = new JMenuItem("quick view selection", ComponentFactory.getIcon("icon.dcu.gif"));
      jMenuItem.setToolTipText("quick view all scores from selection");
      jMenuItem.addActionListener(myActionEvent -> {
        MultiTagFilterDialog multiTagFilterDialog = new MultiTagFilterDialog();
        {
          Musedata musedata = tagSelector.getSelectedMusedata();
          if (musedata != null)
            multiTagFilterDialog.setFilterText(musedata.toString());
        }
        if (multiTagFilterDialog.showBlocking()) {
          Collection<Tag> collection = new HashSet<>(multiTagFilterDialog.getSelectedTags());
          MatchList matchList = MatchList.fromTagPredicate(myTag -> collection.contains(myTag));
          matchList.title = multiTagFilterDialog.getFilterText();
          MatchDialog.browse(matchList);
        }
      });
      jPopupMenu.add(jMenuItem);
    }
    // {
    // JMenuItem myJMenuItem = new JMenuItem("arrange windows", ComponentFactory.getIcon("icon.nul.png"));
    // myJMenuItem.setEnabled(false);
    // myJPopupMenu.add(myJMenuItem);
    // }
  }
}
