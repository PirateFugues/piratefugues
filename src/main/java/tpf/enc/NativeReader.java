// code by jph
package tpf.enc;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.StringTokenizer;

import eng.Clef;
import eng.Division;
import eng.Dynamics;
import eng.FiguredBass;
import eng.Hepta;
import eng.KeyMode;
import eng.KeySignature;
import eng.Notes;
import eng.ScoreEntry;
import eng.Torrent;
import eng.Triad;
import sys.mat.Fraction;
import tpf.Manager;
import tpf.dat.ManagerOp;
import tpf.eng.mus.Ornament;
import tpf.eng.mus.Score;
import tpf.eng.mus.Voice;
import tpf.plg.edt.UniformFlatten;

class NativeReader {
  Score get(File file) {
    Score score = new Score();
    Manager manager = new Manager(file);
    List<String> manager_execute = List.of();
    try {
      manager_execute = ManagerOp.lines(file);
    } catch (Exception e) {
      e.printStackTrace();
    } 
    score.title = manager.getString("Score.Title", score.title);
    score.comment = manager.getString("Score.Comment", score.comment);
    score.keySignature = KeySignature.fromType(manager.getInteger("Score.KeySignature", score.keySignature.type()));
    try {
      score.keyMode = KeyMode.valueOf(manager.getString("Score.KeyMode", score.keyMode.toString()));
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    score.quarter = manager.getInteger("Score.Quarter", score.quarter);
    try {
      score.atom = Fraction.parseFraction(manager.getString("Score.Atom", score.atom.toString()));
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    score.division = new Division(manager.getListInteger("Score.Division", Division.FALLBACK.getList()));
    score.period = manager.getInteger("Score.Period", score.period);
    score.bpm = manager.getFloat("Score.Bpm", score.bpm);
    {
      int count = 0;
      while (manager.containsKey("Voice[" + count + "].Clef")) {
        String myKey = "Voice[" + count + "].";
        Voice myVoice = new Voice();
        try {
          myVoice.clef = Clef.valueOf(manager.getString(myKey + "Clef", "TREBLE"));
          // myVoice.myStem = Stem.valueOf(myManager.getString(myKey + "Stem", "UP"));
        } catch (Exception myException) {
          myException.printStackTrace();
        }
        myVoice.channel = manager.getInteger(myKey + "Channel", myVoice.channel);
        score.voices.add(myVoice);
        ++count;
      }
    }
    {
      Torrent torrent = null;
      for (String myLine : manager_execute)
        if (myLine.startsWith("VoiceInstance ")) {
          StringTokenizer stringTokenizer = new StringTokenizer(myLine);
          stringTokenizer.nextToken(); // drop first
          int voice = Integer.parseInt(stringTokenizer.nextToken());
          int ticks = Integer.parseInt(stringTokenizer.nextToken());
          torrent = new Torrent();
          if (0 < score.voices.get(voice).freeAt(ticks))
            score.voices.get(voice).navigableMap.put(ticks, torrent);
        } else //
        if (Objects.nonNull(torrent))
          torrent.list.add(Notes.create(myLine));
    }
    for (Entry<String, String> myEntry : manager.entrySet())
      try {
        String myKey = myEntry.getKey();
        String myValue = myEntry.getValue();
        if (myKey.startsWith("Shake(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(myKey.substring(5));
          Ornament myOrnament = Ornament.valueOf(myValue);
          score.voices.get(myScoreEntry.voice()).shake.put(myScoreEntry.ticks(), myOrnament);
        } else //
        if (myKey.startsWith("Press(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(myKey.substring(5));
          Dynamics myDynamics = Dynamics.valueOf(myValue);
          score.voices.get(myScoreEntry.voice()).press.put(myScoreEntry.ticks(), myDynamics);
        } else //
        if (myKey.startsWith("Lyric(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(myKey.substring(5));
          score.voices.get(myScoreEntry.voice()).lyric.put(myScoreEntry.ticks(), myValue);
        } else //
        if (myKey.startsWith("Motif(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(myKey.substring(5));
          int numel = Integer.parseInt(myValue);
          score.voices.get(myScoreEntry.voice()).motif.put(myScoreEntry.ticks(), numel);
        } else //
        if (myKey.startsWith("Fbass(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(myKey.substring(5));
          FiguredBass myFiguredBass = FiguredBass.fromString(myValue);
          score.voices.get(myScoreEntry.voice()).fbass.put(myScoreEntry.ticks(), myFiguredBass);
        } else //
        if (myKey.startsWith("Chord@")) {
          Triad myTriad = Triad.fromString(myValue);
          if (myTriad == null)
            System.out.println("cannot parse to triad: " + myValue);
          else
            score.triad.put(Integer.parseInt(myKey.substring(6)), myTriad);
        } else //
        if (myKey.startsWith("Hepta@")) {
          Hepta myHepta = Hepta.from(myValue);
          if (myHepta == null)
            System.out.println("cannot parse to hepta: " + myValue);
          else
            score.hepta.put(Integer.parseInt(myKey.substring(6)), myHepta);
        } else //
        if (myKey.startsWith("Text@"))
          score.text.put(Integer.parseInt(myKey.substring(5)), myValue);
      } catch (Exception myException) {
        myException.printStackTrace();
      }
    // like all formats: voices are guaranteed to be flattened (assumed by Conditioner)
    for (Voice myVoice : score.voices)
      UniformFlatten.applyTo(myVoice);
    return score;
  }
}
