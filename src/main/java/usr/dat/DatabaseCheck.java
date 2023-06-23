// code by jph
package usr.dat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import tpf.dat.BaseMusedataVisitor;
import tpf.dat.Musedata;
import tpf.dat.MusedataIterator;
import tpf.dat.Musedatas;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;

/** Bach_Cantatas
 * Bach_Motets
 * Bach_LiturgicalWorks
 * Bach_Passions
 * Bach_Chorales
 * Bach_SchemellisSongs
 * Bach_AnnaMagdalenaBook
 * Bach_TrioSonatas
 * Bach_OrganPreludesFugues <====
 * Bach_LittlePreludesFugues
 * Bach_OrganMiscellaneous
 * Bach_OrganConcerts
 * Bach_LittleOrganBook
 * Bach_SchueblerChorales
 * Bach_LeipzigChorales
 * Bach_GermanOrganMass
 * Bach_KirnbergerPreludes
 * Bach_MiscellaneousChorales
 * Bach_PartitasVariations
 * Bach_TwoPartInventions
 * Bach_ThreePartSinfonias
 * Bach_FourDuets
 * Bach_EnglishSuites
 * Bach_FrenchSuites
 * Bach_MiscellaneousSuites
 * Bach_KeyboardPartitas
 * Bach_SuiteMovements
 * Bach_WellTemperedClavier1
 * Bach_WellTemperedClavier2
 * Bach_PreludesFuges
 * Bach_LittlePreludes
 * Bach_Fugues
 * Bach_SonataMovements
 * Bach_KeyboardArrangements
 * Bach_GoldbergVariations
 * Bach_AriaVariations
 * Bach_Capriccios
 * Bach_LuteSolo
 * Bach_ViolinSolo
 * Bach_CelloSolo
 * Bach_FluteSolo
 * Bach_ViolinKeyboardSonatas
 * Bach_FluteKeyboardSonatas
 * Bach_ViolinConcertos
 * Bach_BrandenburgConcertos
 * Bach_OrchestralSuites
 * Bach_Canons
 * Bach_MusicalOffering
 * Bach_KunstDerFuge
 * Bach_NeumeisterChorales
 * Bach_Anhang */
class DatabaseCheck extends BaseMusedataVisitor {
  public DatabaseCheck() {
    // vivaldi_opus01
    // vivaldi_HarmonicInspiration
    Collection<Musedata> mySet = Collections.singleton(Musedatas.of("vivaldi_HarmonicInspiration")); // Bach_OrganPreludesFugues
    mySet = Musedatas.allValues();
    MusedataIterator.over(mySet, Arrays.asList(this));
  }

  int limit = 10000;
  Set<Musedata> mySet = new HashSet<>();
  boolean flag = true;

  @Override
  public void visit(Tag myTag) {
    if (myTag.getEncoding().equals(Encoding.MUSIC_MXL))
      if (flag)
        try {
          System.out.println(myTag + " <---");
          // Score myScore =
          ScoreIO.read(myTag);
        } catch (Exception exception) {
          exception.printStackTrace();
          flag = false;
          System.out.println("stop at " + myTag + " " + myTag.getEncoding());
        }
    // myScore.comment = "bwv " + myTag.myTitle.substring(4, 7);
    // System.out.println(myScore.comment);
    // ScoreIO.write(myTag.myFile, myScore);
    // if (Composer.byInitials("JSB").equals(Composer.of(myTag.myMusedata))) {
    // mySet.add(myTag.myMusedata);
    // }
    // if (myTag.getFormat().equals(Format.Musedata)) {
    // System.out.println(myTag);
    // Score myScore = ScoreIO.read(myTag);
    // // mySet.add(myTag.myMusedata);
    // // System.out.println(myTag);
    // }
    // if (myTag.getFormat().equals(Format.Musedata) && 0 < limit) {
    // if (myTag.myMusedata.toString().startsWith("Bach_"))
    // {
    // // System.out.println(myTag);
    // Score myScore = ScoreIO.read(myTag);
    // Analysis.assertTicksValid(myScore); // in case some punk changes the score read code
    // for (Voice myVoice : myScore.myVoices)
    // if (!Analysis.isVoiceFlattened(myVoice)) {
    // System.out.println(myTag.myFile);
    // }
    // // System.out.println(myTag.myFile);
    // // --limit;
    // }
    // }
  }

  public static void main(String[] args) {
    // new DatabaseCheck();
    // Composer.byInitials("JSB").myList.forEach(System.out::println);
    for (Musedata myMusedata : Musedatas.allValues()) {
      System.out.println(myMusedata.toString() + "\t" + myMusedata.getTagList().size());
    }
  }
}
