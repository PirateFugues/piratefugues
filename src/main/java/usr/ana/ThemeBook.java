// code by jph
package usr.ana;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

import ch.alpine.sonata.KeyMode;
import ch.alpine.sonata.Note;
import ch.alpine.sonata.Torrent;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.ly.LilypondHeader;
import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.enc.ly.LilypondPdfFormat;
import ch.alpine.sonata.enc.ly.LilypondScore;
import ch.alpine.sonata.enc.ly.LilypondWriter;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Normalization;
import ch.alpine.tensor.ext.FileNameJoin;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.Tag;
import tpf.dat.TagIO;
import tpf.dat.can.Canon;
import tpf.dat.sum.Overview;
import usr.dat.sum.CanonConstants;

class ThemeBook extends Overview {
  final File myFile;
  final LilypondWriter myLilypondWriter;
  final KeyMode keyMode;
  final boolean normalize;

  public ThemeBook(File myFile, String title, KeyMode myKeyMode, boolean normalize) {
    this.myFile = myFile;
    LilypondHeader myLilypondHeader = new LilypondHeader(null); // FIXME TPF
    myLilypondHeader.title = title;
    myLilypondWriter = new LilypondWriter(myLilypondHeader);
    this.keyMode = myKeyMode;
    this.normalize = normalize;
  }

  @Override
  public void visit(Tag tag) {
    Score score = TagIO.read(tag);
    if (score.isKeyModeValid && score.keyMode().equals(keyMode)) {
      Optional<Integer> myOptional = score.entry();
      if (myOptional.isPresent()) {
        if (normalize)
          Normalization.keySignature0(score);
        System.out.println(tag);
        NavigableMap<Integer, Voice> myStart = new TreeMap<>();
        for (Voice myVoice : score.voices)
          try {
            int start = myVoice.navigableMap.firstKey();
            if (!myStart.containsKey(start))
              myStart.put(start, myVoice);
          } catch (Exception exception) {
            exception.printStackTrace();
          }
        score.voices.clear();
        score.text.clear();
        Entry<Integer, Voice> myFirst = myStart.firstEntry();
        int cut = 8 * score.measure();
        try {
          int second = myStart.higherKey(myFirst.getKey());
          cut = Math.max(cut, second);
          score.text.put(second, "2.");
        } catch (Exception exception) {
          exception.printStackTrace();
        }
        Voice myVoice = myFirst.getValue();
        NavigableMap<Integer, Note> myNavigableMap = myVoice.getNoteMapAbsolute();
        Voice myCopy = new Voice();
        myCopy.clef = myVoice.clef;
        int count = 0;
        for (Entry<Integer, Note> myEntry : myNavigableMap.entrySet()) {
          int ticks = myEntry.getKey();
          if (128 < count || cut <= (ticks - myOptional.get()))
            break;
          Torrent myTorrent = new Torrent();
          myTorrent.list.add(myEntry.getValue());
          myCopy.navigableMap.put(ticks, myTorrent);
          ++count;
        }
        myVoice.navigableMap.clear();
        myVoice.navigableMap.putAll(myCopy.navigableMap);
        score.voices.add(myVoice);
        // ---
        // myScore.mySourceTag = null;
        Composer myComposer = TpfLocal.INSTANCE.composers.of(tag.musedata);
        score.title = score.title; // TODO TPF "myComposer.myInitials" + " "
        LilypondParam myExportOptions = new LilypondParam();
        myExportOptions.lyric = true;
        myLilypondWriter.append(new LilypondScore(score, LilypondPdfFormat.LAYOUT, myExportOptions));
      }
    }
  }

  @Override
  protected void close() {
    try {
      myLilypondWriter.toFile(myFile);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }

  public static void main(String[] args) throws Exception {
    Collection<Musedata> myCollection = Canon.load(CanonConstants.Fugues).musedataSet;
    // Musedata.valuesOf(new String[] { //
    // // ---
    // "Buxtehude_Fugues", //
    // "Buxtehude_Fugues", //
    // "Bach_LittleOrganBook", //
    // "Bach_WellTemperedClavier1", //
    // "Bach_WellTemperedClavier2", //
    // "Bach_Fugues", //
    // "Bach_MusicalOffering", //
    // "Bach_KunstDerFuge", //
    // "Klengel_Fugues", //
    // "Mendelssohn_Op35" });
    for (boolean normalize : new boolean[] { true, false })
      for (KeyMode myKeyMode : new KeyMode[] { KeyMode.IONIAN, KeyMode.AEOLIAN }) {
        String filename = "themebook_" + myKeyMode + "_" + (normalize ? "key0" : "orig") + ".ly";
        String title = "Themes in " + myKeyMode + (normalize ? " transposed to KeySignature 0" : "");
        System.out.println(title);
        ThemeBook myThemeBook = new ThemeBook(FileNameJoin.of("put", "lilypond", filename), title, myKeyMode, normalize);
        MusedataIterator.over(myCollection, List.of(myThemeBook));
      }
  }
}
