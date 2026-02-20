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
import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.enc.ly.LilypondWriter;
import ch.alpine.sonata.scr.Score;
import sys.dat.Manager;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.MusedataBook;
import tpf.dat.sum.Overview;
import tpf.dat.sum.OverviewHtml;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.plg.edt.TextMatcher;
import usr.ana.ResourceOverview;
import usr.dat.XspfPlaylist;
import usr.dat.sum.BwvIndexOverview;
import usr.dat.sum.HeaderOverview;
import usr.dat.sum.LyricsOverview;
import usr.dat.sum.TagDatabaseOverview;

public class BulkMenu {
  final Manager manager = LocalStatic.INSTANCE.getUserManager(getClass());
  private JButton jButton = ComponentFactory.createJButton("icon.bac.gif", "bulk score operations");
  final Set<Musedata> musedataSet;
  final ScoreModel scoreModel;

  public BulkMenu(final Set<Musedata> musedataSet, ScoreModel scoreModel) {
    new LazyMouse(_ -> {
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
      jMenu.setIcon(EncodingIcon.MAP.get(Encoding.NATIVE)); // HTML icon!
      for (OverviewHtml overviewHtml : new OverviewHtml[] { //
          // ---
          new HeaderOverview(), //
          // new HarmonyOverview(false), //
          // new HarmonyOverview(true), //
          // new HeptaOverview(false), //
          // new HeptaOverview(true), //
          new TagDatabaseOverview(), //
          new BwvIndexOverview(), //
          // new ToneUsageOverview(), //
          new LyricsOverview(), //
          new ResourceOverview(), //
      }) {
        JMenuItem jMenuItem = new JMenuItem(overviewHtml.getClass().getSimpleName(), overviewHtml.getImageIcon());
        jMenuItem.setToolTipText(overviewHtml.getToolTipText());
        jMenuItem.addActionListener(_ -> {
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
      jMenuItem.addActionListener(_ -> TextMatcher.userQuery(scoreModel, jButton.getLocationOnScreen()));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    {
      JMenu jMenu = new JMenu("export all");
      jMenu.setIcon(ComponentFactory.getIcon("icon.dcu.gif")); // icon.rgo.png
      for (Encoding encoding : Encoding.values())
        if (encoding.isExportable()) {
          JMenuItem jMenuItem = new JMenuItem("to " + encoding, EncodingIcon.MAP.get(encoding));
          jMenuItem.addActionListener(_ -> bulkExportAction(encoding));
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
      jMenuItem.addActionListener(_ -> queryMusedataBook((int) total));
      jPopupMenu.add(jMenuItem);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("compile to " + XspfPlaylist.class.getSimpleName(), //
          ComponentFactory.getIcon("icon.xspf.png"));
      jMenuItem.addActionListener(_ -> queryXspfPlaylist());
      jPopupMenu.add(jMenuItem);
    }
    // ---
    jPopupMenu.show(jButton, 0, jButton.getSize().height); // non-blocking
  }

  private void queryMusedataBook(int total) {
    String string = JOptionPane.showInputDialog(null, //
        "Title of book (" + total + " scores)", //
        manager.getString("LilypondBook.Title", ""));
    if (string != null) {
      LilypondParam exportOptions = new LilypondParam();
      // ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog( //
      // exportOptions, Encoding.LILYPOND.getExportParams(), "layout of scores in book");
      // if (exportOptionsDialog.accepted)
      {
        final File file = new File(ExportStatic.INSTANCE.getExportBranch("books"), FriendlyFormat.sanitize(string) + ".ly");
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
    final File file = new File(ExportStatic.INSTANCE.getExportBranch("playlist"), "playlist" + ".xml");
    try {
      Overview overview = new XspfPlaylist(file) {
        @Override
        public String location(Tag tag) {
          return "$SRCDIR/" + tag.musedata;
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
    LilypondParam exportOptions = new LilypondParam();
    boolean accepted = true;
    // if (encoding.usesExportOptions()) {
    // ExportOptionsDialog exportOptionsDialog = new ExportOptionsDialog(exportOptions, encoding.getExportParams(), "selected scores");
    // accepted &= exportOptionsDialog.accepted;
    // }
    if (accepted)
      inThread(new Overview() {
        File root = ExportStatic.INSTANCE.resourceLocator().resolve(encoding.toString().toLowerCase()).toFile();

        @Override
        public void beforeAll(int total) {
          setOpenWhenDone();
        }

        @Override
        public void visit(Tag tag) {
          try {
            Score score = TagIO.read(tag);
            Composer composer = TpfLocal.INSTANCE.composers.of(tag.musedata);
            if (composer != null) {
              score.comment = composer.getFullname();
              String string = tag.musedata.getDescription("");
              if (!string.isEmpty()) {
                score.comment += ", " + string;
              }
            }
            LilypondParam exportSpec = new LilypondParam();
            // exportSpec.load(tag); // TODO
            // exportOptions.partition = exportSpec.partition;
            ScoreIO.write(encoding, root.toPath(), tag.title, score, exportOptions);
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
