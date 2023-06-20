// code by jph
package usr.dat.ttf;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import ch.alpine.bridge.awt.RenderQuality;
import sys.DesktopHelper;
import sys.col.Colors;
import sys.dat.BivariateMap;
import sys.gui.GlyphLayout2;
import tpf.Local;
import tpf.LocalItem;
import tpf.gui.ttf.LilypondFont;
import tpf.gui.ttf.NotationFont;
import tpf.gui.ttf.NotationFonts;

class LilypondFontPane<Type extends NotationFont> {
  final File root = Local.getInstance().dumpOf(getClass());
  NotationFont emmentaler = NotationFonts.getDefault();
  final List<Type> myNotationFonts;
  final List<List<String>> myPairs = new LinkedList<>();
  // ---
  String apx = "hi"; // lores
  int fontsize = 100; // 40
  int textsize = 28; // 16
  int margin_y = 200; // 100
  // ---
  final int xmin = 20;
  final int margin_x = 0;
  final Color lineColor = Colors.progressBar; // alpha192(Color.green);

  LilypondFontPane(List<Type> myList) {
    this.myNotationFonts = myList;
    // ---
    // used in the blog post:
    // myPairs.add(Arrays.asList("rests", "0", "7"));
    // myPairs.add(Arrays.asList("accidentals", "sharp", "flatflat.slash"));
    // myPairs.add(Arrays.asList("scripts", "ufermata", "varcoda"));
    // myPairs.add(Arrays.asList("scripts", "rcomma", "snappizzicato"));
    // myPairs.add(Arrays.asList("clefs", "C", "G_change"));
    // myPairs.add(Arrays.asList("noteheads", "uM2", "s2"));
    // myPairs.add(Arrays.asList("timesig", "C44", "C22"));
    // myPairs.add(Arrays.asList("flags", "u3", "d7"));
    // myPairs.add(Arrays.asList("pedal", "*", "e"));
    // ---
    // used in the reply to robert:
    myPairs.add(Arrays.asList("noteheads", "sM1neomensural", "s2neomensural"));
  }

  void carryOut() {
    {
      apx = "hi"; // lores
      fontsize = 100; // 40
      textsize = 28; // 16
      margin_y = 200; // 100
      myPairs.forEach(this::listGlyphs);
    }
    {
      apx = "lo"; // lores
      fontsize = 40; // 40
      textsize = 16; // 16
      margin_y = 100; // 100
      myPairs.forEach(this::listGlyphs);
    }
  }

