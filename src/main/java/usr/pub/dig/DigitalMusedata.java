// code by jph
package usr.pub.dig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.bridge.io.HtmlUtf8;
import sys.dat.CharsetGerman;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.enc.Encoding;
import tpf.enc.ExportOptions;

class DigitalMusedata {
  public static final File ROOT_schemelli = new File("/media/datahaki/data/djtascha_de", "schemellis-gesangbuch");
  public static final File ROOT = new File("/media/datahaki/data/djtascha_de", "digitization");
  public static final Function<Tag, String> myMxlFunction = myTag -> "mxl/" + myTag.title + ".mxl";
  // ---
  final Musedata myMusedata;
  Function<String, List<String>> myMp3Function;

  DigitalMusedata(Musedata myMusedata) {
    this.myMusedata = myMusedata;
  }

  private StringBuilder append(String myPrefix) {
    return append(myMusedata.getTagStream(), myPrefix, myMp3Function);
  }

  static StringBuilder append(Stream<Tag> myStream, String myPrefix) {
    return append(myStream, myPrefix, DigitalMusedata::bwvStdMp3s);
  }

  static StringBuilder append(Stream<Tag> myStream, String myPrefix, Function<String, List<String>> myMp3Function) {
    List<Tag> myTags = myStream //
        .filter(myTag -> myTag.title.startsWith(myPrefix)) //
        .collect(Collectors.toList());
    // ---
    Map<Tag, Score> myMap = new LinkedHashMap<>();
    for (Tag myTag : myTags) {
      dumpMxl(myTag);
      myMap.put(myTag, ScoreIO.read(myTag));
    }
    List<String> myMp3s = myMp3Function.apply(myPrefix);
    // ---
    StringBuilder myStringBuilder = new StringBuilder();
    myStringBuilder.append("<h3>BWV " + Integer.parseInt(myPrefix.substring(3)) + "</h3>\n");
    myStringBuilder.append("<table>\n"); // border=1
    // ---
    int count = 0;
    if (myMap.size() == myMp3s.size()) {
      Iterator<String> myIterator = myMp3s.iterator();
      for (Entry<Tag, Score> myEntry : myMap.entrySet()) {
        Tag myTag = myEntry.getKey();
        Score myScore = myEntry.getValue();
        myStringBuilder.append("<tr>\n");
        myStringBuilder.append("<td>\n");
        String mxl = myMxlFunction.apply(myTag);
        if (new File(ROOT, mxl).exists())
          myStringBuilder.append("<a href='" + mxl + "'><img src=\"images/icon.musicmxl.png\"></a>" + "<br/>\n");
        myStringBuilder.append("<td width=\"300px\">\n");
        myStringBuilder.append(CharsetGerman.toHtml(myScore.title) + "<br/>\n");
        myStringBuilder.append("<td width=\"80px\">\n");
        myStringBuilder.append(myScore.keySignature + " " + myScore.keyMode + "<br/>\n");
        myStringBuilder.append("<td>\n");
        func(myStringBuilder, "<td>", myIterator.next(), String.format("%s_%02d", myPrefix, ++count));
        myStringBuilder.append("</tr>\n");
      }
    } else {
      myStringBuilder.append("<tr>\n");
      myStringBuilder.append("<td>\n");
      for (Tag myTag : myMap.keySet()) {
        String mxl = myMxlFunction.apply(myTag);
        if (new File(ROOT, mxl).exists())
          myStringBuilder.append("<a href='" + mxl + "'><img src=\"images/icon.musicmxl.png\"></a>" + "<br/>\n");
      }
      myStringBuilder.append("<td width=\"300px\">\n");
      for (Score myScore : myMap.values())
        myStringBuilder.append(CharsetGerman.toHtml(myScore.title) + "<br/>\n");
      myStringBuilder.append("<td width=\"80px\">\n");
      for (Score myScore : myMap.values())
        myStringBuilder.append(myScore.keySignature + " " + myScore.keyMode + "<br/>\n");
      myStringBuilder.append("<td>\n");
      for (String mp3 : myMp3s)
        func(myStringBuilder, "", mp3, String.format("%s_%02d", myPrefix, ++count));
      myStringBuilder.append("</tr>\n");
    }
    // ---
    myStringBuilder.append("</table>\n");
    return myStringBuilder;
  }

  private static void func(StringBuilder myStringBuilder, String mySep, String mp3, String myId) {
    myStringBuilder.append("<a href='" + mp3 + "'>mp3</a>" + mySep + "\n");
    myStringBuilder.append("<audio id=\"id" + myId + "\" controls><source src='" + mp3 + "' type='audio/mpeg' /></audio>" + "<br/>\n");
    myStringBuilder.append("<script language=\"JavaScript\"><!--\n");
    myStringBuilder.append("document.getElementById(\"id" + myId + "\").volume = 0.25;\n");
    myStringBuilder.append("--></script>\n");
  }

  String generate() {
    StringBuilder myStringBuilder = new StringBuilder();
    for (String myPrefix : myMusedata.getPrefixes().collect(Collectors.toList()))
      myStringBuilder.append(append(myPrefix));
    // StringSelection myStringSelection = new StringSelection(myStringBuilder.toString());
    // Clipboard myClipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
    // myClipboard.setContents(myStringSelection, myStringSelection);
    // System.out.println("copied to clipboard");
    return myStringBuilder.toString();
  }

