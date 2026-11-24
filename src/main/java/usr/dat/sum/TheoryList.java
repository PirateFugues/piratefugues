// code by jph
package usr.dat.sum;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import ch.alpine.bridge.col.HuePalette;
import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.KeySignature;
import ch.alpine.sonata.hrm.Theory;
import ch.alpine.sonata.tri.Chord;
import ch.alpine.sonata.tri.ChromaticFormat;
import ch.alpine.sonata.tri.ChromaticUnicode;
import ch.alpine.sonata.tri.EnglishChords;
import ch.alpine.sonata.tri.HarmonicType;
import ch.alpine.sonata.tri.IntrinsicFormat;
import ch.alpine.sonata.tri.LilypondTriads;
import ch.alpine.sonata.tri.SheafFormat;
import ch.alpine.sonata.tri.Triad;
import ch.alpine.sonata.tri.TriadFormat;
import ch.alpine.sonata.tri.VerbatimFormat;
import ch.alpine.tensor.col.ColorDataLists;
import tpf.cfg.ExportStatic;
import tpf.cfg.GlobalSwitch;

class TheoryList {
  public File toHtml(Theory myTheory, File myFile) throws IOException {
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(myFile.toPath())) {
      {
        myHtmlUtf8.append("<h1>Diatonic Scales</h1>\n");
        myHtmlUtf8.append("<table border=1>\n");
        for (KeySignature keySignature : KeySignature.values()) {
          myHtmlUtf8.append("<tr>");
          myHtmlUtf8.append("<th>" + keySignature);
          keySignature.diatonicScale().map().entrySet().forEach(e -> myHtmlUtf8.append("<td>" + e));
          myHtmlUtf8.append("<tr>\n");
        }
        myHtmlUtf8.append("</table>\n");
      }
      // ---
      {
        TriadFormat myEnglishFormat = new ChromaticFormat(KeySignature.C, EnglishChords.INSTANCE);
        TriadFormat myVerbatimFormat = new VerbatimFormat(KeySignature.C);
        TriadFormat myIntrinsicFormat = IntrinsicFormat.ABSOLUTE;
        TriadFormat myChromaticUnicode = new ChromaticFormat(KeySignature.C, new ChromaticUnicode());
        TriadFormat myLilypondNames = new ChromaticFormat(KeySignature.C, new LilypondTriads());
        myHtmlUtf8.append("<h1>Chords</h1>\n");
        myHtmlUtf8.append("<table border=1>\n");
        myHtmlUtf8.append("<tr>");
        myHtmlUtf8.append("<th>triad");
        myHtmlUtf8.append("<th>covering");
        myHtmlUtf8.append("<th>English");
        myHtmlUtf8.append("<th>verbatim");
        myHtmlUtf8.append("<th>abs.");
        myHtmlUtf8.append("<th>chromatic<br/>C-scale");
        myHtmlUtf8.append("<th>lilypond<br/>C-scale");
        Map<KeyMode, SheafFormat> myFormatMap = new HashMap<>();
        Map<KeyMode, HarmonicType> myTypeMap = new HashMap<>();
        for (KeyMode myKeyMode : KeyMode.values()) {
          myHtmlUtf8.append("<th><small>harmonic<br/>" + myKeyMode + "</small>");
          myFormatMap.put(myKeyMode, new SheafFormat(KeySignature.C, myKeyMode));
          myTypeMap.put(myKeyMode, new HarmonicType(KeySignature.C, myKeyMode));
        }
        myHtmlUtf8.append("</tr>");
        for (Chord chord : myTheory) {
          Triad triad = chord.triad();
          myHtmlUtf8.append("<tr>");
          myHtmlUtf8.append("<td><b>" + triad.set() + "</b>");
          myHtmlUtf8.append("<td>" + chord.covering());
          myHtmlUtf8.append("<td><small>" + myEnglishFormat.format(triad) + "</small>");
          myHtmlUtf8.append("<td>" + myVerbatimFormat.format(triad));
          myHtmlUtf8.append("<td>" + myIntrinsicFormat.format(triad));
          myHtmlUtf8.append("<td>" + myChromaticUnicode.format(triad));
          myHtmlUtf8.append("<td>" + myLilypondNames.format(triad));
          for (KeyMode myKeyMode : KeyMode.values()) {
            Integer myInteger = myTypeMap.get(myKeyMode).getType(triad);
            int type = myInteger == null ? 0 : myInteger;
            Color color = ColorDataLists._250.cyclic().getColor(type);
            Color myColor = HuePalette.LUMA.getColor(type, 0.4, 1, 1);
            myHtmlUtf8.append(String.format("<td bgcolor=%s>", HtmlUtf8.color(myColor)));
            boolean myBoolean = myKeyMode.equals(KeyMode.IONIAN) || myKeyMode.equals(KeyMode.AEOLIAN);
            if (myBoolean)
              myHtmlUtf8.append("<b>");
            myHtmlUtf8.append("" + myFormatMap.get(myKeyMode).format(triad));
            if (myBoolean)
              myHtmlUtf8.append("</b>");
            myHtmlUtf8.append("<small> (" + type + ")</small>");
          }
          myHtmlUtf8.append("</tr>\n");
        }
        myHtmlUtf8.append("</table>\n");
      }
    }
    return myFile;
  }

  static void main() throws IOException {
    Theory myTheory = Theory.getChromaticTheory(KeySignature.C);
    myTheory = Theory.uniform;
    GlobalSwitch.open(new TheoryList().toHtml(myTheory, new File(ExportStatic.INSTANCE.dumpOf(TheoryList.class), "index.html")));
  }
}
