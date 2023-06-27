// code by jph
package tpf.enc.mxl;

import java.io.BufferedWriter;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;

import ch.alpine.bridge.lang.SI;
import eng.Dynamics;
import eng.FiguredBass;
import eng.Meter;
import eng.Voice;
import eng.scr.Score;
import eng.tri.ChromaticFormat;
import eng.tri.MusicXmlChords;
import eng.tri.Triad;
import eng.tri.TriadFormat;
import eng.xml.XmlMeta;
import eng.xml.XmlNote;
import sys.io.XmlReader;
import sys.io.XmlWriter;
import sys.mat.IntRange;
import tpf.ThePirateFugues;
import tpf.enc.ExportOptions;
import tpf.enc.utl.MeasureChop;
import tpf.enc.utl.XmlDurationMap;
import tpf.eng.mod.CoverageBundle;

/** implementation does NOT support: partial measures; in-between figured-bass */
public class MusicXmlWriter extends XmlWriter {
  /** @param myOutputStream has to be closed outside
   * @param myScore
   * @throws Exception */
  public MusicXmlWriter(OutputStream myOutputStream, Score myScore, ExportOptions myExportOptions) throws Exception {
    // TODO TPF text is not exported: this is how
    // <direction>
    // <direction-type>
    // <words default-x="170" default-y="13" justify="left" valign="middle" font-family="Plantin MT Std" font-style="normal" font-size="11.9365"
    // font-weight="normal">MYTEXT4</words>
    // </direction-type>
    // <voice>1</voice>
    // <staff>1</staff>
    // </direction>
    /** <lyric default-y="-80" number="1" color="#000000"> <syllabic>single</syllabic> <text>why</text> </lyric>
     * 
     * <lyric default-y="-80" number="1" color="#000000"> <syllabic>begin</syllabic> <text>is</text> </lyric>
     * 
     * <lyric default-y="-80" number="1" color="#000000"> <syllabic>end</syllabic> <text>this</text> </lyric> */
    super(new BufferedWriter(new OutputStreamWriter(myOutputStream, XmlReader.CHARSET)));
    try {
      writeln("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
      writeln("<!DOCTYPE score-partwise PUBLIC \"-//Recordare//DTD MusicXML 2.0 Partwise//EN\"");
      writeln("      \"http://www.musicxml.org/dtds/partwise.dtd\">");
      push("score-partwise");
      push("work");
      push("work-number");
      pop("work-number");
      push("work-title");
      content(myScore.title);
      pop("work-title");
      pop("work");
      push("movement-number");
      pop("movement-number");
      // ---
      push("movement-title");
      content(myScore.title);
      pop("movement-title");
      // ---
      push("identification");
      push("creator", "type=\"composer\"");
      content(myScore.comment);
      pop("creator");
      // <creator type="lyricist">lyricist</creator>
      // <creator type="arranger">arranger</creator>
      // <rights>copyright</rights>
      push("encoding");
      push("software");
      content(ThePirateFugues.class.getSimpleName());
      pop("software");
      // ---
      push("encoding-date");
      content(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
      pop("encoding-date");
      pop("encoding");
      pop("identification");
      // ---
      push("part-list");
      List<List<Voice>> myParts = myExportOptions.getStaffList(myScore);
      for (int _part : IntRange.positive(myParts.size())) {
        final int part = _part + 1;
        push("score-part", "id=\"P" + part + "\"");
        push("part-name");
        /** MusicXML requires a title for each part-name/staff currently in use: s1, s2, ... classic: SMB; SATB; SAMTB Josquin: Superius, Contratenor/Altus,
         * Tenor, Bassus Female voices: Soprano, Mezzo-soprano, Contralto Male voices: Countertenor, Tenor, Baritone, Bass */
        content("s" + part);
        pop("part-name");
        // ---
        // myWriter.write("<score-instrument id=\"P1-I1\">
        // <instrument-name>Acoustic Grand Piano</instrument-name>
        // </score-instrument>
        // <midi-instrument id="P1-I1">
        // <midi-channel>1</midi-channel>
        // <midi-program>1</midi-program>
        // <volume>80</volume>
        // <pan>0</pan>
        // </midi-instrument>
        pop("score-part");
      }
      pop("part-list");
      // ---
      final int measure = myScore.measure();
      final int total = myScore.measures() * measure;
      // ---
      final TriadFormat myTriadFormat = new ChromaticFormat(myScore.keySignature, new MusicXmlChords());
      final NavigableMap<Integer, Triad> chord = CoverageBundle.fromChords(myScore.triad).projectOnsets();
      // ---
      MeasureChop myMeasureChop = new MeasureChop( //
          new XmlDurationMap(myScore.division, myScore.quarter, 1), //
          new XmlDurationMap(myScore.division, myScore.quarter, 0)); // Finale 2011 misinterprets dotted rests
      int part = 0;
      for (List<Voice> myStaff : myParts) {
        ++part;
        // writeln("<part id=\"P" + part + "\">");
        push("part", "id=\"P" + part + "\"");
        // ---
        MusicXmlPart myMusicXmlPart = new MusicXmlPart(myMeasureChop, myStaff, total);
        int ticks = 0;
        // BEGIN: all measures in part
        for (final int measureCount : myMusicXmlPart.measureIndices()) {
          {
            Voice myVoice = myMusicXmlPart.getVoice(0); // take clef etc from first voice
            push("measure", "number=\"" + (measureCount + 1) + "\"");
            if (measureCount == 0) {
              push("attributes");
              writeln("<divisions>" + myScore.quarter + "</divisions>");
              push("key");
              writeln("<fifths>" + myScore.keySignature.type() + "</fifths>");
              writeln(XmlMeta.toModeString(myScore.keyMode()));
              pop(); // key
              Meter meter = Meter.of(myScore.quarter, myScore.division);
              push("time");
              writeln("<beats>" + meter.num() + "</beats>");
              writeln("<beat-type>" + meter.den() + "</beat-type>");
              pop(); // time
              writeln(XmlMeta.toClefString(myVoice.clef));
              pop(); // attributes
              writeln("<sound tempo=\"" + SI.PER_MINUTE.intValue(myScore.bpm) + "\"/>");
            }
          }
          // BEGIN: all voices in measure
          for (final int voiceCount : myMusicXmlPart.voiceIndices()) {
            if (0 < voiceCount) {
              writeln("<backup><duration>" + measure + "</duration></backup>");
              ticks -= measure;
            }
            // ---
            Voice myVoice = myMusicXmlPart.getVoice(voiceCount);
            // BEGIN: all notes of voice in measure
            for (XmlNote myXmlNote : myMusicXmlPart.getChopAt(voiceCount, measureCount)) {
              // ---
              // does not capture 'in-between' figures
              if (myVoice.fbass.containsKey(ticks)) {
                FiguredBass myFiguredBass = myVoice.fbass.get(ticks);
                if (!myFiguredBass.isDefault())
                  writeln(XmlFiguredBass.format(myFiguredBass).toString());
              }
              // ---
              myXmlNote.voice = 1 + voiceCount;
              myXmlNote.ornament = myVoice.shake.get(ticks);
              List<Dynamics> press = new LinkedList<>( //
                  myVoice.press.subMap(ticks, ticks + myXmlNote.duration).values());
              if (!press.isEmpty())
                myXmlNote.dynamics = press.get(press.size() - 1);
              // ---
              if (myExportOptions.lyric && myVoice.lyric.containsKey(ticks))
                myXmlNote.lyric = myVoice.lyric.get(ticks);
              // ---
              writeln(myXmlNote.toXmlString(myMusicXmlPart.tie_stop[voiceCount]));
              myMusicXmlPart.tie_stop[voiceCount] = myXmlNote.tie;
              // ---
              ticks += myXmlNote.duration;
            }
            // END: all notes of voice in measure
            if (myExportOptions.chord && part == 1 && voiceCount == 0) {
              NavigableMap<Integer, Triad> myNavigableMap = (NavigableMap<Integer, Triad>) chord.subMap(ticks - measure, ticks);
              if (!myNavigableMap.isEmpty()) {
                int caret = myNavigableMap.firstKey();
                writeln("<backup><duration>" + (ticks - caret) + "</duration></backup>");
                for (Entry<Integer, Triad> myEntry : myNavigableMap.entrySet()) {
                  writeln(myTriadFormat.format(myEntry.getValue()));
                  int durat = Optional.ofNullable(myNavigableMap.higherKey(myEntry.getKey())).orElse(ticks) - caret;
                  writeln("<forward><duration>" + durat + "</duration></forward>");
                  caret += durat;
                }
                if (caret != ticks)
                  throw new RuntimeException("ups! check your math"); // can be removed after a while of testing
              }
            }
            // ====
          }
          // END: all voices in measure
          if (ticks == total)
            writeln("<barline><bar-style>light-heavy</bar-style></barline>");
          pop("measure");
        }
        // END: all measures in part
        pop("part");
      }
      // ---
      pop("score-partwise");
    } finally {
      flush();
    }
    checkStackEmpty();
  }
}
