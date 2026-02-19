// code by jph
package usr.pub.sch;

import java.util.Set;
import java.util.TreeSet;

import ch.alpine.sonata.Ornament;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.scr.Score;
import sys.mat.IntRange;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

class SchemelliSongsIndex {
  final Musedata myBwv = Musedatas.of("Bach_SchemellisSongs");
  final Musedata myArr = Musedatas.of("Misc_SchemellisSongs");
  final Musedata myTow = Musedatas.of("User_SchemellisSongs");

  void compareNo(int index) {
    try {
      Score myScoreBwv = TagIO.read(Tag.from(myBwv, String.format("bwv%04d", index)));
      Score myScoreArr = TagIO.read(Tag.from(myArr, String.format("arr%04d", index)));
      Score myScoreTow = TagIO.read(Tag.from(myTow, String.format("tow%04d", index)));
      // System.out.println(myS.voices());
      if (myScoreBwv != null && myScoreArr != null && myScoreTow != null) {
        {
          boolean myBoolean = true;
          myBoolean &= myScoreBwv.keySignature.equals(myScoreArr.keySignature);
          myBoolean &= myScoreBwv.keySignature.equals(myScoreTow.keySignature);
          if (!myBoolean) {
            System.out.println(index + " !!! keysign --------------------");
            System.out.println("bwv " + myScoreBwv.keySignature);
            System.out.println("arr " + myScoreArr.keySignature);
            System.out.println("tow " + myScoreTow.keySignature);
          }
        }
        {
          boolean myBoolean = true;
          myBoolean &= myScoreBwv.keyMode().equals(myScoreArr.keyMode());
          myBoolean &= myScoreBwv.keyMode().equals(myScoreTow.keyMode());
          if (!myBoolean) {
            System.out.println(index + " !!! keymode --------------------");
            System.out.println("bwv " + myScoreBwv.keyMode());
            System.out.println("arr " + myScoreArr.keyMode());
            System.out.println("tow " + myScoreTow.keyMode());
          }
        }
        // ---
        if (myScoreBwv.division.equals(myScoreArr.division)) {
          // compareLyric(index, myScoreBwv.myVoices.get(0), myScoreArr.myVoices.get(0));
          // compareNotes(index, myScoreBwv.myVoices.get(0), myScoreArr.myVoices.get(0), "ARR0");
          // compareNotes(index, myScoreBwv.myVoices.get(1), myScoreArr.myVoices.get(3), "ARR3");
          comparePress(index, myScoreBwv.voices.get(0), myScoreArr.voices.get(0), "ARR0");
          comparePress(index, myScoreBwv.voices.get(1), myScoreArr.voices.get(3), "ARR3");
        }
        if (myScoreBwv.division.equals(myScoreTow.division)) {
          // compareLyric(index, myScoreBwv.myVoices.get(0), myScoreTow.myVoices.get(0));
          // compareNotes(index, myScoreBwv.myVoices.get(0), myScoreTow.myVoices.get(0), "TOW0");
          // compareNotes(index, myScoreBwv.myVoices.get(1), myScoreTow.myVoices.get(3), "TOW3");
          comparePress(index, myScoreBwv.voices.get(0), myScoreTow.voices.get(0), "TOW0");
          comparePress(index, myScoreBwv.voices.get(1), myScoreTow.voices.get(3), "TOW3");
        }
      }
    } catch (Exception exception) {
      // myException.printStackTrace();
      System.out.println(index + " === missing");
    }
  }

  void compareLyric(int index, Voice myVoice0, Voice myVoice1) {
    boolean myBoolean = true;
    myBoolean &= myVoice0.lyric.equals(myVoice1.lyric);
    if (!myBoolean) {
      System.out.println(index + " !!! lyric --------------------");
      for (int ticks : myVoice0.lyric.keySet()) {
        boolean eq = true;
        eq &= myVoice0.lyric.get(ticks).equals(myVoice1.lyric.get(ticks));
        if (!eq) {
          System.out.println("ticks " + ticks + " " + myVoice0.lyric.get(ticks));
        }
      }
    }
  }

  void compareNotes(int index, Voice myVoice0, Voice myVoice1, String myS) {
    boolean myBoolean = true;
    myBoolean &= myVoice0.navigableMap.equals(myVoice1.navigableMap);
    if (!myBoolean) {
      System.out.println(index + " !!! notes --------------------");
      for (int ticks : myVoice0.getNoteMapAbsolute().keySet()) {
        boolean eq = true;
        eq &= myVoice0.getNoteMapAbsolute().get(ticks).equals(myVoice1.getNoteMapAbsolute().get(ticks));
        if (!eq) {
          System.out.println("  " + myS + " ticks " + ticks + " " + myVoice0.getNoteMapAbsolute().get(ticks));
        }
      }
    }
  }

  void comparePress(int index, Voice myVoice0, Voice myVoice1, String myS) {
    boolean myBoolean = true;
    myBoolean &= myVoice0.shake.equals(myVoice1.shake);
    if (!myBoolean) {
      System.out.println(index + " !!! shake --------------------");
      // System.out.println(myVoice0.shake);
      // System.out.println(myVoice1.shake);
      Set<Integer> mySet = new TreeSet<>();
      mySet.addAll(myVoice0.shake.keySet());
      mySet.addAll(myVoice1.shake.keySet());
      for (int ticks : mySet) {
        boolean eq = true;
        eq &= myVoice0.shake.containsKey(ticks) && myVoice0.shake.get(ticks).equals(myVoice1.shake.get(ticks));
        eq |= myVoice0.shake.containsKey(ticks) && !myVoice0.shake.get(ticks).equals(Ornament.FERMATA);
        eq |= myVoice1.shake.containsKey(ticks) && !myVoice1.shake.get(ticks).equals(Ornament.FERMATA);
        if (!eq) {
          System.out.println("  " + myS + " ticks " + ticks + " " + myVoice0.shake.get(ticks));
        }
      }
    }
  }

  public static void main(String[] args) {
    SchemelliSongsIndex mySchemellisSongsIndex = new SchemelliSongsIndex();
    for (int index : new IntRange(475, 508))
      mySchemellisSongsIndex.compareNo(index);
  }
}
