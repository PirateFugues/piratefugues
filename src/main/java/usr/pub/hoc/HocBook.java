// code by jph
package usr.pub.hoc;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import eng.Voice;
import tpf.cfg.LocalStatic;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondConstants;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;

/** \change Staff = "s2"
 * \stemUp
 * 
 * \change Staff = "s1"
 * \stemDown */
class HocBook {
  public static void main(String[] args) {
    Musedata myMusedata = Musedatas.of("Schemelli_PianoEdition");
    List<Score> myList = new ArrayList<>();
    Set<String> threeLiner = new HashSet<>(Arrays.asList("456", "490", "464", "492" //
        , "507",
        // "450",
        // "461",
        "481",
        // "484",
        "443"));
    for (Tag myTag : myMusedata.getTagList()) {
      Score myScore = ScoreIO.read(myTag);
      // ---
      // if (threeLiner.contains(myScore.comment.substring(4, 7))) {
      // System.out.println("delete chords of " + myScore.comment);
      myScore.triad.clear();
      // }
      // ---
      for (Voice myVoice : myScore.voices) {
        myVoice.press.clear();
      }
      myList.add(myScore);
    }
    // ---
    Collections.sort(myList, new Comparator<Score>() {
      @Override
      public int compare(Score o1, Score o2) {
        return o1.keySignature.compareTo(o2.keySignature);
      }
    });
    // myList.stream().map(s -> s.comment + " " + s.myKeySignature.type).forEach(System.out::println);
    // ---
    LilypondHeader myLilypondHeader = new LilypondHeader();
    myLilypondHeader.title = "Schemellis Gesangbuch";
    myLilypondHeader.global_staff_size = 20;
    myLilypondHeader.paper_size = "a4";
    myLilypondHeader.landscape = true;
    myLilypondHeader.toc = true;
    myLilypondHeader.paper.addAll(LilypondConstants.twoSidedBook(20, 6));
    myLilypondHeader.paper.addAll(LilypondConstants.topBottomMargins(5, 0));
    myLilypondHeader.paper.add(LilypondConstants.tocItemWithDotsMarkup);
    myLilypondHeader.paper.add(LilypondConstants.indentZero);
    myLilypondHeader.paper.add(LilypondConstants.ragged_bottom);
    myLilypondHeader.paper.add(LilypondConstants.system_system_spacing_padding(4));
    // myLilypondHeader.paper.addAll(LilypondConstants.annotate_spacing);
    // myLilypondHeader.paper.add("system-system-spacing.padding = #3");
    LilypondWriter myLilypondWriter = new LilypondWriter(myLilypondHeader);
    for (Score myScore : myList.subList(0, Math.min(100, myList.size()))) {
      ExportOptions myExportOptions = ExportOptions.natural(myScore);
      myExportOptions.partition = myExportOptions.partition_clefs;
      myLilypondWriter.pageBreak();
      LilypondScore myLilypondScore = new LilypondScore(myScore, myExportOptions);
      myLilypondScore.lyricsAboveStaff = true;
      myLilypondScore.lyricsSwitchStaff = true;
      // myLilypondScore.layout.add(LilypondConstants.layoutStaff(24));
      myLilypondWriter.append(myLilypondScore);
    }
    try {
      final File myFile = new File(LocalStatic.getExportBranch("books"), "schemelli.ly");
      myLilypondWriter.toFile(myFile);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }
}
