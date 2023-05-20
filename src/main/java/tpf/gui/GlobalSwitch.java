// code by jph
package tpf.gui;

import java.io.File;

import sys.DesktopHelper;
import sys.Manager;
import tpf.Local;
import tpf.eng.sub.GlobalSwitchSubscriber;
import tpf.eng.sub.SubscriberList;

// icon not used
// ObjProp: list of booleans
public enum GlobalSwitch {
  splashScreenNul(null, "hide splash screen at startup"), //
  rootAlwaysOnTop("icon.lko.gif", "main window always on top of desktop"), //
  singleScoreMode("icon.sun.png", "single score browse mode"), //
  renderQualityLo(null, "less quality but faster rendering"), //
  saveRenderAsJpg("icon.sht.png", "use jpg as image file format instead of png"), //
  firstMeasureOne("icon.1.gif", "start counting measures from 1 instead of 0"), //
  firstChannelOne("icon.1.gif", "midi channels range from 1 or 16, instead of 0 to 15"), //
  cacheMuseScores(null, "cache scores from database for faster loading"), //
  hideExportGui(null, "don't show export options dialog"), //
  bypassShowFiles(null, "don't navigate to created files in folders"), //
  incompleteFonts(null, "accept notation fonts with incomplete charset"), //
  disableGitUsage(null, "don't use git repository; don't keep undo history"), //
  debugFeaturesOn(null, "visualize more data structures, and route through extra checks for validation"), //
  ;

  // final ImageIcon myImageIcon;
  final String description;
  private boolean myBoolean;
  // ---
  public SubscriberList<GlobalSwitchSubscriber> subscriberList = new SubscriberList<>();

  private GlobalSwitch(String icon, String toolTip) {
    // myImageIcon = ComponentFactory.getIcon(myIcon);
    this.description = toolTip;
    Manager manager = Local.getInstance().getUserManager(GlobalSwitch.class);
    myBoolean = manager.getBoolean(toString(), myBoolean);
  }

  public void setBoolean(boolean myBoolean) {
    this.myBoolean = myBoolean;
    Manager manager = Local.getInstance().getUserManager(GlobalSwitch.class);
    manager.setProperty(toString(), "" + myBoolean);
    manager.manifest();
    // ---
    subscriberList.forEach(myGlobalSwitchSubscriber -> myGlobalSwitchSubscriber.switchTo(myBoolean));
  }

  public void toggle() {
    setBoolean(!isSelected());
  }

  public boolean isSelected() {
    return myBoolean;
  }

  /** @param myFile intended to open in explorer window while selected */
  public static void navigateTo(final File myFile) {
    if (!bypassShowFiles.myBoolean)
      DesktopHelper.navigateTo(myFile);
  }

  /** can be used to open folders in explorer (without selecting any specific file in the folder)
   * 
   * @param myFile */
  public static void open(final File myFile) {
    if (!bypassShowFiles.myBoolean)
      DesktopHelper.open(myFile);
  }
}
