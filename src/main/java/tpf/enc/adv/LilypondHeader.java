// code by jph
package tpf.enc.adv;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import tpf.ThePirateFugues;

public class LilypondHeader {
  public static final String version = "2.19.46"; // 2.18.0
  // ---
  public boolean copyright = false;
  public boolean tagline = false;
  public boolean toc = false;
  // ---
  public int global_staff_size = LilypondConstants.default_global_staff_size;
  public String paper_size = LilypondConstants.default_paper_size;
  public boolean landscape = false;
  public String title;
  public String composer;
  public final List<String> paper = new ArrayList<>();
  // ---
  private StringBuilder stringBuilder;

  String getString() {
    stringBuilder = new StringBuilder();
    writeHeader();
    writePaper();
    writeToc();
    return stringBuilder.toString();
  }

  private void writeHeader() {
    writeln("\\version " + LilypondConstants.inQuotes(version));
    // \include "event-listener.ly"
    writeln("#(set-global-staff-size " + global_staff_size + ")");
    {
      // writeln("#(set! paper-alist (cons '(\"HD\" . (cons (* 192 mm) (* 108 mm))) paper-alist))");
      // writeln("#(set-default-paper-size \"HD\")");
      writeln("#(set-default-paper-size \"" + paper_size + "\"" + (landscape ? " 'landscape" : "") + ")");
    }
    writeln("\\header {");
    if (copyright)
      writeln("  copyright = \\markup{\n" + //
          "\"The Pirate Fugues\"\n" + //
          "\\char ##x2013\n" + //
          "\"code by jph, artwork and sound by mm\"\n" + //
          "\\char ##x2013\n" + //
          "\"2015\"\n" + //
          "}\n");
    if (!tagline)
      writeln("  tagline = ##f");
    // ---
    writeln("  encodingsoftware = " + ThePirateFugues.class.getSimpleName());
    writeln("  encodingdate = " + LilypondConstants.inQuotes(new SimpleDateFormat("yyyy-MM-dd").format(new Date())));
    // dedication = "xyz"
    if (Objects.nonNull(title) && !title.isEmpty())
      writeln("  title = " + LilypondConstants.inQuotes(title));
    // subtitle = "xyz"
    // subsubtitle = "xyz"
    if (Objects.nonNull(composer) && !composer.isEmpty())
      writeln("  composer = " + LilypondConstants.inQuotes(composer));
    // piece = see p.454
    // opus =
    writeln("}");
  }

  private void writePaper() {
    writeln("\\paper { ");
    for (String myString : paper)
      writeln("  " + myString);
    writeln("}");
  }

  /** insert table of contents for multi-score document
   * 
   * @throws Exception */
  public void writeToc() {
    if (toc) {
      writeln("\\markup \\vspace #2");
      writeln("\\markuplist \\table-of-contents");
      writeln("\\markup \\vspace #2");
    }
  }

  private void writeln(String string) {
    stringBuilder.append(string);
    stringBuilder.append('\n');
  }
}
