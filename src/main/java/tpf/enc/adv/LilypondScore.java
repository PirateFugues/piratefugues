// code by jph
package tpf.enc.adv;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.stream.Collectors;

import sys.col.HuePalette;
import sys.mat.IntRange;
import sys.mat.IntegerMath;
import tpf.enc.ExportOptions;
import tpf.eng.FiguredBass;
import tpf.eng.FiguredTones;
import tpf.eng.Meter;
import tpf.eng.Note;
import tpf.eng.Triad;
import tpf.eng.hrm.CoverageBundle;
import tpf.eng.mus.Attributes;
import tpf.eng.mus.Dynamics;
import tpf.eng.mus.LyricsFormatter;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.eng.tri.ChromaticFormat;
import tpf.eng.tri.LilypondTriads;
import tpf.eng.tri.TriadFormat;
import tpf.syn.Torrent;

public class LilypondScore {
  public final Score myScore;
  private final ExportOptions myExportOptions;

  public LilypondScore(Score myScore, ExportOptions myExportOptions) {
    this.myScore = myScore;
    this.myExportOptions = myExportOptions;
  }

  public boolean lyricsAboveStaff = false;
  public boolean lyricsSwitchStaff = false;
  public final List<String> layout = new ArrayList<>();
  // ---
  private StringBuilder stringBuilder;

  String getString() {
    stringBuilder = new StringBuilder();
    writeScore();
    return stringBuilder.toString();
  }

