// code by jph
package tpf.gui.win;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;
import java.util.TimeZone;

import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import sys.Manager;
import sys.col.Colors;
import sys.gui.ComponentFactory;
import sys.gui.ImageExport;
import sys.gui.StandardMenu;
import sys.io.FileUtils;
import sys.mat.IntRange;
import szz.CommonFileChooser;
import tpf.HcSvntDracones;
import tpf.Local;
import tpf.LocalItem;
import tpf.dat.Exports;
import tpf.enc.Encoding;
import tpf.eng.mod.TagModel;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.gui.GlobalSwitch;
import tpf.gui.Offscreen;
import tpf.gui.Textures;
import tpf.plg.AbstractPlugin;
import tpf.plg.Plugin;
import tpf.utl.Duplicates;
import tpf.utl.ExploreExternal;
import tpf.utl.ext.LameBatch;
import usr.vid.WavUtils;

public class TagMenu extends StandardMenu {
  final TagModel tagModel;
  final AbstractPlugin abstractPlugin;
  final Manager manager;

  public TagMenu(TagModel tagModel, AbstractPlugin abstractPlugin) {
    this.abstractPlugin = abstractPlugin;
    this.tagModel = tagModel;
    manager = new Manager( //
        new File(TagModel.getTagDirectory(tagModel.sourceTag), TagMenu.class.getSimpleName() + ".properties"));
  }

