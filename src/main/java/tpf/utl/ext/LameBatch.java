// code by jph
package tpf.utl.ext;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Arrays;

import sys.OperatingSystem;
import sys.ProcessManager;
import sys.dat.CharsetGerman;
import tpf.Local;
import tpf.LocalItem;
import tpf.eng.mus.Score;

/** LAME 64bits version 3.99.5 (http://lame.sf.net) */
public class LameBatch extends AbstractBatch {
  public static final String quality_default = "-V5"; // "-V5"

  @Override
  public File getExecutableFile() {
    return Local.getInstance().getFile(LocalItem.Lame);
  }

  public String version() {
    ProcessManager processManager = new ProcessManager(new ProcessBuilder(Arrays.asList(getExecutableFile().toString(), "--help")));
    try {
      Process process = processManager.executeSafeWaitFor(Local.getInstance().getProcessFile(LameBatch.class));
      try (BufferedReader myBufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
        return myBufferedReader.lines().findFirst().get();
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return null;
  }

  /** @param myQuality, for instance "-V5"
   * @param myString
   * @param myScore determines ID3 tag if not-null */
  public ProcessBuilder getProcessBuilder(String myQuality, String myString, Score myScore) {
    return new ProcessBuilder(Arrays.asList( //
        getExecutableFile().toString(), //
        "--quiet", //
        myQuality.trim(), //
        "--tt", inQuotes(myScore.title), //
        "--ta", inQuotes(myScore.comment), //
        myString + ".wav", //
        myString + ".mp3" //
    ));
  }

  static String inQuotes(String myString) {
    myString = CharsetGerman.to7bit(myString);
    switch (OperatingSystem.TYPE) {
    case WINDOWS:
      return '\"' + myString.replace("\"", "''") + '\"';
    default:
      break;
    }
    return myString;
  }
}
