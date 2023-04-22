// code by jph
package tpf.utl.ext;

import java.io.File;

public abstract class AbstractBatch {
  public abstract File getExecutableFile();

  public final boolean isAvailable() {
    return getExecutableFile().exists();
  }

  @Deprecated
  public final String getExecutable() {
    return getExecutableFile().toString();
  }
  // public static void process(File myBatchFile) {
  // try {
  // File myDirectory = myBatchFile.getParentFile();
  // // run process
  // ProcessBuilder myProcessBuilder = new ProcessBuilder(myBatchFile.getAbsolutePath());
  // // myProcessBuilder.redirectOutput(new File(...));
  // // myProcessBuilder.redirectError(myFilename.withExtension("log"));
  // myProcessBuilder.directory(myDirectory);
  // long myLong = System.nanoTime();
  // Process myProcess = myProcessBuilder.start();
  // myProcess.waitFor();
  // myLong = System.nanoTime() - myLong;
  // // System.out.println(String.format("lilypond processed '" + myFilename.myTitle + "' in %.2f sec.", myLong * 1e-9));
  // } catch (Exception myException) {
  // myException.printStackTrace();
  // }
  // }
}
