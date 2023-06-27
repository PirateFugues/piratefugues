// code by jph
package tpf.enc;

import java.io.File;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.StringTokenizer;

import ch.alpine.bridge.lang.SI;
import ch.alpine.tensor.Scalars;
import eng.Clef;
import eng.Division;
import eng.Dynamics;
import eng.FiguredBass;
import eng.KeyMode;
import eng.KeySignature;
import eng.Ornament;
import eng.ScoreEntry;
import eng.Torrent;
import eng.Voice;
import eng.io.NativeNoteFormat;
import eng.tri.Triad;
import tmp.Manager;
import tpf.dat.ManagerOp;
import tpf.dep.Score;
import tpf.plg.edt.UniformFlatten;

class NativeReader {
  Score get(File file) {
    Score score = new Score();
    Manager manager = new Manager(file);
    List<String> manager_execute = List.of();
    try {
      manager_execute = ManagerOp.lines(file);
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    score.title = manager.getString("Score.Title", score.title);
    score.comment = manager.getString("Score.Comment", score.comment);
    score.keySignature = KeySignature.fromType(manager.getInteger("Score.KeySignature", score.keySignature.type()));
    try {
      score.setKeyMode(KeyMode.valueOf(manager.getString("Score.KeyMode", score.keyMode().toString())));
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    score.quarter = manager.getInteger("Score.Quarter", score.quarter);
    try {
      score.atom = Scalars.fromString(manager.getString("Score.Atom", score.atom.toString()));
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    score.division = new Division(manager.getListInteger("Score.Division", Division.FALLBACK.getList()));
    score.period = manager.getInteger("Score.Period", score.period);
    score.bpm = SI.PER_MINUTE.quantity(manager.getFloat("Score.Bpm", SI.PER_MINUTE.floatValue(score.bpm)));
    {
      int count = 0;
      while (manager.containsKey("Voice[" + count + "].Clef")) {
        String key = "Voice[" + count + "].";
        Voice voice = new Voice();
        try {
          voice.clef = Clef.valueOf(manager.getString(key + "Clef", "TREBLE"));
          // myVoice.myStem = Stem.valueOf(myManager.getString(myKey + "Stem", "UP"));
        } catch (Exception exception) {
          exception.printStackTrace();
        }
        voice.channel = manager.getInteger(key + "Channel", voice.channel);
        score.voices.add(voice);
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
          torrent.list.add(NativeNoteFormat.INSTANCE.parseNote(myLine));
    }
    for (Entry<String, String> entry : manager.entrySet())
      try {
        String key = entry.getKey();
        String value = entry.getValue();
        if (key.startsWith("Shake(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(key.substring(5));
          Ornament myOrnament = Ornament.valueOf(value);
          score.voices.get(myScoreEntry.voice()).shake.put(myScoreEntry.ticks(), myOrnament);
        } else //
        if (key.startsWith("Press(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(key.substring(5));
          Dynamics myDynamics = Dynamics.valueOf(value);
          score.voices.get(myScoreEntry.voice()).press.put(myScoreEntry.ticks(), myDynamics);
        } else //
        if (key.startsWith("Lyric(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(key.substring(5));
          score.voices.get(myScoreEntry.voice()).lyric.put(myScoreEntry.ticks(), value);
        } else //
        if (key.startsWith("Motif(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(key.substring(5));
          int numel = Integer.parseInt(value);
          score.voices.get(myScoreEntry.voice()).motif.put(myScoreEntry.ticks(), numel);
        } else //
        if (key.startsWith("Fbass(")) {
          ScoreEntry myScoreEntry = ScoreEntry.fromString(key.substring(5));
          FiguredBass myFiguredBass = FiguredBass.fromString(value);
          score.voices.get(myScoreEntry.voice()).fbass.put(myScoreEntry.ticks(), myFiguredBass);
        } else //
        if (key.startsWith("Chord@")) {
          Triad triad = Triad.fromString(value);
          if (triad == null)
            System.out.println("cannot parse to triad: " + value);
          else
            score.triad.put(Integer.parseInt(key.substring(6)), triad);
        } else //
        if (key.startsWith("Hepta@")) {
          // Hepta myHepta = Hepta.from(value);
          // if (myHepta == null)
          // System.out.println("cannot parse to hepta: " + value);
          // else
          // score.hepta.put(Integer.parseInt(key.substring(6)), myHepta);
        } else //
        if (key.startsWith("Text@"))
          score.text.put(Integer.parseInt(key.substring(5)), value);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    // like all formats: voices are guaranteed to be flattened (assumed by Conditioner)
    for (Voice voice : score.voices)
      UniformFlatten.applyTo(voice);
    return score;
  }
}
