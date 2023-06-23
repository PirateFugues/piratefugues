// code by jph
package tpf.gui.dat;

import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;

import ch.alpine.bridge.awt.LazyMouse;
import eng.gui.ComponentFactory;
import tmp.Manager;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.dat.Composer;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.MusedataBook;
import tpf.dat.sum.Overview;
import tpf.dat.sum.OverviewHtml;
import tpf.dep.Score;
import tpf.enc.Encoding;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondWriter;
import tpf.eng.mod.ScoreModel;
import tpf.plg.edt.TextMatcher;
import usr.ana.ResourceOverview;
import usr.dat.XspfPlaylist;
import usr.dat.sum.BwvIndexOverview;
import usr.dat.sum.HarmonyOverview;
import usr.dat.sum.HeaderOverview;
import usr.dat.sum.HeptaOverview;
import usr.dat.sum.LyricsOverview;
import usr.dat.sum.TagDatabaseOverview;
import usr.dat.sum.ToneUsageOverview;

public class BulkMenu {
  final Manager manager = LocalStatic.getUserManager(getClass());
  private JButton jButton = ComponentFactory.getJButton("icon.bac.gif", "bulk score operations");
  final Set<Musedata> musedataSet;
  final ScoreModel scoreModel;

  public BulkMenu(final Set<Musedata> musedataSet, ScoreModel scoreModel) {
    new LazyMouse(mouseEvent -> {
      if (!musedataSet.isEmpty())
        create();
    }).addListenersTo(jButton);
    this.musedataSet = musedataSet;
    this.scoreModel = scoreModel;
  }

