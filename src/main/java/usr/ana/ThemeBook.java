// code by jph
package usr.ana;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

import tpf.dat.Canon;
import tpf.dat.Composer;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dat.sum.Overview;
import tpf.enc.ExportOptions;
import tpf.enc.adv.LilypondHeader;
import tpf.enc.adv.LilypondScore;
import tpf.enc.adv.LilypondWriter;
import tpf.eng.KeyMode;
import tpf.eng.Note;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.syn.Torrent;
import tpf.utl.Normalization;
import usr.dat.sum.CanonConstants;

class ThemeBook extends Overview {
  final File myFile;
  final LilypondWriter myLilypondWriter;
  final KeyMode myKeyMode;
  final boolean normalize;

  public ThemeBook(File myFile, String title, KeyMode myKeyMode, boolean normalize) throws Exception {
    this.myFile = myFile;
    LilypondHeader myLilypondHeader = new LilypondHeader();
    myLilypondHeader.title = title;
    myLilypondWriter = new LilypondWriter(myLilypondHeader);
    this.myKeyMode = myKeyMode;
    this.normalize = normalize;
  }

  @Override
  public void visit(Tag myTag) {
    Score myScore = ScoreIO.read(myTag);
    if (myScore.isKeyModeValid && myScore.keyMode.equals(myKeyMode)) {
      // System.out.println(myTag+" "+myKeyMode);
      Optional<Integer> myOptional = myScore.entry();
      if (myOptional.isPresent()) {
        if (normalize)
          Normalization.keySignature0(myScore);
        System.out.println(myTag);
        NavigableMap<Integer, Voice> myStart = new TreeMap<>();
        for (Voice myVoice : myScore.voices)
          try {
            int start = myVoice.navigableMap.firstKey();
            if (!myStart.containsKey(start))
              myStart.put(start, myVoice);
          } catch (Exception myException) {
            myException.printStackTrace();
          }
        myScore.voices.clear();
        myScore.text.clear();
        Entry<Integer, Voice> myFirst = myStart.firstEntry();
        int cut = 8 * myScore.measure();
        try {
          int second = myStart.higherKey(myFirst.getKey());
          cut = Math.max(cut, second);
          myScore.text.put(second, "2.");
        } catch (Exception myException) {
          myException.printStackTrace();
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
        myScore.voices.add(myVoice);
        // ---
        // myScore.mySourceTag = null;
        Composer myComposer = Composer.of(myTag.musedata);
        myScore.title = myScore.title; // TODO TPF "myComposer.myInitials" + " "
        ExportOptions myExportOptions = new ExportOptions(myScore);
        myExportOptions.lyric = true;
        myLilypondWriter.append(new LilypondScore(myScore, myExportOptions));
      }
    }
  }

  @Override
  protected void close() {
    try {
      myLilypondWriter.toFile(myFile);
    } catch (Exception myException) {
      myException.printStackTrace();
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
      for (KeyMode myKeyMode : new KeyMode[] { KeyMode.Ionian, KeyMode.Aeolian }) {
        String filename = "themebook_" + myKeyMode + "_" + (normalize ? "key0" : "orig") + ".ly";
        String title = "Themes in " + myKeyMode + (normalize ? " transposed to KeySignature 0" : "");
        System.out.println(title);
        ThemeBook myThemeBook = new ThemeBook(new File("put" + File.separator + "lilypond", filename), title, myKeyMode, normalize);
        MusedataIterator.over(myCollection, Arrays.asList(myThemeBook));
      }
  }
}
