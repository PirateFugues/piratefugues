// code by jph
package usr.pub.sch;

import java.awt.Color;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.bridge.io.HtmlUtf8;
import sys.io.FileUtils;
import sys.mat.IntRange;
import tpf.Local;
import tpf.LocalItem;
import tpf.Manager;
import tpf.dat.Canon;
import tpf.dat.Exports;
import tpf.dat.ManagerOp;
import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.eng.mus.LyricsFormatter;
import tpf.eng.mus.Score;
import tpf.gui.row.NumberRow;
import tpf.prj.bas.Condition;
import usr.dat.sum.CanonConstants;

class SchemelliHtml {
  static final List<String> choir = Arrays.asList("445", "471", "506");
  static final List<String> cembalo = Arrays.asList("452", "458");
  static final String inactiveColor = "<font color=\"#b0b0b0\">";
  // ---
  static final File root = new File("/media/datahaki/data/djtascha_de/schemellis-gesangbuch");
  // ---
  final NavigableMap<Tag, Score> myNavigableMap = new TreeMap<>();

  static String aHrefPage(String t, String l) {
    if (l == null)
      l = t;
    return "<a href='" + l + ".htm' target='main'><img src='header/" + t + ".png' height='18px' alt=\"" + t + "\"></a><br/>\n";
  }
  // final Manager manager = Local.getInstance().getUserManager(getClass());

