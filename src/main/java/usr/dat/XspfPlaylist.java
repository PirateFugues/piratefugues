// code by jph
package usr.dat;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import javax.swing.ImageIcon;

import sys.gui.ComponentFactory;
import tpf.cfg.GlobalSwitch;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.Overview;
import tpf.dep.Score;

public abstract class XspfPlaylist extends Overview {
  static final Charset charset = StandardCharsets.UTF_8;
  // ---
  final File myFile;
  Writer myWriter;

  /** @param myFile xml */
  public XspfPlaylist(File myFile) throws Exception {
    this.myFile = myFile;
    OutputStream myOutputStream = new FileOutputStream(myFile);
    OutputStreamWriter myOutputStreamWriter = new OutputStreamWriter(myOutputStream, charset);
    myWriter = new BufferedWriter(myOutputStreamWriter); // new FileWriter(myFile)
    writeln("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
    writeln("<playlist version=\"1\" xmlns=\"http://xspf.org/ns/0/\">");
  }

  public abstract String location(Tag myTag);

  public abstract String appendix();

  @Override
  public void start(int total) {
    writeln("<trackList>");
  }

  @Override
  public void visit(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    if (myScore != null) {
      writeln("<track>");
      writeln(" <location>" + location(myTag) + "/" + myTag.title + appendix() + ".mp3</location>");
      writeln(" <creator>" + myScore.comment + "</creator>");
      writeln(" <album>" + myTag.musedata.getDescription("") + "</album>");
      writeln(" <title>" + myScore.title + "</title>");
      writeln("</track>");
    }
  }

  private void writeln(String myString) {
    try {
      myWriter.write(myString + "\n");
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  @Override
  protected void close() {
    try {
      writeln("</trackList>");
      writeln("</playlist>");
      myWriter.close();
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  @Override
  public ImageIcon getImageIcon() {
    return ComponentFactory.getIcon("icon.xspf.png");
  }

  @Override
  public String getToolTipText() {
    return "XML playlist compliant to XSPF";
  }

  @Override
  protected void openAction() {
    GlobalSwitch.navigateTo(myFile);
  }
}
