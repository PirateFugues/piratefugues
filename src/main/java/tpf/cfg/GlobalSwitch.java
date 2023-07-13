// code by jph
package tpf.cfg;

import java.io.File;
import java.util.List;
import java.util.Objects;

import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldLabel;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import sys.DesktopHelper;

@ReflectionMarker
public class GlobalSwitch {
  public static final GlobalSwitch GLOBAL = LocalStatic.resourceLocator().tryLoad(new GlobalSwitch());
  // ---
  public final ScoreDirectory database = new ScoreDirectory();
  public final ScoreDirectory scores = new ScoreDirectory();
  // ---
  public final MidiDevSelection midiPutSelection = new MidiDevSelection(true);
  public final MidiDevSelection midiGetSelection = new MidiDevSelection(false);
  // ---
  public File lilypond;
  // ---
  public File git;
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
  @FieldSelectionArray({ "300", "1000", "2000", "3000", "5000" })
  public Integer cacheMaxSize = 3000;
  @FieldLabel("don't show export options dialog")
  public Boolean hideExportGui = false;
  @FieldLabel("don't navigate to created files in folders")
  public Boolean bypassShowFiles = false;
  @FieldLabel("accept notation fonts with incomplete charset")
  public Boolean incompleteFonts = false;
  @FieldLabel("don't use git repository; don't keep undo history")
  public Boolean disableGitUsage = false;
  @FieldLabel("debug features")
  public Boolean debugFeaturesOn = false; // visualize more data structures, and route through extra checks for validation

  /** @param file intended to open in explorer window while selected */
  public static void navigateTo(File file) {
    if (!GLOBAL.bypassShowFiles && Objects.nonNull(file))
      DesktopHelper.navigateTo(file);
  }

  /** can be used to open folders in explorer (without selecting any specific file in the folder)
   * 
   * @param file */
  public static void open(File file) {
    if (!GLOBAL.bypassShowFiles)
      DesktopHelper.open(file);
  }

  public boolean isValid() {
    return database.isValid() //
        && scores.isValid(); //
  }

  public List<File> getDataRoots() {
    return List.of(database.directory, scores.directory);
  }

  public static boolean check() {
    if (!GLOBAL.isValid())
      DialogFieldsEditor.show(null, GLOBAL, null, true, LocalStatic.resourceLocator()::trySave);
    return GLOBAL.isValid();
  }
}
