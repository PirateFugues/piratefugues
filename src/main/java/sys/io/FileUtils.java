// code by jph
package sys.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.Arrays;

import ch.alpine.tensor.ext.DeleteDirectory;

public enum FileUtils {
  ;
  public static boolean isIdentical(File file, File dest) throws FileNotFoundException, IOException {
    return Arrays.equals(BinaryFile.read(dest), BinaryFile.read(file));
  }

  public static boolean copyFileIfDifferent(File file, File dest) throws IOException {
    if (dest.exists() && isIdentical(file, dest))
      return false;
    // ---
    // code modified from StackOverflow
    if (!dest.exists())
      dest.createNewFile();
    try (FileInputStream fileInputStream = new FileInputStream(file)) {
      try (FileChannel fileChannel = fileInputStream.getChannel()) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(dest)) {
          fileOutputStream.getChannel().transferFrom(fileChannel, 0, fileChannel.size());
        }
      }
    }
    return true;
  }

  public static void rigorousTransfer(File file, File dest, int max_depth, int max_count) throws IOException {
    if (!file.getName().equalsIgnoreCase(dest.getName()))
      throw new RuntimeException();
    if (!file.exists())
      throw new RuntimeException("source " + file + " does not exist");
    // ---
    DeleteDirectory.of(dest, max_depth, max_count);
    copyRecursively(file, dest.getParentFile());
  }

  private static void copyRecursively(File file, File dest) throws FileNotFoundException, IOException {
    if (file.isDirectory()) {
      File mySubDst = new File(dest, file.getName());
      mySubDst.mkdirs(); // act of creation
      for (File entry : file.listFiles())
        copyRecursively(entry, mySubDst); // proceed on level up
    } else
      BinaryFile.write(new File(dest, file.getName()), BinaryFile.read(file)); // act of creation
  }
}