  void listGlyphs(List<String> myTriple) {
    final String prefix = myTriple.get(0) + ".";
    // System.out.println("--- " + prefix);
    List<String> myList = getGlyphs(myTriple);
    // ---
    BivariateMap<Type, String, Rectangle2D> myBivariateMap = new BivariateMap<>(new Rectangle2D.Double());
    for (Type myType : myNotationFonts) {
      Font myFont = myType.withSize(fontsize);
      for (String myString : myList) {
        String key = prefix + myString;
        if (myType.svgFontIndex().hasGlyphName(key)) {
          String myDraw = myType.svgFontIndex().getGlyphName(key).string;
          myBivariateMap.put(myType, myString, GlyphLayout2.getBounds(myFont, myDraw));
        } else {
          myBivariateMap.put(myType, myString, new Rectangle2D.Double());
        }
      }
    }
    myMapX = new LinkedHashMap<>();
    for (Type myType : myNotationFonts) {
      Rectangle2D union = myBivariateMap.getRowMap(myType).values().stream() //
          .reduce(new Rectangle2D.Double(), (a, b) -> a.createUnion(b));
      myMapX.put(myType, union);
    }
    myMapY = new LinkedHashMap<>();
    for (String myString : myList) {
      Rectangle2D union = myBivariateMap.getColumnMap(myString).values().stream() //
          .reduce(new Rectangle2D.Double(), (a, b) -> a.createUnion(b));
      myMapY.put(myString, union);
    }
    Dimension myDimension = getDimension();
    BufferedImage myBufferedImage = new BufferedImage(myDimension.width, myDimension.height, BufferedImage.TYPE_INT_ARGB);
    {
      Graphics2D myGraphics = (Graphics2D) myBufferedImage.getGraphics();
      myGraphics.setColor(Color.WHITE);
      myGraphics.fillRect(0, 0, myDimension.width, myDimension.height);
      RenderQuality.setQuality(myGraphics);
      myGraphics.setFont(new Font(Font.DIALOG, Font.PLAIN, textsize));
      myGraphics.setColor(Color.darkGray);
      for (Type myType : myNotationFonts) {
        Point2D myPoint = getPointWithout(myType, null);
        AffineTransform myAffineTransform = myGraphics.getTransform();
        myGraphics.rotate(-Math.PI / 2);
        myGraphics.setColor(Color.gray);
        myGraphics.drawString("" + myType.toString(), -margin_y + 2, (float) myPoint.getX() + textsize);
        // ---
        myGraphics.setTransform(myAffineTransform);
        myGraphics.setColor(lineColor);
        myPoint = getPoint(myType, null);
        int pix = (int) myPoint.getX();
        myGraphics.drawLine(pix, margin_y, pix, myDimension.height);
      }
      for (String myString : myList) {
        Point2D myPoint = getPoint(null, myString);
        myGraphics.setColor(lineColor);
        int piy = (int) myPoint.getY();
        myGraphics.drawLine(0, piy, myDimension.width, piy);
      }
      for (Type myType : myNotationFonts) {
        Font myFont = myType.withSize(fontsize);
        myGraphics.setFont(myFont);
        for (String myString : myList) {
          Point2D myPoint = getPoint(myType, myString);
          myGraphics.setColor(Colors.withAlpha(Color.BLACK, 192));
          String key = prefix + myString;
          if (myType.svgFontIndex().hasGlyphName(key)) {
            String myDraw = myType.svgFontIndex().getGlyphName(key).string;
            myGraphics.drawString("" + myDraw, (float) myPoint.getX(), (float) myPoint.getY());
          }
        }
      }
    }
    try {
      File myFile = new File(root, apx + "res_" + prefix + myTriple.get(1).substring(0, 0) + "" + myTriple.get(2) + ".png");
      ImageIO.write(myBufferedImage, "png", myFile);
      System.out.println(" width " + myBufferedImage.getWidth() + " " + prefix);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  Map<Type, Rectangle2D> myMapX;
  Map<String, Rectangle2D> myMapY;

  private Point2D getPoint(Type myType, String myString) {
    double x = margin_x;
    {
      for (Type myF : myMapX.keySet()) {
        if (!myF.equals(myType)) {
          x += Math.max(myMapX.get(myF).getWidth(), xmin) + 1;
        } else {
          x += -myMapX.get(myF).getX();
          break;
        }
      }
    }
    double y = margin_y;
    {
      for (String myS : myMapY.keySet()) {
        if (!myS.equals(myString)) {
          y += Math.max(myMapY.get(myS).getHeight(), textsize) + 1;
        } else {
          y += -myMapY.get(myS).getY();
          break;
        }
      }
    }
    return new Point2D.Double(x, y);
  }

  private Point2D getPointWithout(Type myType, String myString) {
    double x = margin_x;
    {
      for (Type myF : myMapX.keySet()) {
        if (!myF.equals(myType)) {
          x += Math.max(myMapX.get(myF).getWidth(), xmin) + 1;
        } else {
          break;
        }
      }
    }
    double y = margin_y;
    {
      for (String myS : myMapY.keySet()) {
        if (!myS.equals(myString)) {
          y += Math.max(myMapY.get(myS).getHeight(), textsize) + 1;
        } else {
          break;
        }
      }
    }
    return new Point2D.Double(x, y);
  }

  private Dimension getDimension() {
    double x = margin_x;
    {
      for (Type myF : myMapX.keySet())
        x += Math.max(myMapX.get(myF).getWidth(), xmin) + 1;
    }
    double y = margin_y;
    {
      for (String myS : myMapY.keySet())
        y += Math.max(myMapY.get(myS).getHeight(), textsize) + 1;
    }
    return new Dimension((int) Math.ceil(x), (int) Math.ceil(y));
  }

  List<String> getGlyphs(List<String> myTriple) {
    List<String> myKeys = emmentaler.svgFontIndex().getGlyphNameSet().stream().collect(Collectors.toList());
    String prefix = myTriple.get(0) + ".";
    int beg = myKeys.indexOf(prefix + myTriple.get(1));
    int end = myKeys.indexOf(prefix + myTriple.get(2));
    return myKeys.subList(beg, end + 1).stream() //
        .filter(myString -> myString.startsWith(prefix)) //
        .map(myString -> myString.substring(prefix.length())) //
        .collect(Collectors.toList());
  }

  public static void main(String[] args) throws Exception {
    List<LilypondFont> myList = NotationFonts.valuesLilypondFont();
    try {
      myList.add(new LilypondFont(new File(Local.getInstance().getBranch(LocalItem.USER, "notation-lilypond"), "incomplete/Gonville-20.all")));
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    LilypondFontPane<LilypondFont> myLilypondFontPane = new LilypondFontPane<>(myList);
    myLilypondFontPane.carryOut();
    DesktopHelper.open(myLilypondFontPane.root);
  }
}