  public static List<String> bwv0439Mp3s(String myPrefix) {
    List<String> myList = new LinkedList<>();
    for (File myFile : new File(ROOT_schemelli, "synth").listFiles())
      if (myFile.getName().substring(3, 7).equals(myPrefix.substring(3, 7)))
        myList.add("../schemellis-gesangbuch/synth/" + myFile.getName());
    return myList;
  }

  public static List<String> bwvStdMp3s(String myPrefix) {
    List<String> myList = new LinkedList<>();
    for (File myFile : new File(ROOT, "mp3").listFiles())
      if (myFile.getName().startsWith(myPrefix))
        myList.add("mp3/" + myFile.getName());
    return myList;
  }

  private static DigitalMusedata bwv0439() {
    Musedata myMusedata = Musedatas.of("Bach_SchemellisSongs");
    DigitalMusedata myMusedataTable = new DigitalMusedata(myMusedata);
    myMusedataTable.myMp3Function = DigitalMusedata::bwv0439Mp3s; //
    dump(myMusedataTable);
    return myMusedataTable;
  }

  private static DigitalMusedata bwv(Musedata myMusedata) {
    DigitalMusedata myDigitalMusedata = new DigitalMusedata(myMusedata);
    myDigitalMusedata.myMp3Function = DigitalMusedata::bwvStdMp3s;
    dump(myDigitalMusedata);
    return myDigitalMusedata;
  }

  private static void bwvSingletons() {
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(ROOT, "Bach_Singletons.html"))) {
      htmlUtf8.append("<body background=\"images/oldpaper.jpg\">");
      htmlUtf8.append("<h1>Singletons</h1>\n");
      // Tag myTag = Tag.from(Musedata.of("bach_Cantatas"), "bwv0208");
      htmlUtf8.append(append(Musedatas.of("bach_Cantatas").getTagStream(), "bwv0208").toString());
      htmlUtf8.append(append(Musedatas.of("bach_Motets").getTagStream(), "bwv0231").toString());
      htmlUtf8.append(append(Musedatas.of("bach_PreludesFuges").getTagStream(), "bwv0895").toString());
      htmlUtf8.append(append(Musedatas.of("bach_PreludesFuges").getTagStream(), "bwv0898").toString());
      htmlUtf8.append(append(Musedatas.of("bach_PreludesFuges").getTagStream(), "bwv0899").toString());
      htmlUtf8.append(append(Musedatas.of("bach_PreludesFuges").getTagStream(), "bwv0900").toString());
      htmlUtf8.append(append(Musedatas.of("bach_PreludesFuges").getTagStream(), "bwv0902").toString());
      htmlUtf8.append(append(Musedatas.of("Bach_Fugues").getTagStream(), "bwv0944").toString());
      htmlUtf8.append(append(Musedatas.of("Bach_Fugues").getTagStream(), "bwv0953").toString());
      htmlUtf8.append(append(Musedatas.of("Bach_SonataMovements").getTagStream(), "bwv0968").toString());
      htmlUtf8.append(append(Musedatas.of("Bach_SonataMovements").getTagStream(), "bwv0969").toString());
      htmlUtf8.append(append(Musedatas.of("bach_LuteSolo").getTagStream(), "bwv0998").toString());
      htmlUtf8.append(append(Musedatas.of("bach_LuteSolo").getTagStream(), "bwv0999").toString());
      htmlUtf8.append("<div style=\"height:40px;\"></div>\n");
    }
  }

  private static void dumpMxl(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    File myDir = new File(ROOT, "mxl");
    File myFile = new File(myDir, myTag.title + ".mxl");
    if (!myFile.exists()) {
      ScoreIO.write(Encoding.MUSIC_MXL, myDir, myTag.title, myScore, ExportOptions.natural(myScore));
      System.out.println("mxl -> " + myTag);
    }
  }

  // private static void dumpMxl(Musedata myMusedata) {
  // for (Tag myTag : myMusedata.getTagList())
  // dumpMxl(myTag);
  // }
  private static void dump(DigitalMusedata myDigitalMusedata) {
    // dumpMxl(myDigitalMusedata.myMusedata);
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(new File(ROOT, myDigitalMusedata.myMusedata + ".html"))) {
      htmlUtf8.append("<body background=\"images/oldpaper.jpg\">");
      htmlUtf8.append("<h1>" + myDigitalMusedata.myMusedata.getDescription("") + "</h1>\n");
      htmlUtf8.append(myDigitalMusedata.generate());
      File myFile = new File(ROOT, "_apx\\_" + myDigitalMusedata.myMusedata + ".html");
      if (myFile.exists()) {
        try {
          htmlUtf8.append(new String(Files.readAllBytes(myFile.toPath())));
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
      htmlUtf8.append("<div style=\"height:40px;\"></div>\n");
    }
  }

  public static void main(String[] args) {
    bwv0439();
    bwv(Musedatas.of("Bach_AnnaMagdalenaBook"));
    bwv(Musedatas.of("Bach_SacredSongs"));
    bwv(Musedatas.of("Bach_LittlePreludes"));
    bwv(Musedatas.of("Bach_SchueblerChorales"));
    // bwv(Musedata.of("Bach_SixLittlePreludes"));
    bwv(Musedatas.of("Bach_LittlePreludesFugues"));
    bwv(Musedatas.of("Bach_Capriccios"));
    bwv(Musedatas.of("Bach_AriaVariations"));
    bwv(Musedatas.of("Bach_ViolinKeyboardSonatas"));
    bwv(Musedatas.of("Bach_MusicalOffering"));
    bwvSingletons();
  }
}