  // arpeggio does not work on single notes, but requires a list of at least two:
  // <c'' b''>2\arpeggio
  /** exports entire score to LilyPond format
   * acciaccatura ornaments are substituted with note sequence
   * 
   * @param myScore
   * @param myExportOptions
   * @throws Exception */
  public void writeScore() {
    final Score score = Acciaccaturas.replaceAll(myScore);
    // ---
    final TriadFormat triadFormat = new ChromaticFormat(score.keySignature, new LilypondTriads());
    writeln("\\score {");
    writeln("<<");
    writeln(" \\new GrandStaff <<"); // GrandStaff draws vertical bar lines from first staff to last after each measure
    writeln("  \\accidentalStyle Score.piano");
    Meter myMeter = score.getMeter();
    final int measure = score.measure();
    XmlDurationMap myXmlDurationMap = new XmlDurationMap(score.division, score.quarter, 2); // support for double dot, etc.
    int entry = 0;
    String myPartial = "";
    { // determine partial, i.e. amount of first measure that can be omitted
      int score_entry = score.anyEntry(0); // trouble if score is empty!?
      if (myExportOptions.partial && 0 < score_entry && score_entry < measure) {
        NavigableMap<Integer, XmlNote> myNavigableMap = myXmlDurationMap.getPartials();
        Entry<Integer, XmlNote> myEntry = myNavigableMap.higherEntry(measure - score_entry - 1);
        if (Objects.nonNull(myEntry)) {
          entry = measure - myEntry.getKey();
          // substring(1) because of rest prefix r/s/R; may be of the form: \breve.
          String substring = myEntry.getValue().toLyString().substring(1);
          myPartial = "    \\partial " + substring + "\n";
        }
      }
    }
    // ---
    int total = score.ticks();
    if (myExportOptions.chord && !score.triad.isEmpty())
      total = Math.max(total, score.triad.lastKey());
    // ---
    // text can be at any ticks while lyrics are supposed to coincide with notes:
    if (myExportOptions.lyric && !score.text.isEmpty())
      total = Math.max(total, score.text.lastKey());
    // ---
    if (!myExportOptions.partial)
      total = IntegerMath.ceilDiv(total, measure) * measure; // round up
    // ---
    final MeasureChop myMeasureChop = new MeasureChop(myXmlDurationMap, myXmlDurationMap);
    // BEGIN: chord names
    if (myExportOptions.chord && !score.triad.isEmpty()) {
      final NavigableMap<Integer, Triad> chord = CoverageBundle.fromChords(score.triad).projectOnsets();
      writeln("  \\new ChordNames {");
      writeln("    \\chordmode {");
      write(myPartial);
      writeln("    \\override ChordName #'font-size = #0");
      // \override ChordName #'font-series = #'bold
      // if desired more interception points can be inserted (for instance using ScoreJoint)
      insertMap(entry, myMeasureChop.fromIntercepts((NavigableSet<Integer>) chord.keySet(), entry, total), new LilypondMap() {
        @Override
        public void intercept(int ticks, XmlNote myXmlNote) {
          String duration = myXmlNote.toLyString().substring(1); // substring(1) because of rest prefix r/s/R
          if (chord.containsKey(ticks)) {
            String myName = triadFormat.format(chord.get(ticks));
            int index = myName.indexOf(':'); // TODO TPF what is this!?
            if (index < 0)
              index = myName.length();
            write(myName.substring(0, index) + duration + myName.substring(index));
          } else
            write("s" + duration); // rest in between chords
        }
      });
      writeln("    }");
      writeln("  }");
    }
    // END: chord names
    // ---
    {
      if (myExportOptions.lyric && lyricsAboveStaff) {
        Voice myVoice = score.voices.get(0);
        insertLyrics(myVoice.lyric, myPartial, entry, total, myMeasureChop);
      }
    }
    // BEGIN: voice & notes
    int staff_count = 0;
    final String key = LilypondTriads.of(score.keySignature.diatonicScale().getTone(score.keySignature.tonic() + score.keyMode.tonic));
    for (List<Voice> myStaffRaw : myExportOptions.getStaffList(score)) {
      // TODO TPF ensure that myStaffRaw.is
      List<Voice> myStaffOrd = new LinkedList<>();
      {
        // permute voices of staff as recommended
        for (int index : LilypondVoiceOrdering.get(myStaffRaw.size()))
          myStaffOrd.add(myStaffRaw.get(index));
      }
      { // staff header
        final Voice myFirst = myStaffOrd.get(0); // first voice determines clef of staff
        writeln("  \\new Staff = " + staffId(staff_count) + " {"); // \accidentalStyle ... page 25
        if (Objects.nonNull(score.bpm))
          writeln("%    \\tempo 4 = " + Math.round(score.bpm));
        writeln("    \\clef \"" + myFirst.clef.toString().toLowerCase() + "\"");
        writeln("    \\key " + key + " \\" + score.keyMode.toString().toLowerCase());
        if (myMeter.isValid()) {
          // writeln(" \\numericTimeSignature"); // forces 4/4 to appear instead of C
          writeln("    \\time " + myMeter);
        }
      }
      writeln("  <<");
      int staff_voice = 0;
      final int staff_voices = myStaffOrd.size();
      for (Voice myVoice : myStaffOrd) {
        writeln("    {"); // voice header
        writeln("    \\set Score.currentBarNumber = #0"); // tpf standard: first measure has number 0
        writeln("    \\mergeDifferentlyHeadedOn"); // collision resolution
        writeln("    \\mergeDifferentlyDottedOn"); // collision resolution
        writeln("    \\shiftOn"); // collision resolution TODO TPF not recommended for all voices...
        writeln("    \\showStaffSwitch"); // antidote to \hideStaffSwitch
        // to change size of elements in voice: \huge \large \normalsize \small \tiny \teeny
        // mensural notation: neomensural, mensural, and petrucci
        // \override NoteHead.style = #'petrucci
        write(myPartial);
        int ticks = entry;
        int count = 0;
        Integer resetColor = null;
        String myIndex = "";
        TupletCacher myTupletCacher = createTupletCacher();
        for (List<XmlNote> myList : myMeasureChop.fromVoice(myVoice, ticks, total)) {
          barCheck(count);
          write("    ");
          boolean singleRest = myList.size() == 1 && myList.get(0).isRest();
          for (XmlNote myXmlNote : myList) {
            if (myVoice.navigableMap.containsKey(ticks)) {
              Torrent myTorrent = myVoice.navigableMap.get(ticks);
              Attributes myAttributes = myTorrent.attributes;
              if (myAttributes.isAppended()) {
                if (myExportOptions.color) {
                  // in the pdf colors come out bright, thus 'value' darker
                  {
                    Color myColor = HuePalette.LUMA.getColor(myAttributes.getIndex(), 1, .8, 1);
                    writeln("\n    \\override Voice.NoteHead #'color = " + LilypondConstants.rgbColor(myColor));
                  }
                  {
                    Color myColor = HuePalette.LUMA.getColor(myAttributes.getIndex(), 1, .7, 1);
                    writeln("    \\override Voice.Stem #'color = " + LilypondConstants.rgbColor(myColor));
                  }
                  // {
                  // Color myColor = LumaPalette.default13.getColorCyclic(myAttributes.getIndex(), 1, .6, 1);
                  // writeln(" \\override Voice.Beam #'color = " + rgbColor(myColor));
                  // }
                  write("    ");
                  resetColor = ticks + myTorrent.ticks();
                }
                if (myExportOptions.index)
                  myIndex = "-" + (myAttributes.getIndex() + 1);
              }
            }
            myTupletCacher.handle(myXmlNote);
            // ---
            // lilypond ignores ornaments over rests (here it's not our job to check)
            myXmlNote.ornament = myVoice.shake.get(ticks);
            List<Dynamics> press = new LinkedList<>(myVoice.press.subMap(ticks, ticks + myXmlNote.duration).values());
            if (!press.isEmpty())
              myXmlNote.dynamics = press.get(press.size() - 1);
            // ---
            if (lyricsSwitchStaff) {
              if (myVoice.lyric.containsKey(ticks)) {
                boolean staffTop = staff_count == 0 && 0 < staff_voice;
                boolean staffBot = staff_count > 0;
                if (staffTop || staffBot) {
                  String myVal = myVoice.lyric.get(ticks);
                  if (myVal.equals("2")) {
                    writeln("\\change Staff = \"s1\" \\stemUp");
                  }
                  if (myVal.equals("1")) {
                    writeln("\\change Staff = \"s0\" \\stemDown");
                  }
                }
              }
            }
            // ---
            String myString = myXmlNote.toLyString();
            if (singleRest && (0 < count || myPartial.isEmpty())) {
              if (staff_voices <= 1)
                myString = "R" + myString.substring(1); // visible rest for entire measure
              else
                myString = "s" + myString.substring(1); // invisible rest TODO TPF make criteria more sophisticated
            }
            //
            write(myString + myIndex + " ");
            myIndex = "";
            // ---
            ticks += myXmlNote.duration;
            // ---
            if (Objects.nonNull(resetColor) && resetColor == ticks) {
              // writeln("\n \\revert Voice.Beam #'color");
              writeln("    \\revert Voice.Stem #'color");
              // write("\\override NoteHead #'color = #black\n"); // previously
              writeln("    \\revert Voice.NoteHead #'color");
              write("    ");
              resetColor = null;
            }
          }
          myTupletCacher.ground();
          ++count;
        }
        writeln("\\bar \"|.\"");
        writeln("    }");
        ++staff_voice;
        if (staff_voice < myStaffOrd.size()) // TODO TPF replace by staff_voices
          writeln("  \\\\ % next voice in same staff");
      }
      writeln("  >>");
      writeln("  }");
      // ---
      // myStaffRaw
      if (0 < staff_voices) {
        int index = staff_voices - 1;
        Voice myVoice = myStaffRaw.get(index);
        if (!myVoice.fbass.isEmpty()) {
          // BEGIN: figured bass
          final NavigableMap<Integer, FiguredBass> fbass = myVoice.fbass;
          writeln("  \\new FiguredBass {");
          writeln("    \\figuremode {");
          write(myPartial);
          // if desired more interception points can be inserted (for instance using ScoreJoint)
          insertMap(entry, myMeasureChop.fromIntercepts((NavigableSet<Integer>) fbass.keySet(), entry, total), new LilypondMap() {
            @Override
            public void intercept(int ticks, XmlNote myXmlNote) {
              Note myNote = myVoice.getNote(ticks, false);
              String duration = myXmlNote.toLyString().substring(1); // substring(1) because of rest prefix r/s/R
              FiguredBass myFiguredBass = fbass.get(ticks);
              if (myFiguredBass == null || myFiguredBass.isDefault())
                write("s" + duration); // rest in between chords
              else {
                if (myNote == null) {
                  write("<" + myFiguredBass.toStringReversed() + ">" + duration);
                } else {
                  FiguredTones myFiguredTones = new FiguredTones(score.keySignature, myNote.getTone());
                  write("<" + myFiguredBass.figuresReversed().stream() //
                      .map(myFiguredTones::getLilypondString) //
                      .collect(Collectors.joining(" ")) + ">" + duration);
                }
              }
            }
          });
          writeln("    }");
          writeln("  }");
        }
        // END: chord names
        // ---
      }
      // ---
      if (myExportOptions.lyric && !lyricsAboveStaff)
        for (Voice myVoice : myStaffRaw)
          insertLyrics(myVoice.lyric, myPartial, entry, total, myMeasureChop);
      // ---
      ++staff_count;
    }
    // ---
    if (myExportOptions.lyric) // also used for TEXT
      insertLyrics(score.text, myPartial, entry, total, myMeasureChop);
    // ---
    writeln(" >>"); // end GrandStaff
    writeln(">>");
    // ---
    writeln("  \\layout {");
    for (String myString : layout)
      writeln("    " + myString);
    writeln("  }");
    // ---
    writeln("}");
  }

