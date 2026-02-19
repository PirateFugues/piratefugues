// code by jph
package usr.pub.dig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import ch.alpine.tensor.ext.PathName;
import tpf.utl.ext.LameBatch;

class DigitalUtils {
  public static final File root_hi = new File("/media/datahaki/data/djtascha_de", "digitization\\_mp3_hi");
  public static final File root = new File("/media/datahaki/data/djtascha_de", "digitization");

  static void appendBatch(StringBuilder myStringBuilder, String myQuality, String src, String dst) {
    myStringBuilder.append('\"' + new LameBatch().getExecutable() + '\"');
    myStringBuilder.append(" --quiet");
    myStringBuilder.append(" " + myQuality.trim());
    myStringBuilder.append(" " + src);
    myStringBuilder.append(" " + dst);
    myStringBuilder.append("\n");
  }

  public static void mp3_convert() {
    for (File myFile : root_hi.listFiles()) {
      // System.out.println(myFile);
      StringBuilder myStringBuilder = new StringBuilder();
      appendBatch(myStringBuilder, "-V6", //
          "_mp3_hi/" + myFile.getName(), //
          "mp3/" + PathName.of(myFile.toPath()).withExtension("mp3").getFileName());
      // LameBatch.process(myBatchFile);
      File myBatchFile = new File(root, "convert.bat");
      try {
        Files.write(myBatchFile.toPath(), myStringBuilder.toString().getBytes());
      } catch (IOException e) {
        e.printStackTrace();
      }
      if (!new File(root, "mp3/" + myFile.getName()).exists()) {
        System.out.println("" + myFile.getName());
        // AbstractBatch.process(myBatchFile);
      }
    }
  }
}
