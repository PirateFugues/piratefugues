// code by jph
package usr.dat.jrp;

import java.io.File;
import java.net.URL;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

class JosquinDownload {
  File put;
  String format;
  String ext;

  void setTargetMusedata() {
    format = "musedata";
    ext = "md";
    put = new File(JosquinProject.root, format);
  }

  void setTargetHumdrum() {
    format = "humdrum";
    ext = "krn";
    put = new File(JosquinProject.root, format);
  }

  void setTargetMei() {
    format = "mei";
    ext = "mei";
    put = new File(JosquinProject.root, format);
  }

  void setTargetMusicXml() {
    format = "musicxml";
    ext = "xml";
    put = new File(JosquinProject.root, format);
  }

  void setTargetNoEdit() {
    format = "notationNoEditText";
    ext = "pdf";
    put = new File(JosquinProject.root, format);
  }

  void setTargetEdit() {
    format = "notationEditText";
    ext = "pdf";
    put = new File(JosquinProject.root, format);
  }

  void setTargetMp3() {
    format = "mp3";
    ext = "mp3";
    put = new File(JosquinProject.root, format);
  }

  private void download(String myId, File dst) {
    try {
      System.out.print("download " + myId);
      URL myURL;
      myURL = new URL("http://josquin.stanford.edu/data?a=" + format + "&f=" + myId); // Ano1001a
      // myUR new URL("http://josquin.stanford.edu/data?a=musedata&f=Agr1001a");
      Path myPath = FileSystems.getDefault().getPath(dst.getPath());
      Files.copy(myURL.openStream(), myPath, StandardCopyOption.REPLACE_EXISTING);
      System.out.println(" done.");
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  private void tryDownload(File myFile) {
    String name = JosquinIterator.getId(myFile);
    File dst = new File(put, name + "." + ext);
    if (!dst.exists()) {
      System.out.println(dst.getAbsolutePath());
      download(name, dst);
    }
  }

  public static void main(String[] args) {
    JosquinDownload myJosquinDownload = new JosquinDownload();
    myJosquinDownload.setTargetNoEdit();
    JosquinIterator.browseAll(myJosquinDownload::tryDownload);
    myJosquinDownload.setTargetMusicXml();
    JosquinIterator.browseAll(myJosquinDownload::tryDownload);
    myJosquinDownload.setTargetHumdrum();
    JosquinIterator.browseAll(myJosquinDownload::tryDownload);
    myJosquinDownload.setTargetMp3();
    JosquinIterator.browseAll(myJosquinDownload::tryDownload);
    myJosquinDownload.setTargetMei();
    JosquinIterator.browseAll(myJosquinDownload::tryDownload);
    myJosquinDownload.setTargetEdit();
    JosquinIterator.browseAll(myJosquinDownload::tryDownload);
  }
}
