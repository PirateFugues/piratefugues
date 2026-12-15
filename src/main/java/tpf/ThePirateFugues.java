// code by jph
package tpf;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.CtrlW;
import ch.alpine.bridge.awt.SplashScreen;
import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.io.ProcessLeaseGuard;
import ch.alpine.bridge.io.ProcessLeaseGuard.Lease;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.sonata.enc.ly.LilypondFormat;
import sys.dat.Manager;
import sys.gui.StandardMenu;
import sys.gui.WindowAncestor;
import tpf.cfg.GlobalPtr;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.cfg.TpfLocal;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TransferHandlerImport;
import tpf.dat.can.CanonBuilder;
import tpf.eng.mod.TagModel;
import tpf.eng.sub.SaveSubscriber;
import tpf.gui.ComponentFactory;
import tpf.gui.DesignThemeBuilder;
import tpf.gui.DesignThemes;
import tpf.gui.GlobalInfoMenu;
import tpf.gui.dat.PirateMenu;
import tpf.gui.dat.SplitTagSelector;
import tpf.gui.dat.TagSelector;
import tpf.gui.dat.TagSelectorMenu;
import tpf.gui.win.PirateLogo;
import tpf.gui.win.WindowBoundsOld;
import tpf.mid.vst.VirtualStudioChooser;

// FIXME TPF rendering of pitchRange in tower plugin is wrong/dubious: to see use pitchrange of width == 1
/** main entry point for ThePirateFugues */
public class ThePirateFugues {
  private final JFrame jFrame = new JFrame(getClass().getSimpleName());
  private final JToolBar jToolBar = ComponentFactory.createJToolBar();
  private final JButton jButtonExit = ComponentFactory.createJButton("icon.red.png", "terminate " + getClass().getSimpleName());
  private final Manager manager = LocalStatic.INSTANCE.getUserManager(getClass());
  private final List<String> recent = manager.getListString("RecentTags", "", ",");
  final PirateLogo pirateLogo = new PirateLogo();
  private final SplitTagSelector splitTagSelector = new SplitTagSelector(true) { // TODO receive imported/created notification
    @Override
    public void selectionPerformed(Tag tag) {
      openAction();
    }
  };
  private final JButton jButtonOpen = ComponentFactory.createJButton("icon.ppd.gif", "open score");