  private void insertLyrics(NavigableMap<Integer, String> navigableMap, String partial, int entry, int total, MeasureChop measureChop) {
    LyricsFormatter myLyricsFormatter = new LyricsFormatter(navigableMap, false);
    for (int pass : new IntRange(myLyricsFormatter.max_pass)) {
      writeln("  \\new Lyrics {");
      writeln("    \\lyricmode {");
      // absolute size: \teeny, \tiny, \small, \normalsize, \large, \huge
      // relative changes: \smaller, \larger
      writeln("    \\tiny");
      write(partial);
      // ---
      NavigableMap<Integer, String> textPass = myLyricsFormatter.getMap(pass);
      insertMap(entry, measureChop.fromIntercepts((NavigableSet<Integer>) textPass.keySet(), entry, total), new LilypondMap() {
        @Override
        public void intercept(int ticks, XmlNote myXmlNote) {
          /** \skip should be used in \lyricmode (see "Invisible rests" p.54) */
          write(textPass.containsKey(ticks) ? LilypondConstants.asMarkup(false, "", textPass.get(ticks)) : "\\skip ");
          /** substring(1) because of rest prefix r/s/R */
          write(myXmlNote.toLyString().substring(1));
        }
      });
      writeln("    }");
      writeln("  }");
    }
  }

