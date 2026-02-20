// code by jph
package tpf.utl.ext;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import ch.alpine.sonata.scr.Score;
import sys.OperatingSystem;
import sys.ProcessManager;
import sys.dat.CharsetGerman;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.LocalStatic;

/** LAME 64bits version 3.99.5 (http://lame.sf.net) */
public class LameBatch extends AbstractBatch {
  public static final String quality_default = "-V5"; // "-V5"

  @Override
  public Optional<File> getExecutableFile() {
    return Optional.ofNullable(GlobalSwitch.GLOBAL.lame).filter(File::isFile);
  }

  public String version() {
    ProcessManager processManager = new ProcessManager(new ProcessBuilder(Arrays.asList(getExecutableFile().toString(), "--help")));
    try {
      Process process = processManager.executeSafeWaitFor(LocalStatic.INSTANCE.getProcessFile(LameBatch.class).toPath());
      try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
        return bufferedReader.lines().findFirst().get();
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
    return new ProcessBuilder(List.of( //
        getExecutableFile().toString(), //
        "--quiet", //
        myQuality.trim(), //
        "--tt", inQuotes(myScore.title), //
        "--ta", inQuotes(myScore.comment), //
        myString + ".wav", //
        myString + ".mp3" //
    ));
  }

  static String inQuotes(String string) {
    string = CharsetGerman.to7bit(string);
    return OperatingSystem.isWindows() //
        ? '\"' + string.replace("\"", "''") + '\"'
        : string;
  }
}