  private ThePirateFugues() {
    CtrlW.closes(jFrame);
    jFrame.setUndecorated(true);
    jFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    jFrame.setContentPane(jToolBar);
    WindowAncestor.movesBy(jToolBar);
    Path properties = LocalStatic.INSTANCE.resourceLocator.sub("tpf").properties(WindowBoundsOld.class);
    WindowBoundsOld.persistent(jFrame, properties);
    jFrame.setSize(new Dimension(getWidth(), 56 + 2));
    jButtonExit.addActionListener(_ -> jFrame.dispose());
    WindowClosed.runs(jFrame, this::shutdown);
    jFrame.setIconImage(ComponentFactory.getIcon("icon32/tpf.png").getImage());
    // ---
    pirateLogo.addTo(jToolBar);
    jToolBar.addSeparator();
    TagSelector tagSelector = new TagSelector() {
      @Override
      public void setSelectedTag(Tag tag) {
        // no action if tag was updated
      }

      @Override
      public void selectionPerformed(Tag tag) {
        openActionWithRebuild(tag);
      }

      @Override
      public Tag getSelectedTag() {
        return null;
      }

      @Override
      public Musedata getSelectedMusedata() {
        return splitTagSelector.getSelectedMusedata();
      }
    };
    {
      createColumn( //
          TagSelectorMenu.createJButton(tagSelector, TpfLocal.INSTANCE.composers.allValues(), Musedatas.allValues()), //
          PirateMenu.createJButton(tagSelector, recent));
    }
    {
      splitTagSelector.spinnerLabel.addSpinnerListener(_ -> {
        if (GlobalSwitch.GLOBAL.singleScoreMode)
          openAction();
      });
      jToolBar.add(splitTagSelector.getJComponent());
      try {
        splitTagSelector.setSelectedTag(Tag.fromString(manager.getString("Tag", "")));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
    {
      jButtonOpen.setToolTipText("open score");
      // jButtonOpen.setBackground(Color.gray);
      jButtonOpen.addActionListener(_ -> openAction());
      JButton jButton = ComponentFactory.createJButton("icon.sh1.png", "support menu");
      StandardMenu.bind(jButton, () -> new GlobalInfoMenu());
      // ---
      createColumn(jButton, jButtonOpen);
    }
    {
      ImageIcon imageIcon = ComponentFactory.getIcon("cover/jpba.png"); // non-null, even if file is corrupt
      // final int center_width = myImageIcon.getIconWidth(); // 53
      jToolBar.add(new JLabel(imageIcon)); // 40%
      createColumn(new JLabel(" "), new JLabel(" "));
    }
    {
      VirtualStudioChooser virtualStudioChooser = new VirtualStudioChooser(0);
      virtualStudioChooser.spinnerLabel.addSpinnerListener(myVirtualStudio -> HcSvntDracones.setVirtualStudio(myVirtualStudio));
      virtualStudioChooser.setSelected(HcSvntDracones.getVirtualStudio());
      jToolBar.add(virtualStudioChooser.jPanel);
    }
    jToolBar.addSeparator();
    createColumn(jButtonExit, new JLabel());
    jFrame.setAlwaysOnTop(GlobalSwitch.GLOBAL.rootAlwaysOnTop);
    // GlobalSwitch.rootAlwaysOnTop.subscriberList.add(myBoolean -> jFrame.setAlwaysOnTop(myBoolean));
    jFrame.setTransferHandler(new TransferHandlerImport());
    jFrame.setVisible(true);
  }

  void createColumn(JComponent top, JComponent bottom) {
    JPanel jPanel = new JPanel(new GridLayout(2, 1));
    jPanel.setOpaque(false);
    jPanel.add(top);
    jPanel.add(bottom);
    jToolBar.add(jPanel);
  }

  /** @param tag does not have to be in the previous collection as index will be rebuilt */
  protected void openActionWithRebuild(Tag tag) {
    splitTagSelector.setSelectedTag(tag);
    openAction();
  }

  protected void openAction() {
    if (GlobalSwitch.GLOBAL.singleScoreMode)
      HcSvntDracones.closeAllScoreModels();
    // ---
    splitTagSelector.setEnabled(false);
    jButtonOpen.setEnabled(false);
    new Thread(() -> {
      try {
        Tag tag = splitTagSelector.getSelectedTag();
        if (!tag.file.exists()) { // in case file has been moved since creation of list in gui
          splitTagSelector.rebuildIndex();
          tag = Tag.findByTitle(tag.title);
        }
        // ---
        if (tag != null) {
          splitTagSelector.setSelectedTag(tag);
          if (recent.contains(tag.toString()))
            recent.remove(tag.toString());
          recent.add(0, tag.toString());
          TagModel tagModel = HcSvntDracones.fromTag(tag);
          if (tagModel == null) {
            // score does not exist or already open
          } else {
            tagModel.saveSubscribers.add(new SaveSubscriber() {
              boolean myBoolean = true;

              @Override
              public void save(Tag tag) {
                if (myBoolean) {
                  splitTagSelector.setSelectedTag(tag);
                  myBoolean = false;
                }
              }
            });
            if (tagModel.myScore.ticks() == 0)
              tagModel.displayConfiguration.blank = 4;
            HcSvntDracones.standardFrames(tagModel);
          }
        }
      } catch (Exception exception) {
        exception.printStackTrace();
        splitTagSelector.rebuildIndex();
      }
      splitTagSelector.setEnabled(true);
      jButtonOpen.setEnabled(true);
    }).start();
  }

  public int getWidth() {
    return 842 + 100 + 40;
  }

  public void shutdown() {
    {
      Tag tag = splitTagSelector.getSelectedTag();
      if (tag != null)
        manager.setProperty("Tag", tag.toString());
    }
    manager.setProperty("RecentTags", "" + recent.subList(0, Math.min(recent.size(), 20)));
    manager.manifest();
    // ---
    HcSvntDracones.closeAllScoreModels();
    // ---
    HcSvntDracones.shutdownPeripherals();
  }

  static void main() {
    LookAndFeels.autoDetect();
    ProcessLeaseGuard guard = new ProcessLeaseGuard(ThePirateFugues.class.getName());
    try {
      Optional<Lease> optional = guard.tryAcquire();
      if (optional.isPresent()) {
        Lease lease = optional.orElseThrow();
        if (GlobalPtr.check()) {
          LilypondFormat.COMMAND = GlobalPtr.GLOBAL.lilypond.toPath();
          JDialog splashScreen = GlobalSwitch.GLOBAL.showSplashScreen //
              ? SplashScreen.create("tpf/img/cover/splash_blue.jpg")
              : null;
          // ---
          TagModel.deleteInvalidProperties(true);
          // ---
          CanonBuilder.manifestAll();
          // ---
          if (DesignThemes.values().isEmpty())
            DesignThemeBuilder.manifestAll();
          // ---
          ThePirateFugues thePirateFugues = new ThePirateFugues();
          HcSvntDracones.thePirateFugues = thePirateFugues;
          if (GlobalSwitch.GLOBAL.openPreviousScore)
            thePirateFugues.openAction();
          if (Objects.nonNull(splashScreen))
            splashScreen.dispose();
        } else {
          JOptionPane.showMessageDialog(null, "configuration deficient", "launch error", JOptionPane.ERROR_MESSAGE);
        }
      } else
        System.err.println("already running");
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
// 529 505 492 466 417 300 344 435 405 436 297 302 317 301 293 289 260 231 -> 221
