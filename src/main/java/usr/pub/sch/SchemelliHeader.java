// code by jph
package usr.pub.sch;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import ch.alpine.bridge.awt.RenderQuality;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.eng.mus.Score;
import tpf.gui.ttf.LyricsFont;
import tpf.gui.ttf.LyricsFonts;

class SchemelliHeader {
  public static final int baseline = 58; // 28
  public static final int plusbnot = 18; // 8
  public static final int webheight = 28 + 8;
  private static final int height = baseline + plusbnot;
  public static final Color color = Color.black; // Colors.label;
  // ---
  LyricsFont myLyricsFont;
  Font myFont;
  FontMetrics myFontMetrics;

  public SchemelliHeader() {
    // myLyricsFont = LyricsFont.valueOf("Mf Queen Leela");
    // myLyricsFont = LyricsFont.valueOf("Aquiline Two");
    // myLyricsFont = LyricsFont.valueOf("Breitkopf Fraktur");
    myLyricsFont = LyricsFonts.valueOf("Breitkopf Fraktur");
    // myLyricsFont = LyricsFont.valueOf("strassburg fraktur");
    // myLyricsFont = LyricsFont.valueOf("WiegelKurrent");
    BufferedImage myBufferedImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB); // BufferedImage.TYPE_BYTE_GRAY
    Graphics myGraphics = myBufferedImage.getGraphics();
    {
      Map<TextAttribute, Object> attributes = new HashMap<>();
      // attributes.put(TextAttribute.TRACKING, -0.06);
      attributes.put(TextAttribute.TRACKING, -0.02); // -0.02
      attributes.put(TextAttribute.SIZE, 80); // 40
      // attributes.put(TextAttribute.WEIGHT, TextAttribute.WEIGHT_BOLD);
      //
      myFont = myLyricsFont.deriveFont(Font.PLAIN, 80).deriveFont(attributes); // 40
    }
    // myFont = myLyricsFont.deriveFont(Font.BOLD, 40);
    myGraphics.setFont(myFont);
    myFontMetrics = myGraphics.getFontMetrics();
  }

  BufferedImage produce(String myString) {
    int marginx = 0;
    int width = myFontMetrics.stringWidth(myString);
    int totalwidth = width + 2 * marginx + 2;
    BufferedImage myBufferedImage = new BufferedImage(totalwidth, height, BufferedImage.TYPE_INT_ARGB); // BufferedImage.TYPE_BYTE_GRAY
    Graphics2D myGraphics = (Graphics2D) myBufferedImage.getGraphics();
    myGraphics.setColor(Color.white);
    myGraphics.fillRect(0, 0, totalwidth, height);
    RenderQuality.setQuality(myGraphics);
    myGraphics.setFont(myFont);
    myGraphics.setColor(color);
    myGraphics.drawString(myString, marginx, baseline);
    return myBufferedImage;
  }

  public static void main(String[] args) {
    SchemelliHeader mySchemelliHeader = new SchemelliHeader();
    // mySchemelliHeader.produce("Test me! This is Sparta.");
    try {
      final List<Tag> myList = SchemelliStats.smellis.getTagList();
      final File sub = new File(SchemelliHtml.root, "header2");
      StringBuilder myStringBuilder = new StringBuilder();
      for (Tag myTag : myList) {
        Score myScore = ScoreIO.read(myTag);
        BufferedImage myBufferedImage = mySchemelliHeader.produce(myScore.title);
        File myFile = new File(sub, myTag.title + ".png");
        ImageIO.write(myBufferedImage, "png", myFile);
        // Sam2P.appendBatch(myStringBuilder, myFile);
      }
      // System.out.println(myStringBuilder);
      Files.write(new File(sub, "convert.bat").toPath(), //
          myStringBuilder.toString().getBytes());
      // ---
      ImageIO.write(mySchemelliHeader.produce("Preface"), "png", new File(sub, "preface.png"));
      // ImageIO.write(mySchemelliHeader.produce("Index"), "png", new File(SchemelliHtml.root, "header/index.png"));
      ImageIO.write(mySchemelliHeader.produce("Contents"), "png", new File(sub, "contents.png"));
      ImageIO.write(mySchemelliHeader.produce("References"), "png", new File(sub, "references.png"));
      ImageIO.write(mySchemelliHeader.produce("Epilogue"), "png", new File(sub, "epilogue.png"));
      ImageIO.write(mySchemelliHeader.produce("Feedback"), "png", new File(sub, "feedback.png"));
      ImageIO.write(mySchemelliHeader.produce("Breitkopf Fraktur"), "png", new File(sub, "breitkopf-fraktur.png"));
      // ImageIO.write(mySchemelliHeader.produce("Chor"), "png", new File(SchemelliHtml.root, "images/inst.chor_large.png"));
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }
}
