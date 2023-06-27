// code by jph
package usr.dat.jrp;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.function.Consumer;

import ch.alpine.bridge.lang.SI;
import eng.Clef;
import eng.Voice;
import eng.scr.Score;
import eng.utl.Stylist;
import sys.Filename;
import tpf.enc.adv.MusicXmlReader;

class JosquinSplit {
  final Consumer<List<Score>> consumer;

  JosquinSplit(Consumer<List<Score>> consumer) {
    this.consumer = consumer;
  }

  private static void postProcess(File file, List<Score> list) {
    Filename filename = new Filename(file);
    for (Score score : list) {
      score.quarter *= 2;
      // ---
      for (Voice voice : score.voices) {
        Stylist.assignBestClef(voice, Clef.piano_extended);
      }
      score.bpm = SI.PER_MINUTE.quantity(120);
      // ---
      if (score.title.startsWith(filename.title()))
        score.title = score.title.substring(filename.title().length());
      if (score.title.startsWith("-"))
        score.title = score.title.substring(1);
      score.title = score.title.replace('_', ' ');
    }
  }

  void processXml(File file) {
    try (InputStream inputStream = new FileInputStream(file)) {
      try {
        MusicXmlReader musicXmlReader = new MusicXmlReader();
        musicXmlReader.setSplitAtBarlines(true);
        // myMusicXmlReader.setPrintStream(System.out, true);
        musicXmlReader.read(inputStream);
        List<Score> list = musicXmlReader.getScores();
        postProcess(file, list);
        consumer.accept(list);
      } catch (Exception exception) {
        System.out.println("!!! " + file);
        exception.printStackTrace();
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
