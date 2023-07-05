// code by jph
package tpf.utl.ext;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import ch.alpine.tensor.ext.FileNameJoin;
import sys.ProcessManager;
import tmp.ManagerOp;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;
import tpf.mid.vst.PianoteqPreset;

// pianoteq command line to convert midi:
// on windows
// "c:\Program Files\Modartt\Pianoteq\Pianoteq.exe" --midi filename.mid --wav filename.wav --preset "C3 Solo Recording" --rate 44100
/** Pianoteq version 5.7.1/20160608 -- http://www.pianoteq.com
 * Copyright (c) 2016 Modartt.
 * Options from command-line:
 * --help : show this help, and quit
 * --version : show current version number and date, and quit
 * --no-prefs : start Pianoteq without using any saved preference
 * --no-audio-prefs : start Pianoteq with a clean audio/midi configuration
 * --prefs FILENAME : stores the preferences in the specified file
 * --fxp FILENAME : load an FXP file on startup
 * --preset NAME : load a preset on startup
 * --list-presets : display the list of all presets
 * --midimapping NAME: load a midimapping preset on startup
 * --midi FILENAME : load a midi file
 * --wav FILENAME : export midi file as wav, and quit
 * --rate FREQ : change the sample rate for the exported wav
 * --bit-depth D : change the bit-depth for the exported wav (16,24 or 32)
 * --dither ON/OFF : turn dithering when exporting on or off
 * --mono : export the wav file as mono
 * --headless : do not show the graphical interface
 * --fullscreen : start in fullscreen mode
 * --play : immediately start playing the midi file
 * --play-and-quit : start playing the midi file, and quit when it ends
 * Example of use: Pianoteq --preset "U4 Small" --midi foo.mid --wav foo.wav */
public class Pianoteq {
  // ---
  public static File getExecutableFile() {
    return GlobalSwitch.GLOBAL.pianoteq;
  }

  public static boolean isAvailable() {
    return getExecutableFile().exists();
  }

  public static List<String> getPresets() {
    File file = FileNameJoin.of("get", "properties", Pianoteq.class.getName() + ".properties");
    try {
      return ManagerOp.lines(file);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return List.of();
  }

  static String getExecutable() {
    return getExecutableFile().toString();
  }

  public static String version() {
    ProcessManager myProcessManager = new ProcessManager(new ProcessBuilder(Arrays.asList(getExecutable(), "--version")));
    try {
      Process myProcess = myProcessManager.executeSafeWaitFor(LocalStatic.getProcessFile(Pianoteq.class));
      String string = null;
      try (BufferedReader myBufferedReader = new BufferedReader(new InputStreamReader(myProcess.getInputStream()))) {
        string = myBufferedReader.lines().findFirst().get();
      }
      int index = string.indexOf("--");
      return string.substring(0, index).trim();
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return null;
  }

  /** only works under Linux */
  public List<String> list_presets() throws Exception {
    ProcessManager myProcessManager = new ProcessManager(new ProcessBuilder(getExecutable(), "--list-presets"));
    Process myProcess = myProcessManager.executeSafeWaitFor(LocalStatic.getProcessFile(getClass()));
    try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(myProcess.getInputStream()))) {
      return bufferedReader.lines().collect(Collectors.toList());
    }
  }

  // public void headless() throws Exception {
  // ProcessManager myProcessManager = new ProcessManager(new ProcessBuilder(getExecutable(), "--headless"));
  // File myFile = new File(Local.getInstance().getBranch(LocalItem.Transient, "process"), getClass().getSimpleName() + ".all");
  // myProcessManager.executeSafe(myFile);
  // }
  public void manifestPresets() throws Exception {
    // manager.execute.clear();
    // manager.execute.addAll(list_presets());
    // manager.manifest();
  }

  /** @param myFile in midi format
   * @param myPianoteqPreset (without quotes)
   * @param myString title of wav file without extension
   * @return */
  public ProcessBuilder midi2wav(File myFile, PianoteqPreset myPianoteqPreset, String myString) {
    return new ProcessBuilder( //
        getExecutable(), //
        "--preset", '\"' + myPianoteqPreset.preset + '\"', //
        "--rate", "" + myPianoteqPreset.rate, //
        "--midi", myFile.getName(), //
        "--wav", myString + ".wav" //
    );
  }

  public ProcessBuilder headless() {
    return new ProcessBuilder(getExecutable(), "--headless");
  }

  public static void main(String[] args) throws Exception {
    System.out.println(version());
    new Pianoteq().list_presets().forEach(System.out::println);
    new Pianoteq().manifestPresets();
  }
}