  /** LightWeightPopupEnabled as false prevents the component underneath the menu to receive a {@link MouseEvent} */
  void create() {
    JPopupMenu jPopupMenu = new JPopupMenu();
    jPopupMenu.setLightWeightPopupEnabled(false);
    // ---
    final long total = musedataSet.stream().mapToLong(myMusedata -> myMusedata.getTagStream().count()).sum();
    {
      JMenu jMenu = new JMenu("browse summary");
      jMenu.setIcon(Encoding.HTML.imageIcon);
      for (OverviewHtml overviewHtml : new OverviewHtml[] { //
          // ---
          new HeaderOverview(), //
          new HarmonyOverview(false), //
          new HarmonyOverview(true), //
          new HeptaOverview(false), //
          new HeptaOverview(true), //
          new TagDatabaseOverview(), //
          new BwvIndexOverview(), //
          new ToneUsageOverview(), //
          new LyricsOverview(), //
          new ResourceOverview(), //
      }) {
        JMenuItem jMenuItem = new JMenuItem(overviewHtml.getClass().getSimpleName(), overviewHtml.getImageIcon());
        jMenuItem.setToolTipText(overviewHtml.getToolTipText());
        jMenuItem.addActionListener(myActionEvent -> {
          overviewHtml.setOpenWhenDone();
          inThread(overviewHtml);
        });
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    jPopupMenu.addSeparator();
    // ---
    {
      JMenuItem jMenuItem = new JMenuItem("search lyrics / text", ComponentFactory.getIcon("icon.lgn.gif"));
      jMenuItem.addActionListener(myActionEvent -> TextMatcher.userQuery(scoreModel, jButton.getLocationOnScreen()));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      JMenu jMenu = new JMenu("export all");
      jMenu.setIcon(ComponentFactory.getIcon("icon.dcu.gif")); // icon.rgo.png
      for (Encoding encoding : Encoding.EXPORTABLE) {
        JMenuItem jMenuItem = new JMenuItem("to " + encoding, encoding.imageIcon);
        jMenuItem.addActionListener(myActionEvent -> bulkExportAction(encoding));
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("compile to " + LilypondWriter.class.getSimpleName(), //
          ComponentFactory.getIcon("icon.lyb.png"));
      if (500 < total) {
        jMenuItem.setEnabled(false);
        jMenuItem.setToolTipText("too many scores selected");
      }
      jMenuItem.addActionListener(actionEvent -> queryMusedataBook((int) total));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("compile to " + XspfPlaylist.class.getSimpleName(), //
          ComponentFactory.getIcon("icon.xspf.png"));
      jMenuItem.addActionListener(myActionEvent -> queryXspfPlaylist());
      jPopupMenu.add(jMenuItem);
    }
    // ---
    // should not delete currently opened score info MESS
    // myJPopupMenu.addSeparator();
    // {
    // JMenuItem myJMenuItem = new JMenuItem("clear user setting", ComponentFactory.getIcon("icon.trs.png"));
    // myJMenuItem.setToolTipText("resets score view and interpretation to default for selected scores");
    // myJMenuItem.addActionListener(myActionEvent -> {
    // if (ConfirmDialog.typeYes("delete configuration files & history")) {
    // Overview myOverview = new Overview() {
    // @Override
    // public void visit(Tag myTag) {
    // TagModel.deleteTagDirectory(myTag);
    // }
    // };
    // inThread(myOverview);
    // }
    // });
    // myJPopupMenu.add(myJMenuItem);
    // }
    // ---
    jPopupMenu.show(jButton, 0, jButton.getSize().height); // non-blocking
  }

  private void queryMusedataBook(int total) {
    String string = JOptionPane.showInputDialog(null, //
        "Title of book (" + total + " scores)", //
        manager.getString("LilypondBook.Title", ""));
    if (string != null) {
      ExportOptions exportOptions = new ExportOptions(null);
      ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog( //
          exportOptions, Encoding.LILYPOND.getExportParams(), "layout of scores in book");
      if (exportOptionsDialog.accepted) {
        final File file = new File(LocalStatic.getExportBranch("books"), ScoreIO.reduce(string) + ".ly");
        manager.setProperty("LilypondBook.Title", string);
        manager.manifest();
        try {
          inThread(new MusedataBook(file, string, exportOptions));
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      }
    }
  }

  private void queryXspfPlaylist() {
    final File file = new File(LocalStatic.getExportBranch("playlist"), "playlist" + ".xml");
    try {
      Overview overview = new XspfPlaylist(file) {
        @Override
        public String location(Tag myTag) {
          return "$SRCDIR/" + myTag.musedata;
        }

        @Override
        public String appendix() {
          return "$POST";
        }
      };
      overview.setOpenWhenDone();
      inThread(overview);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  private void bulkExportAction(Encoding encoding) {
    ExportOptions exportOptions = new ExportOptions(null);
    boolean accepted = true;
    if (encoding.usesExportOptions()) {
      ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog(exportOptions, encoding.getExportParams(), "selected scores");
      accepted &= exportOptionsDialog.accepted;
    }
    if (accepted)
      inThread(new Overview() {
        File root = LocalStatic.getExportBranch(encoding.toString().toLowerCase());

        @Override
        public void beforeAll(int total) {
          setOpenWhenDone();
        }

        @Override
        public void visit(Tag tag) {
          try {
            Score score = ScoreIO.read(tag);
            Composer composer = Composers.of(tag.musedata);
            if (composer != null) {
              score.comment = composer.getFullname();
              String string = tag.musedata.getDescription("");
              if (!string.isEmpty()) {
                score.comment += ", " + string;
              }
            }
            ExportOptions exportSpec = new ExportOptions(score);
            exportSpec.load(tag);
            exportOptions.partition = exportSpec.partition;
            encoding.putScore(root, //
                tag.title, score, exportOptions);
          } catch (Exception exception) {
            System.out.println("problem with " + tag);
            exception.printStackTrace();
          }
        }

        @Override
        protected void openAction() {
          GlobalSwitch.open(root);
        }
      });
  }

  private void inThread(Overview overview) {
    MusedataIterator.inThread(musedataSet, scoreModel.prependMusedataVisitors(overview));
  }

  public JComponent getJComponent() {
    return jButton;
  }

  public void setEnabled(boolean myBoolean) {
    jButton.setEnabled(myBoolean);
  }
}
