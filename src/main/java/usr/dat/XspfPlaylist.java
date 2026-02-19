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

import ch.alpine.sonata.scr.Score;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.sum.Overview;
import tpf.gui.ComponentFactory;

public abstract class XspfPlaylist extends Overview {
  static final Charset charset = StandardCharsets.UTF_8;
  // ---
  final File file;
  Writer myWriter;

  /** @param file xml */
  public XspfPlaylist(File file) throws Exception {
    this.file = file;
    OutputStream myOutputStream = new FileOutputStream(file);
    OutputStreamWriter myOutputStreamWriter = new OutputStreamWriter(myOutputStream, charset);
    myWriter = new BufferedWriter(myOutputStreamWriter); // new FileWriter(myFile)
    writeln("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
    writeln("<playlist version=\"1\" xmlns=\"http://xspf.org/ns/0/\">");
  }

  public abstract String location(Tag tag);

  public abstract String appendix();

  @Override
  public void beforeAll(int total) {
    writeln("<trackList>");
  }

  @Override
  public void visit(Tag tag) {
    Score score = TagIO.read(tag);
    if (score != null) {
      writeln("<track>");
      writeln(" <location>" + location(tag) + "/" + tag.title + appendix() + ".mp3</location>");
      writeln(" <creator>" + score.comment + "</creator>");
      writeln(" <album>" + tag.musedata.getDescription("") + "</album>");
      writeln(" <title>" + score.title + "</title>");
      writeln("</track>");
    }
  }

  private void writeln(String string) {
    try {
      myWriter.write(string + "\n");
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  @Override
  protected void close() {
    try {
      writeln("</trackList>");
      writeln("</playlist>");
      myWriter.close();
    } catch (Exception exception) {
      exception.printStackTrace();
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
    GlobalSwitch.navigateTo(file);
  }
}