  @Override
  public void design(JPopupMenu jPopupMenu) {
    tagModel.addMenuItems(jPopupMenu);
    // ---
    jPopupMenu.addSeparator();
    {
      JMenu jMenu = new JMenu("insert voice");
      jMenu.setIcon(ComponentFactory.getIcon("icon.isv.png"));
      for (int c0 : new IntRange(tagModel.myScore.voices() + 1)) {
        final int voice = c0;
        JMenuItem jMenuItem = new JMenuItem("at index " + voice);
        jMenuItem.addActionListener(myActionEvent -> {
          tagModel.myScore.voices.add(voice, new Voice());
          reopen();
        });
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    {
      JMenuItem jMenuItem = new JMenuItem("drop empty voices", ComponentFactory.ICON_TRASH);
      jMenuItem.addActionListener(myActionEvent -> {
        Duplicates.removeEmptyVoices(tagModel.myScore);
        reopen();
      });
      jMenuItem.setEnabled(Duplicates.hasEmptyVoice(tagModel.myScore));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    try {
      Textures.getInstance().install(jPopupMenu, abstractPlugin);
      jPopupMenu.addSeparator();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    // ---
    for (AbstractFrame abstractFrame : tagModel.frameGroup.list) {
      JMenuItem jMenuItem = new JMenuItem(abstractFrame.getWindowName());
      jMenuItem.setEnabled(!abstractFrame.jDialog.isVisible());
      jMenuItem.addActionListener(myActionEvent -> abstractFrame.jDialog.setVisible(true));
      jPopupMenu.add(jMenuItem);
    }
    jPopupMenu.addSeparator();
    // ---
    {
      JMenu jMenu = new JMenu("export score");
      jMenu.setIcon(ComponentFactory.getIcon("icon.dcu.gif")); // icon.rgo.png
      for (Encoding encoding : Encoding.EXPORTABLE) {
        JMenuItem jMenuItem = new JMenuItem("to " + encoding, encoding.imageIcon);
        jMenuItem.setToolTipText("directory " + Exports.getFormatFile(encoding, ""));
        jMenuItem.addActionListener(myActionEvent -> new Thread(() -> {
          if (GlobalSwitch.hideExportGui.isSelected())
            Exports.withoutUi(encoding, tagModel.myScore, tagModel.sourceTag);
          else
            Exports.withUi(encoding, tagModel);
        }).start());
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    {
      JMenu jMenu = new JMenu("export playback");
      jMenu.setIcon(ComponentFactory.getIcon("icon.rad.png"));
      {
        JMenuItem jMenuItem = new JMenuItem("all midis", Encoding.MIDI.imageIcon);
        // File myFile = Exports.getFormatFile(myFormat, myTagModel.mySourceTag.myTitle + "_" + myEntry.getKey() + ".mid");
        // myJMenuItem.setToolTipText("target " + myFile);
        jMenuItem.addActionListener(actionEvent -> {
          tagModel.audioModel.selectAll();
          String title = tagModel.sourceTag.title;
          Exports.midis(tagModel, title, title);
        });
        jMenu.add(jMenuItem);
      }
      {
        JMenuItem jMenuItem = new JMenuItem("Pianoteq conversion", LocalItem.Pianoteq.getImageIcon());
        // File myFile = Exports.getFormatFile(myFormat, myTagModel.mySourceTag.myTitle + "_" + myEntry.getKey() + ".mid");
        // myJMenuItem.setToolTipText("target " + myFile);
        jMenuItem.addActionListener(actionEvent -> {
          tagModel.audioModel.selectAll();
          Exports.pianoteq(tagModel, tagModel.sourceTag.title, tagModel.sourceTag.title);
          // Exports.midis(myTagModel, myTagModel.mySourceTag.myTitle, myTagModel.mySourceTag.myTitle);
        });
        jMenu.add(jMenuItem);
      }
      jMenu.addSeparator();
      {
        JMenuItem jMenuItem = new JMenuItem("ivory wav to mp3", ComponentFactory.getIcon("icon.lam.png"));
        jMenuItem.setToolTipText("copy wav to midi directory and prepare batch");
        lameCheck(jMenuItem);
        CommonFileChooser commonFileChooser = CommonFileChooser.forWav(file -> {
          String title = tagModel.sourceTag.title;
          File directory = new File(Local.getInstance().getExportBranch("lame"), title);
          directory.mkdir();
          try {
            FileUtils.copyFileIfDifferent(file, new File(directory, title + ".wav"));
            // finishBatch(myDir, myTitle); // not final design
          } catch (Exception exception) {
            exception.printStackTrace();
          }
        });
        commonFileChooser.addActionListenerTo(jMenuItem);
        jMenu.add(jMenuItem);
      }
      {
        JMenuItem jMenuItem = new JMenuItem("hauptwerk wav to mp3", ComponentFactory.getIcon("icon.lam.png"));
        jMenuItem.setToolTipText("remove silence at beginning and copy to midi directory");
        lameCheck(jMenuItem);
        CommonFileChooser commonFileChooser = CommonFileChooser.forWav(file -> {
          String title = tagModel.sourceTag.title;
          File directory = new File(Local.getInstance().getExportBranch("lame"), title);
          directory.mkdir();
          WavUtils.cropSilence(file, new File(directory, title + ".wav"));
          // finishBatch(myDir, myTitle); // not final design
        });
        commonFileChooser.addActionListenerTo(jMenuItem);
        jMenu.add(jMenuItem);
      }
      jPopupMenu.add(jMenu);
    }
    final String myExtension = GlobalSwitch.saveRenderAsJpg.isSelected() ? "jpg" : "png";
    {
      JMenu jMenu = new JMenu("export graphics");
      jMenu.setIcon(ComponentFactory.getIcon("icon.pho.gif"));
      // ---
      {
        JMenuItem jMenuItem = new JMenuItem("viewport snapshot", ComponentFactory.getIcon("icon.fdf.png"));
        jMenuItem.addActionListener(actionEvent -> {
          File file = Exports.getImageFile(tagModel.sourceTag + "." + getDateFormat().format(new Date()) + "." + myExtension);
          ImageExport.of(file, abstractPlugin.getViewportImage());
          ExploreExternal.navigateTo(file);
        });
        jMenu.add(jMenuItem);
      }
      jMenu.addSeparator();
      // ---
      for (Plugin plugin : new Plugin[] { Plugin.Editor, Plugin.Tower }) {
        JMenuItem jMenuItem = new JMenuItem("offscreen render " + plugin.toString(), ComponentFactory.getIcon("icon.sht.png"));
        jMenuItem.addActionListener(actionEvent -> {
          Score score = tagModel.myScore;
          Optional<Integer> beg = score.entry();
          if (beg.isPresent()) {
            tagModel.manifest();
            Manager manager = new Manager(TagModel.getManagerFile(tagModel.sourceTag));
            File file = Exports.getImageFile(tagModel.sourceTag + "_" + plugin + "." + myExtension);
            ImageExport.of(file, Offscreen.scoreView( //
                manager, score, abstractPlugin.abstractFrame.zoom, plugin, beg.get(), score.ticks(), true));
            ExploreExternal.navigateTo(file);
          }
        });
        jMenu.add(jMenuItem);
      }
      {
        JMenuItem jMenuItem = new JMenuItem("offscreen render Macro", ComponentFactory.getIcon("icon.sht.png"));
        jMenuItem.addActionListener(myActionEvent -> {
          Score score = tagModel.myScore;
          Optional<Integer> beg = score.entry();
          if (beg.isPresent()) {
            File file = Exports.getImageFile(tagModel.sourceTag + "_" + Plugin.Macro + "." + myExtension);
            ImageExport.of(file, Offscreen.macroView(score, 0, Plugin.Macro));
            ExploreExternal.navigateTo(file);
          }
        });
        jMenu.add(jMenuItem);
      }
      jMenu.addSeparator();
      // ---
      for (int zoom = 14; 9 <= zoom; --zoom) {
        final int global_staff_size = zoom;
        JMenuItem jMenuItem = new JMenuItem("Lilypond screen pages (zoom=" + global_staff_size + ")", Encoding.LILYPOND.imageIcon);
        if (manager.getInteger("LilypondScreenPagesZoom", 0) == zoom)
          jMenuItem.setBackground(Colors.activeItem);
        jMenuItem.setToolTipText("produces 1280x720 png's, process runs in background");
        jMenuItem.addActionListener(actionEvent -> {
          new Thread(() -> Exports.lilypond1280x720(tagModel, global_staff_size)).start();
          manager.setProperty("LilypondScreenPagesZoom", global_staff_size);
          manager.manifest();
        });
        jMenu.add(jMenuItem);
      }
      // myJMenu.addSeparator();
      // ---
      jPopupMenu.add(jMenu);
    }
    jPopupMenu.addSeparator();
    {
      JMenuItem jMenuItem = new JMenuItem("close score [ctrl+w]", ComponentFactory.getIcon("icon.red.png"));
      jMenuItem.addActionListener(myActionEvent -> tagModel.close());
      jPopupMenu.add(jMenuItem);
    }
  }

  private static void lameCheck(JMenuItem jMenuItem) {
    if (!new LameBatch().isAvailable()) {
      jMenuItem.setEnabled(false);
      jMenuItem.setToolTipText("lame is not installed, or configured");
    }
  }

  private void reopen() {
    tagModel.close();
    try {
      HcSvntDracones.standardFrames(TagModel.create(tagModel.sourceTag, tagModel.myScore, tagModel.conditionMap.keySet()));
    } catch (IOException e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }

  static DateFormat getDateFormat() {
    DateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
    dateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
    return dateFormat;
  }
}
