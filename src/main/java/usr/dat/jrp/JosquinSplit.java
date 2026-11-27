// code by jph
package usr.dat.jrp;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.function.Consumer;

import ch.alpine.bridge.math.SI;
import ch.alpine.sonata.Clef;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.mxl.MusicXmlReader;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.utl.Stylist;
import ch.alpine.tensor.ext.PathName;

class JosquinSplit {
  final Consumer<List<Score>> consumer;

  JosquinSplit(Consumer<List<Score>> consumer) {
    this.consumer = consumer;
  }

  private static void postProcess(File file, List<Score> list) {
    PathName filename = PathName.of(file.toPath());
    for (Score score : list) {
      score.quarter *= 2;
      // ---
      for (Voice voice : score.voices) {
        Stylist.assignBestClef(voice, Clef.piano_extended);
      }
      score.bpm = SI.PER_MINUTE.equipWithUnit(120);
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
