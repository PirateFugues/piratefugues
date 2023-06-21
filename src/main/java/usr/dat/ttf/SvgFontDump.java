// code by jph
package usr.dat.ttf;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedList;
import java.util.List;

import javax.imageio.ImageIO;

import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.io.HtmlUtf8;
import sys.DesktopHelper;
import sys.col.Colors;
import sys.gui.GlyphLayout2;
import sys.mat.IntRange;
import sys.svg.SvgFont;
import tpf.Local;
import tpf.gui.ttf.NotationFont;
import tpf.gui.ttf.NotationFonts;

class SvgFontDump {
  final SvgFont svgFont;
  final Font font;
  // ---
  public double margin = 0;
  public Color color = Color.BLACK; // Colors.label;

  public SvgFontDump(SvgFont svgFont, int fontsize) {
    this.svgFont = svgFont;
    font = svgFont.withSize(fontsize);
  }

  /** Lilypond Bug report Unicode Character 'ZERO WIDTH NON-JOINER' (U+200C) Unicode Character 'ZERO WIDTH JOINER' (U+200D)
   * 
   * @param myDir
   * @param myIntRange
   * @return */
  public List<Character> exportRange(File myDir, IntRange myIntRange) {
    List<Character> myList = new LinkedList<>();
    Rectangle2D myEmpty = new Rectangle2D.Double();
    for (int myInt : myIntRange) {
      char myChar = (char) myInt;
      if (svgFont.svgFontIndex().isMeaningful(myChar)) {
        final String myString = "" + myChar;
        Rectangle2D myRectangle2D = GlyphLayout2.getBounds(font, myString).getBounds2D();
        if (!myEmpty.equals(myRectangle2D))
          try {
            ImageIO.write(charImage(myString), "png", new File(myDir, String.format("%04x.png", (int) myChar)));
            myList.add(myChar);
          } catch (Exception myException) {
            myException.printStackTrace();
          }
      }
    }
    return myList;
  }

  private BufferedImage charImage(String myString) {
    final Rectangle2D rectangle2D = GlyphLayout2.getBounds(font, myString);
    Dimension dimension = new Dimension( //
        (int) Math.ceil(margin + rectangle2D.getWidth() + margin), //
        (int) Math.ceil(margin + rectangle2D.getHeight() + margin));
    BufferedImage bufferedImage = new BufferedImage(dimension.width, dimension.height, BufferedImage.TYPE_INT_ARGB); // BufferedImage.TYPE_BYTE_GRAY
    Graphics2D graphics = (Graphics2D) bufferedImage.getGraphics();
    RenderQuality.setQuality(graphics);
    // ---
    // coordinate system
    Point2D point2D = new Point2D.Double(margin - rectangle2D.getX(), margin - rectangle2D.getY());
    graphics.setColor(Colors.alpha128(Color.RED));
    graphics.draw(new Line2D.Double(point2D.getX(), margin, point2D.getX(), margin + rectangle2D.getHeight()));
    graphics.draw(new Line2D.Double(margin, point2D.getY(), margin + rectangle2D.getWidth(), point2D.getY()));
    // ---
    graphics.setColor(Colors.alpha192(color));
    graphics.setFont(font);
    graphics.drawString(myString, (float) point2D.getX(), (float) point2D.getY());
    return bufferedImage;
  }

  public static void main(String[] args) {
    // Gootville Bravura112 Bravura120
    NotationFont notationFont = NotationFonts.fromString("Bravura120").get();
    // System.out.println(myNotationFont);
    SvgFontDump svgFontDump = new SvgFontDump(notationFont, 64); // Bravura120
    File file = Local.GLOBAL._transient.massiveDumpOf(svgFontDump.getClass());
    // System.out.println(myFile);
    List<Character> list = svgFontDump.exportRange(file, new IntRange(256 * 256));
    {
      File myPage = new File(file, "listing1.html");
      try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(myPage)) {
        htmlUtf8.append("<table>");
        int count = 0;
        for (Character character : list) {
          if (count % 8 == 0)
            htmlUtf8.append("<tr>");
          char myChar = character.charValue();
          htmlUtf8.append(String.format("<td>%04x<td><img src='%04x.png'>\n", (int) myChar, (int) myChar));
          ++count;
        }
      }
    }
    {
      File myPage = new File(file, "listing2.html");
      try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(myPage)) {
        for (Character character : list) {
          char myChar = character.charValue();
          htmlUtf8.append(String.format("<img src='%04x.png' title='%04x'>\n", (int) myChar, (int) myChar));
        }
      }
    }
    DesktopHelper.open(file);
  }
}
