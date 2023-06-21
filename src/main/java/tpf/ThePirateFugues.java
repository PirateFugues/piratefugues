// code by jph
package tpf;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;

import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.io.FileBlock;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.ref.util.ReflectionMarkers;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.tensor.ext.HomeDirectory;
import sys.SpecialDate;
import sys.gui.ComponentFactory;
import sys.gui.SplashScreen;
import sys.gui.StandardMenu;
import tpf.dat.CanonBuilder;
import tpf.dat.Composer;
import tpf.dat.Musedata;
import tpf.dat.Tag;
import tpf.dat.TransferHandlerImport;
import tpf.eng.mod.TagModel;
import tpf.eng.sub.SaveSubscriber;
import tpf.gui.DesignThemeBuilder;
import tpf.gui.DesignThemes;
import tpf.gui.GlobalInfoMenu;
import tpf.gui.dat.PirateMenu;
import tpf.gui.dat.SplitTagSelector;
import tpf.gui.dat.TagSelector;
import tpf.gui.dat.TagSelectorMenu;
import tpf.gui.win.PirateLogo;
import tpf.mid.vst.VirtualStudioChooser;

// FIXME TPF rendering of pitchRange in tower plugin is wrong/dubious: to see use pitchrange of width == 1
// FIXME TPF check all serializable implementations and motivations
/** main entry point for ThePirateFugues */
public class ThePirateFugues extends ToolbarFrame {
  public static final ResourceLocator RESOURCE_LOCATOR = //
      new ResourceLocator(HomeDirectory.file(".datahaki", "piratefugues"));
  List<String> recent = manager.getListString("RecentTags", "", ",");
  final PirateLogo pirateLogo = new PirateLogo();
  SplitTagSelector splitTagSelector = new SplitTagSelector(true) { // TODO TPF receive imported/created notification
    @Override
    public void selectionPerformed(Tag tag) {
      openAction();
    }
  };
  JButton jButtonOpen = ComponentFactory.getJButton("icon.ppd.gif", "open score");

  private ThePirateFugues() {
    jFrame.setIconImage(ComponentFactory.getIcon("icon32/tpf" + (SpecialDate.isChristmas() ? "c" : "") + ".png").getImage());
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
          TagSelectorMenu.createJButton(tagSelector, Composer.values(), Musedata.values()), //
          PirateMenu.createJButton(tagSelector, recent));
    }
    {
      splitTagSelector.spinnerLabel.addSpinnerListener(tag -> {
        if (GlobalSwitch.GLOBAL.singleScoreMode)
          openAction();
      });
      jToolBar.add(splitTagSelector.getJComponent());
      try {
        splitTagSelector.setSelectedTag(Tag.fromString(manager.getString("Tag", "")));
      } catch (Exception myException) {
        myException.printStackTrace();
      }
    }
    {
      jButtonOpen.setToolTipText("open score");
      jButtonOpen.setBackground(Color.gray);
      jButtonOpen.addActionListener(actionEvent -> openAction());
      JButton jButton = GlobalInfoMenu.createJButton2();
      StandardMenu.bind(jButton, () -> new GlobalInfoMenu());
      createColumn( //
          jButton, // GlobalInfoMenu.createJButton()
          jButtonOpen);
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
    createColumn(jButtonExit, GlobalSwitchMenu.createJButton());
    jFrame.setAlwaysOnTop(GlobalSwitch.GLOBAL.rootAlwaysOnTop);
    // GlobalSwitch.rootAlwaysOnTop.subscriberList.add(myBoolean -> jFrame.setAlwaysOnTop(myBoolean));
    jFrame.setTransferHandler(new TransferHandlerImport());
    WindowClosed.runs(jFrame, () -> ThePirateFugues.RESOURCE_LOCATOR.trySave(GlobalSwitch.GLOBAL));
    jFrame.setVisible(true);
    try {
      Thread.sleep(2000);
      SplashScreen.hide();
    } catch (Exception myException) {
      myException.printStackTrace();
    }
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
              public void save(Tag myTag) {
                if (myBoolean) {
                  splitTagSelector.setSelectedTag(myTag);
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

  @Override
  public int getWidth() {
    return 789 + 53 - 20;
  }

  @Override
  public void protected_shutdown() {
    {
      Tag myTag = splitTagSelector.getSelectedTag();
      if (myTag != null)
        manager.setProperty("Tag", myTag.toString());
    }
    manager.setProperty("RecentTags", "" + recent.subList(0, Math.min(recent.size(), 20)));
    // ---
    HcSvntDracones.closeAllScoreModels();
    // ---
    HcSvntDracones.shutdownPeripherals();
  }

  public static void main(String[] myStrings) throws IOException {
    if (FileBlock.of(HomeDirectory.file(), ThePirateFugues.class.getSimpleName(), true))
      return;
    // BuildInfo.INSTANCE.getTimestamp();
    ReflectionMarkers.INSTANCE.enableDebugPrint();
    LookAndFeels.LIGHT.updateComponentTreeUI();
    Local.getInstance();
    // ---
    TagModel.deleteInvalidProperties(true);
    // ---
    CanonBuilder.manifestAll();
    // ---
    if (DesignThemes.values().isEmpty())
      DesignThemeBuilder.manifestAll();
    // ---
    if (GlobalSwitch.GLOBAL.splashScreenNul)
      SplashScreen.create("icon32/blank.png", new File("get/img/cover/splash_blue.jpg"));
    // SplashScreen.setText("setup...");
    // MidiLocal.getInstance().configure();
    HcSvntDracones.thePirateFugues = new ThePirateFugues();
  }
}
// 529 505 492 466 417 300 344 435 405 436 297 302 317 301 293 289 260 231 -> 221
