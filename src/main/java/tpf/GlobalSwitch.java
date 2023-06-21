// code by jph
package tpf;

import java.io.File;

import ch.alpine.bridge.ref.ann.FieldLabel;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import sys.DesktopHelper;

@ReflectionMarker
public class GlobalSwitch {
  public static final GlobalSwitch GLOBAL = LocalStatic.INSTANCE.resourceLocator.tryLoad(new GlobalSwitch());
  // ---
  @FieldLabel("hide splash screen at startup")
  public Boolean splashScreenNul = false;
  @FieldLabel("main window always on top of desktop")
  public Boolean rootAlwaysOnTop = false;
  @FieldLabel("single score browse mode")
  public Boolean singleScoreMode = false;
  @FieldLabel("use jpg as image file format instead of png")
  public Boolean saveRenderAsJpg = false;
  @FieldLabel("start counting measures from 1 instead of 0")
  public Boolean firstMeasureOne = false;
  @FieldLabel("midi channels range from 1 or 16, instead of 0 to 15")
  public Boolean firstChannelOne = false;
  @FieldLabel("cache scores from database for faster loading")
  public Boolean cacheMuseScores = false;
  @FieldLabel("don't show export options dialog")
  public Boolean hideExportGui = false;
  @FieldLabel("don't navigate to created files in folders")
  public Boolean bypassShowFiles = false;
  @FieldLabel("accept notation fonts with incomplete charset")
  public Boolean incompleteFonts = false;
  @FieldLabel("don't use git repository; don't keep undo history")
  public Boolean disableGitUsage = false;
  @FieldLabel("visualize more data structures, and route through extra checks for validation")
  public Boolean debugFeaturesOn = false;

  /** @param myFile intended to open in explorer window while selected */
  public static void navigateTo(final File myFile) {
    if (!GLOBAL.bypassShowFiles)
      DesktopHelper.navigateTo(myFile);
  }

  /** can be used to open folders in explorer (without selecting any specific file in the folder)
   * 
   * @param myFile */
  public static void open(final File myFile) {
    if (!GLOBAL.bypassShowFiles)
      DesktopHelper.open(myFile);
  }
}
