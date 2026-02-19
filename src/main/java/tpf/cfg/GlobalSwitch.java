// code by jph
package tpf.cfg;

import java.io.File;
import java.util.Objects;

import ch.alpine.bridge.os.OperatingSystem;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldLabel;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import sys.DesktopHelper;

@ReflectionMarker
public class GlobalSwitch {
  public static final GlobalSwitch GLOBAL = LocalStatic.resourceLocator().tryLoad(new GlobalSwitch());
  // ---
  public File pianoteq;
  public File lame;
  // ---
  @FieldLabel("hide splash screen at startup")
  public Boolean showSplashScreen = true;
  @FieldLabel("main window always on top of desktop")
  public Boolean rootAlwaysOnTop = false;
  @FieldLabel("open score from last session")
  public Boolean openPreviousScore = false;
  @FieldLabel("single score browse mode")
  public Boolean singleScoreMode = false;
  @FieldLabel("use jpg as image file format instead of png")
  public Boolean saveRenderAsJpg = false;
  @FieldLabel("start counting measures from 1 instead of 0")
  public Boolean firstMeasureOne = false;
  @FieldClip(min = "0", max = "100000")
  @FieldSelectionArray({ "0", "300", "1000", "2000", "3000", "5000" })
  public Integer cacheMaxSize = 3000;
  @FieldLabel("don't show export options dialog")
  public Boolean hideExportGui = false;
  @FieldLabel("don't navigate to created files in folders")
  public Boolean bypassShowFiles = false;
  @FieldLabel("accept notation fonts with incomplete charset")
  public Boolean incompleteFonts = false;
  // @FieldLabel("don't use git repository; don't keep undo history")
  // public Boolean disableGitUsage = false;
  @FieldLabel("debug features")
  public Boolean debugFeaturesOn = false; // visualize more data structures, and route through extra checks for validation

  /** @param file intended to open in explorer window while selected */
  public static void navigateTo(File file) {
    if (!GLOBAL.bypassShowFiles && Objects.nonNull(file))
      OperatingSystem.get().navigateTo(file.toPath());
  }

  /** can be used to open folders in explorer (without selecting any specific file in the folder)
   * 
   * @param file */
  public static void open(File file) {
    if (!GLOBAL.bypassShowFiles)
      DesktopHelper.open(file.toPath());
  }
}
