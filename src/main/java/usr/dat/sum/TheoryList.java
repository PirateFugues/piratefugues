// code by jph
package usr.dat.sum;

import java.awt.Color;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.tensor.img.ColorDataLists;
import sys.col.HuePalette;
import tpf.Local;
import tpf.eng.Chord;
import tpf.eng.KeyMode;
import tpf.eng.Triad;
import tpf.eng.hrm.Theory;
import tpf.eng.sca.KeySignature;
import tpf.eng.tri.ChromaticFormat;
import tpf.eng.tri.ChromaticUnicode;
import tpf.eng.tri.EnglishChords;
import tpf.eng.tri.HarmonicType;
import tpf.eng.tri.IntrinsicFormat;
import tpf.eng.tri.LilypondTriads;
import tpf.eng.tri.SheafFormat;
import tpf.eng.tri.TriadFormat;
import tpf.eng.tri.VerbatimFormat;
import tpf.gui.GlobalSwitch;

class TheoryList {
  public File toHtml(Theory myTheory, File myFile) {
    try (HtmlUtf8 myHtmlUtf8 = HtmlUtf8.page(myFile)) {
      {
        myHtmlUtf8.append("<h1>Diatonic Scales</h1>\n");
        myHtmlUtf8.append("<table border=1>\n");
        for (KeySignature myKeySignature : KeySignature.values()) {
          myHtmlUtf8.append("<tr>");
          myHtmlUtf8.append("<th>" + myKeySignature);
          myKeySignature.diatonicScale().map.entrySet().forEach(e -> myHtmlUtf8.append("<td>" + e));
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
        for (Chord myChord : myTheory) {
          Triad myTriad = myChord.triad;
          myHtmlUtf8.append("<tr>");
          myHtmlUtf8.append("<td><b>" + myTriad.set + "</b>");
          myHtmlUtf8.append("<td>" + myChord.covering);
          myHtmlUtf8.append("<td><small>" + myEnglishFormat.format(myTriad) + "</small>");
          myHtmlUtf8.append("<td>" + myVerbatimFormat.format(myTriad));
          myHtmlUtf8.append("<td>" + myIntrinsicFormat.format(myTriad));
          myHtmlUtf8.append("<td>" + myChromaticUnicode.format(myTriad));
          myHtmlUtf8.append("<td>" + myLilypondNames.format(myTriad));
          for (KeyMode myKeyMode : KeyMode.values()) {
            Integer myInteger = myTypeMap.get(myKeyMode).getType(myTriad);
            int type = myInteger == null ? 0 : myInteger;
            Color color = ColorDataLists._250.cyclic().getColor(type);
            Color myColor = HuePalette.LUMA.getColor(type, 0.4, 1, 1);
            myHtmlUtf8.append(String.format("<td bgcolor=%s>", HtmlUtf8.color(myColor)));
            boolean myBoolean = myKeyMode.equals(KeyMode.Ionian) || myKeyMode.equals(KeyMode.Aeolian);
            if (myBoolean)
              myHtmlUtf8.append("<b>");
            myHtmlUtf8.append("" + myFormatMap.get(myKeyMode).format(myTriad));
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

  public static void main(String[] args) {
    Theory myTheory = Theory.getChromaticTheory(KeySignature.C);
    myTheory = Theory.uniform;
    GlobalSwitch.open(new TheoryList().toHtml(myTheory, new File(Local.getInstance().dumpOf(TheoryList.class), "index.html")));
  }
}
