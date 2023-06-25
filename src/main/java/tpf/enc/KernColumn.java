// code by jph
package tpf.enc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    UniqueValue<Integer> modulus = UniqueValue.empty();
    Map<Integer, Integer> tieMap = new HashMap<>();
    for (String column : list) {
      String[] split = column.split(" ");
      int voice = 0;
      UniqueValue<Integer> uniqueValue = UniqueValue.empty();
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
          } catch (Exception exception) {
            throw new RuntimeException("ticks " + modulus + " vs. " + (abs % measure) + " at measure " + string + " absolute " + abs);
          }
        } else {
          if (KernMeta.containsNote(string)) {
            Note myNote = KernMeta.parseNote(string, basis);
            if (0 <= string.indexOf('['))
              tieMap.put(myNote.tone().pitch, voice);
            if (0 <= string.indexOf(']')) {
              if (!tieMap.containsKey(myNote.tone().pitch))
                throw new RuntimeException("untie has no match for " + myNote + " in column " + column);
              int myInt = tieMap.get(myNote.tone().pitch);
              if (myInt != voice)
                throw new RuntimeException("untie has match in different voice in column " + column);
              tieMap.remove(myNote.tone().pitch);
            }
            boolean tie = tieMap.containsKey(myNote.tone().pitch) && tieMap.get(myNote.tone().pitch) == voice;
            try {
              scoreBuffer.put(myNote, tie, ticks, voice_offset + voice);
            } catch (Exception exception) {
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
      if (uniqueValue.isPresent())
        ticks += uniqueValue.orElseThrow();
    }
  }
}