  private TupletCacher createTupletCacher() { // private because write() is called
    return new TupletCacher() {
      @Override
      public void writeTuplet(String myString) {
        write(myString);
      }
    };
  }

  private void insertMap(int entry, Collection<List<XmlNote>> myCollection, LilypondMap myLilypondMap) {
    int ticks = entry;
    int count = 0;
    TupletCacher myTupletCacher = createTupletCacher();
    for (List<XmlNote> myList : myCollection) {
      barCheck(count);
      write("    ");
      for (XmlNote myXmlNote : myList) {
        myTupletCacher.handle(myXmlNote);
        myLilypondMap.intercept(ticks, myXmlNote);
        write(" ");
        ticks += myXmlNote.duration;
      }
      myTupletCacher.ground();
      ++count;
    }
    writeln("");
  }

  private static String staffId(int staff) {
    return "\"s" + staff + "\"";
  }

  /** <i>"Though not strictly necessary, bar checks should be used in the input code to show where bar lines are expected to fall. They are entered using the
   * bar symbol, |."</i>
   * 
   * @param count of measures
   * @throws Exception */
  private void barCheck(int count) {
    if (0 < count)
      writeln("| % m" + count);
  }

  private void write(String string) {
    stringBuilder.append(string);
  }

  private void writeln(String string) {
    stringBuilder.append(string);
    stringBuilder.append('\n');
  }
}