  SchemelliHtml() {
    final Musedata musedata = SchemelliStats.smellis;
    final List<Tag> myList = musedata.getTagList();
    {
      for (Tag myTag : myList)
        myNavigableMap.put(myTag, ScoreIO.read(myTag));
    }
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(root, "menu.htm"))) {
      htmlUtf8.append("<body background='images/decorative.jpg'>\n");
      htmlUtf8.append("<style type=\"text/css\">a {text-decoration: none}</style>\n");
      htmlUtf8.append("<center>\n");
      htmlUtf8.append("<a href='cover.htm' target='main'><img src=\"images/top.png\" width=\"100%\"></a><br/>\n");
      htmlUtf8.append("<div style='height:5px;'></div>\n");
      htmlUtf8.append(aHrefPage("preface", null));
      htmlUtf8.append(aHrefPage("contents", null));
      htmlUtf8.append("<img src='images/trenner.png' width='100%'>\n");
      htmlUtf8.append("<div style='height:5px;'></div>\n");
      htmlUtf8.append("<b>BWV</b><br/>\n");
      for (int bwv : new IntRange(439, 507 + 1)) {
        Tag myTag = Tag.from(musedata, "sch0" + bwv);
        if (myTag == null) {
          htmlUtf8.append(inactiveColor + bwv + "</font>\n");
        } else {
          htmlUtf8.append(aHref(myTag));
          htmlUtf8.append("" + bwv);
          htmlUtf8.append("</a>\n");
        }
      }
      htmlUtf8.append("<div style='height:5px;'></div>\n");
      htmlUtf8.append("<img src='images/trenner.png' width='100%'>\n");
      htmlUtf8.append("<div style='height:5px;'></div>\n");
      htmlUtf8.append(aHrefPage("references", null));
      htmlUtf8.append(aHrefPage("epilogue", null));
      htmlUtf8.append(aHrefPage("feedback", null));
      // myHtmlMenu.append("<a href=\"references.htm\" target=\"main\">References</a>\n");
      // myHtmlMenu.append("<a href=\"epilogue.htm\" target=\"main\">Epilogue</a>\n");
      // myHtmlMenu.append("<a href=\"feedback.htm\" target=\"main\">Feedback</a>\n");
      htmlUtf8.append("</center>\n");
    }
    // ---
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(root, "contents.htm"))) {
      htmlUtf8.append("<body background='images/decorative.jpg'>\n");
      htmlUtf8.append("<style type=\"text/css\">a {text-decoration: none}</style>\n");
      htmlUtf8.append("<h1><img src='header/contents.png'></h1>\n");
      {
        File file = new File(Local.getInstance().getBranch(LocalItem.USER, "properties"), getClass().getName() + ".properties");
        try {
          ManagerOp.lines(file).forEach(s -> htmlUtf8.append(s + "\n"));
        } catch (Exception exception) {
          exception.printStackTrace();
        }
      }
      htmlUtf8.append("<blockquote>\n");
      htmlUtf8.append("<table>\n");
      htmlUtf8.append("<tr>");
      htmlUtf8.append("<th>BWV");
      htmlUtf8.append("<th>"); // title
      htmlUtf8.append("<th>"); // ks
      htmlUtf8.append("<th>"); // km
      // myHtmlUtf8.append("<th>"); // a n voices
      htmlUtf8.append("<th>%"); // 1
      htmlUtf8.append("<th>%"); // 2
      htmlUtf8.append("<th>%"); // 3
      // myHtmlUtf8.append("<th>%"); // 3
      htmlUtf8.append("<th><img src='images/lilypond.png' width='24px'>");
      htmlUtf8.append("<th><img src='images/inst.violin.png' width='24px'>");
      htmlUtf8.append("<th><img src='images/inst.piano.png' width='24px'>");
      htmlUtf8.append("</tr>\n");
      // ---
      for (Tag myTag : myList) {
        Score myScore = myNavigableMap.get(myTag);
        final String BWV = myTag.title.substring(4);
        // ---
        htmlUtf8.append("<tr>");
        htmlUtf8.append("<td>");
        htmlUtf8.append(aHref(myTag));
        htmlUtf8.append(BWV);
        htmlUtf8.append("</a>\n");
        htmlUtf8.append("<td>" + myScore.title + "\n");
        // ---
        if (myScore.voices() != 4)
          htmlUtf8.append("<small>(a " + myScore.voices() + " voci)</small>");
        // ---
        htmlUtf8.append("<td>");
        htmlUtf8.append("<small>" + myScore.keySignature.toStringUnicode() + "</small>");
        htmlUtf8.append("<td>");
        htmlUtf8.append("" + myScore.keyMode);
        // ---
        {
          Manager myManager = SchemelliStats.manager;
          for (Condition myCondition : //
          new Condition[] {
              // Condition.Order0Mod,
              Condition.Order0Raw, Condition.Order1Div, Condition.Tracking }) {
            String myKey = myTag.title + "." + myCondition;
            if (myManager.containsKey(myKey)) {
              int perc = myManager.getInteger(myKey, -10000);
              int cut = 25;
              int index = Math.max(perc - cut, 0) * 100 / (100 - cut);
              int value = index * 20 / 100;
              Color myColor = NumberRow.getDefaultShading(value);
              Color myFontColor = NumberRow.getDefaultFontColor(value);
              htmlUtf8.append("<td bgcolor='" + HtmlUtf8.color(myColor) + "'>");
              htmlUtf8.append("<font color='" + HtmlUtf8.color(myFontColor) + "'>" + perc + "</font>");
            } else {
              htmlUtf8.append("<td>");
            }
          }
        }
        // ---
        htmlUtf8.append("<td>");
        if (new File(root, "pdf/" + myTag.title + ".pdf").exists())
          htmlUtf8.append("<a href=\"pdf/" + myTag.title + ".pdf\">pdf</a>\n");
        // ---
        htmlUtf8.append("<td>");
        if (new File(root, "synth/" + myTag.title + "s.mp3").exists())
          htmlUtf8.append("<a href=\"synth/" + myTag.title + "s.mp3\">mp3</a>\n");
        // ---
        htmlUtf8.append("<td>");
        if (new File(root, "mp3/" + myTag.title + ".mp3").exists())
          htmlUtf8.append("<a href=\"mp3/" + myTag.title + ".mp3\">mp3</a>\n");
        // ---
        htmlUtf8.append("</tr>\n");
        // ---
        page(myTag, myScore);
      }
      htmlUtf8.append("</table>\n");
      htmlUtf8.append("</blockquote>\n");
      htmlUtf8.append("<div style='height:30px;'></div>\n");
    }
  }

  private String aHref(Tag myTag) {
    Score myScore = myNavigableMap.get(myTag);
    return "<a href='" + myTag.title + ".htm' title=\"" + myScore.title + "\" target='main'>";
  }

  private void page(Tag myTag, Score myScore) {
    final String BWV = myTag.title.substring(4);
    {
      File myDir = Exports.getFormatFile(Encoding.MIDI, myTag.title);
      File mySrc = new File(myDir, myTag.title + ".mp3");
      File myDst = new File(root, "mp3" + File.separator + myTag.title + ".mp3");
      if (mySrc.exists())
        try {
          boolean write = FileUtils.copyFileIfDifferent(mySrc, myDst);
          if (write)
            System.out.println(myDst);
        } catch (Exception myException) {
          myException.printStackTrace();
        }
    }
    final File lyroot = new File("d:\\TPF_user\\_export\\schemelli", myTag.title);
    {
      File mySrc = new File(lyroot, myTag.title + ".pdf");
      File myDst = new File(root, "pdf" + File.separator + myTag.title + ".pdf");
      if (mySrc.exists())
        try {
          boolean write = FileUtils.copyFileIfDifferent(mySrc, myDst);
          if (write)
            System.out.println(myDst);
        } catch (Exception myException) {
          myException.printStackTrace();
        }
      else
        System.out.println("missing " + mySrc);
    }
    {
      File mySrc = new File(lyroot, myTag.title + ".png");
      File myDst = new File(root, "png" + File.separator + myTag.title + ".png");
      if (mySrc.exists())
        try {
          boolean write = FileUtils.copyFileIfDifferent(mySrc, myDst);
          if (write)
            System.out.println(myDst);
        } catch (Exception myException) {
          myException.printStackTrace();
        }
      else
        System.out.println("missing " + mySrc);
    }
    final boolean alpha;
    {
      File myDir = Exports.getImageFile(myTag.title);
      File mySrc = new File(myDir, myTag.title + ".alpha.png");
      alpha = false; // mySrc.exists();
      if (alpha) {
        File myDst = new File(root, "png" + File.separator + myTag.title + ".alpha.png");
        try {
          boolean write = FileUtils.copyFileIfDifferent(mySrc, myDst);
          if (write)
            System.out.println(myDst);
        } catch (Exception myException) {
          myException.printStackTrace();
        }
      }
    }
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(root, myTag.title + ".htm"))) {
      htmlUtf8.append("<body background='images/decorative.jpg'>\n");
      htmlUtf8.append("<style type=\"text/css\">a {text-decoration: none}</style>\n");
      htmlUtf8.append("<script src=\"code/zepto.js\"></script>\n");
      htmlUtf8.append("<script src=\"code/jquery.js\"></script>\n");
      // ---
      // BEGIN: navigation
      htmlUtf8.append("<table width='100%' border=0>\n");
      htmlUtf8.append("<tr>\n");
      {
        Entry<Tag, Score> myEntry = myNavigableMap.lowerEntry(myTag);
        htmlUtf8.append("<td width='100px' align='left'>\n");
        if (myEntry != null) {
          htmlUtf8.append(aHref(myEntry.getKey()));
          htmlUtf8.append("\u21E6 prev</a>\n");
        }
      }
      htmlUtf8.append("<td align='middle'>\n");
      htmlUtf8.append("<font size=\"4\"><b>BWV " + BWV + "</b></font>\n");
      {
        Entry<Tag, Score> myEntry = myNavigableMap.higherEntry(myTag);
        htmlUtf8.append("<td width='100px' align='right'>\n");
        if (myEntry != null) {
          htmlUtf8.append(aHref(myEntry.getKey()));
          htmlUtf8.append("next \u21E8</a>\n");
        }
      }
      htmlUtf8.append("</table>\n");
      // END: navigation
      // ---
      htmlUtf8.append("<div style=\"height:20px;\"></div>\n");
      htmlUtf8.append("<center>\n");
      htmlUtf8.append("<img src=\"header/" + myTag.title + ".png\" height=\"" + SchemelliHeader.webheight + "\" alt=\"" + myScore.title + "\">\n");
      htmlUtf8.append("<div style=\"height:30px;\"></div>\n");
      // ---
      // StringBuilder myStringBuilder = new StringBuilder();
      htmlUtf8.append("<table border=0>\n");
      htmlUtf8.append("<tr>\n");
      // ---
      htmlUtf8.append("<td valign=\"top\">\n");
      StringBuilder myStringBuilder = new StringBuilder();
      htmlUtf8.append("<table>\n");
      {
        if (new File(root, "synth" + File.separator + "sch0" + BWV + "s.mp3").exists()) {
          // System.out.println("violin "+BWV);
          htmlUtf8.append("<tr>\n");
          htmlUtf8.append("<td>\n");
          String src = "synth/sch0" + BWV + "s.mp3";
          htmlUtf8.append("<img src=\"images/inst.");
          String myInst = "violin";
          if (choir.contains(BWV))
            myInst = "chor";
          if (cembalo.contains(BWV))
            myInst = "cembalo";
          htmlUtf8.append(myInst);
          htmlUtf8.append(".png\">");
          htmlUtf8.append("\n");
          htmlUtf8.append("<td>\n");
          htmlUtf8.append("<audio id=\"synth\" controls>\n"); // preload autoplay // style=\"width:100%;\"
          htmlUtf8.append("<source src=\"" + src + "\" type=\"audio/mpeg\" />\n");
          htmlUtf8.append("</audio>\n");
          // myHtmlUtf8.append("<script language=\"javascript\">\n");
          // myHtmlUtf8.append("document.getElementById(\"synth\").volume = 0.33;\n");
          // myHtmlUtf8.append("</script>\n");
          htmlUtf8.append("</tr>\n");
          myStringBuilder.append("  document.getElementById(\"synth\").volume = 0.33;\n");
        }
      }
      // ---
      {
        if (new File(root, "organ" + File.separator + "sch0" + BWV + "o.mp3").exists()) {
          htmlUtf8.append("<tr>\n");
          htmlUtf8.append("<td>\n");
          String src = "organ/" + myTag.title + "o.mp3";
          // myHtmlUtf8.append("<a href=\"" + src + "\" title='link to mp3 with piano'>");
          htmlUtf8.append("<img src=\"images/inst.organ.png\">"); // autoplay // style=\"width:100%;\"
          htmlUtf8.append("\n");
          htmlUtf8.append("<td>\n");
          htmlUtf8.append("<audio id=\"organ\" controls>\n"); // preload autoplay // style=\"width:100%;\"
          htmlUtf8.append("<source src='" + src + "' type=\"audio/mpeg\" />\n");
          htmlUtf8.append("</audio>\n");
          // myHtmlUtf8.append("<script language=\"javascript\">\n");
          // myHtmlUtf8.append("document.getElementById(\"organ\").volume = 0.25;\n");
          // myHtmlUtf8.append("</script>\n");
          htmlUtf8.append("</tr>\n");
          myStringBuilder.append("  document.getElementById(\"organ\").volume = 0.33;\n");
        }
      }
      // ---
      {
        if (new File(root, "mp3" + File.separator + "sch0" + BWV + ".mp3").exists()) {
          htmlUtf8.append("<tr>\n");
          htmlUtf8.append("<td>\n");
          String src = "mp3/" + myTag.title + ".mp3";
          // myHtmlUtf8.append("<a href=\"" + src + "\" title='link to mp3 with piano'>");
          htmlUtf8.append("<img src=\"images/inst.piano.png\">"); // autoplay // style=\"width:100%;\"
          htmlUtf8.append("\n");
          htmlUtf8.append("<td>\n");
          htmlUtf8.append("<audio id=\"piano\" controls>\n"); // preload autoplay // style=\"width:100%;\"
          htmlUtf8.append("<source src=\"" + src + "\" type=\"audio/mpeg\" />\n");
          htmlUtf8.append("</audio>\n");
          // myHtmlUtf8.append("<script language=\"javascript\">\n");
          // myHtmlUtf8.append("document.getElementById(\"piano\").volume = 0.25;\n");
          // myHtmlUtf8.append("</script>\n");
          htmlUtf8.append("</tr>\n");
          myStringBuilder.append("  document.getElementById(\"piano\").volume = 0.25;\n");
        }
      }
      htmlUtf8.append("</table>\n");
      // ---
      {
        htmlUtf8.append("<td width=\"10px\">\n");
        htmlUtf8.append("<td valign=\"top\">\n");
        htmlUtf8.append("<a class=\"image-popup-vertical-fit\" href=\"png/" + myTag.title + ".png\" title=\"\">\n");
        htmlUtf8.append("<img src='images/sheet.jpg' title='view music sheet'>");
        htmlUtf8.append("</a>\n");
        htmlUtf8.append("<script type=\"text/javascript\">\n");
        htmlUtf8.append("$(document).ready(function() {\n");
        // ---
        htmlUtf8.append(myStringBuilder.toString());
        // ---
        htmlUtf8.append("$('.image-popup-vertical-fit').magnificPopup({\n");
        htmlUtf8.append("type: 'image', closeOnContentClick: true, mainClass: 'mfp-img-mobile', image: { verticalFit: true }\n");
        htmlUtf8.append("});\n");
        htmlUtf8.append("});\n");
        htmlUtf8.append("</script>\n");
        htmlUtf8.append("<td width=\"10px\">\n");
        htmlUtf8.append("<td width=\"360px\" valign=\"top\">\n");
        // myHtmlUtf8.append("<p>");
        htmlUtf8.append("<small>\n"); // style='line-height:80%;'
        htmlUtf8.append("<i>Lyrics:</i>\n");
        {
          LyricsFormatter myLyricsFormatter = new LyricsFormatter(myScore.voices.get(0).lyric, true);
          int offset = -1;
          if (2 == myLyricsFormatter.max_pass) {
            int final_offset = myLyricsFormatter.getStream(1) //
                .mapToInt(ls -> ls.myTicksRange.max) //
                .max().getAsInt();
            myLyricsFormatter.getStream(0) //
                .filter(ls -> ls.myTicksRange.min < final_offset) //
                .forEach(ls -> htmlUtf8.append(ls.myString + " "));
            offset = final_offset;
            myLyricsFormatter.getStream(1) //
                .forEach(ls -> htmlUtf8.append(ls.myString + " "));
          }
          {
            int final_offset = offset;
            myLyricsFormatter.getStream(0) //
                .filter(ls -> ls.myTicksRange.min >= final_offset) //
                .forEach(ls -> htmlUtf8.append(ls.myString + " "));
          }
        }
        htmlUtf8.append("</small>\n");
        htmlUtf8.append("</td>\n");
      }
      htmlUtf8.append("</tr>\n");
      htmlUtf8.append("</table>\n");
      htmlUtf8.append("<div style=\"height:30px;\"></div>\n");
      {
        final String myYoutube = SchemelliYoutube.getId(myTag);
        if (myYoutube != null) {
          {
            String put;
            put = "<iframe width=\"800\" height=\"450\" src=\"https://www.youtube.com/embed/";
            put += myYoutube;
            put += "\" frameborder=\"0\" allowfullscreen></iframe>\n";
            htmlUtf8.append(put);
          }
          // ---
          {
            String put = "<br/>";
            // put += "<small>";
            put += "<a href=\"https://youtu.be/";
            put += myYoutube;
            put += "\" target=\"_top\" title=\"watch and comment animation on YouTube\">\u21E8 comment</a>";
            // put += "</small>";
            htmlUtf8.append(put);
          }
        }
      }
      htmlUtf8.append("</center>\n");
    }
  }

  void schneider(int[] list) {
    for (int bwv : list) {
      Tag myTag = Tag.findByTitle("sch0" + bwv);
      if (myTag == null) {
        System.out.println(inactiveColor + bwv + "</font>, ");
      } else
        System.out.println(aHref(myTag) + bwv + "</a>, ");
    }
  }

  static final int[] ts1 = new int[] { 443, 445, 452, 456, 462, 472, 466, 467, 481, 503 };
  static final int[] ts2 = new int[] { 451, 446, 447, 448, 459, 461, 463, 498, 506, 505 };
  static final int[] ts3 = new int[] { 480, 475, 441, 442, 497, 479, 453, 473, 470, 504, 494 };
  static final int[] ts4 = new int[] { 439, 449, 457, 464, 468, 477, 478, 483, 488, 492, 495, 502 };
  static final int[] forPiano = new int[] { 440, 442, 444, 458, 469, 473, 477, 480, 485, 488, 500 };

  static void databaseFlush() {
    Canon myCanon = Canon.load(CanonConstants.Voices4Bach);
    for (Musedata myMusedata : myCanon.musedataSet) {
      System.out.print("<tr>");
      String myDescription = myMusedata.getDescription("");
      int ind = myDescription.indexOf('(');
      System.out.print("<td>" + myDescription.substring(ind + 5, myDescription.length() - 1));
      System.out.print("<td>" + myDescription.substring(0, ind - 1));
      System.out.println("</tr>");
    }
  }

  public static void main(String[] args) {
    new SchemelliHtml();
  }
}
