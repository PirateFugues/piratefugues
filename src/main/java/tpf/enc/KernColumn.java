// code by jph
package tpf.enc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;

import eng.Note;
import sys.dat.UniqueValue;
import tpf.eng.mus.ScoreBuffer;

class KernColumn {
  int ticks = 0;
  SortedSet<Integer> sortedSet = new TreeSet<>(); // holds ticks at measure bars

  KernColumn(List<String> list, int basis, final int measure, int voice_offset, ScoreBuffer scoreBuffer) throws Exception {
    String myMeasure = "";
    UniqueValue<Integer> modulus = new UniqueValue<>();
    Map<Integer, Integer> tieMap = new HashMap<>();
    for (String column : list) {
      String[] split = column.split(" ");
      int voice = 0;
      UniqueValue<Integer> uniqueValue = new UniqueValue<>();
      for (String string : split) {
        if (string.startsWith("*")) {
          // void
        } else //
        if (string.startsWith("!")) {
          // void
        } else //
        if (string.matches("=\\d+")) {
          int abs = ticks;
          sortedSet.add(abs);
          myMeasure = string + " -> " + abs;
          myMeasure.toLowerCase(); // dummy to prevent warning
          try {
            modulus.set(abs % measure);
          } catch (Exception myException) {
            throw new Exception("ticks " + modulus.get() + " vs. " + (abs % measure) + " at measure " + string + " absolute " + abs);
          }
        } else {
          if (KernMeta.containsNote(string)) {
            Note myNote = KernMeta.parseNote(string, basis);
            if (0 <= string.indexOf('['))
              tieMap.put(myNote.getTone().pitch, voice);
            if (0 <= string.indexOf(']')) {
              if (!tieMap.containsKey(myNote.getTone().pitch))
                throw new Exception("untie has no match for " + myNote + " in column " + column);
              int myInt = tieMap.get(myNote.getTone().pitch);
              if (myInt != voice)
                throw new Exception("untie has match in different voice in column " + column);
              tieMap.remove(myNote.getTone().pitch);
            }
            boolean tie = tieMap.containsKey(myNote.getTone().pitch) && tieMap.get(myNote.getTone().pitch) == voice;
            try {
              scoreBuffer.put(myNote, tie, ticks, voice_offset + voice);
            } catch (Exception myException) {
              scoreBuffer.untie(voice_offset + voice);
              scoreBuffer.put(myNote, tie, ticks, voice_offset + voice);
            }
            uniqueValue.set(myNote.getTicks());
          }
          if (KernMeta.containsRest(string)) {
            uniqueValue.set(KernMeta.getTicks(string, basis));
          }
        }
        ++voice;
      }
      if (Objects.nonNull(uniqueValue.get()))
        ticks += uniqueValue.get();
    }
  }
}
