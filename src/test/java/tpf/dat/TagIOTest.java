// code by jph
package tpf.dat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.scr.Score;

class TagIOTest {
  @Test
  void testMd() {
    Tag tag = Tag.fromString("Bach_WellTemperedClavier1.bwv0846_1");
    Score score = TagIO.read(tag);
    assertEquals(score.voices(), 3);
  }

  @Test
  void testSt1() {
    Tag tag = Tag.fromString("Telemann_ChurchCantatas.twv0098_1");
    Score score = TagIO.read(tag);
    assertEquals(score.voices(), 4);
  }

  @Test
  void testSt2() {
    Tag tag = Tag.fromString("Haendel_Ariodante.hwv033_01a");
    Score score = TagIO.read(tag);
    assertEquals(score.voices(), 4);
  }

  @Test
  void testKrn() {
    Tag tag = Tag.fromString("Chopin_Mazurkas.mazurka07-1");
    Score score = TagIO.read(tag);
    assertEquals(score.voices(), 6);
  }

  @Test
  void testNvm() {
    Tag tag = Tag.fromString("Reicha_PianoFugues.are036_02");
    Score score = TagIO.read(tag);
    assertEquals(score.voices(), 4);
  }

  @Test
  void testMidi() {
    Tag tag = Tag.findByTitle("bwv1006_6");
    Score score = TagIO.read(tag);
    assertEquals(score.voices(), 1);
  }

  @Test
  void testNvm2(@TempDir File tempDir) {
    Tag tag = Tag.findByTitle("mm_fuge01");
    Score score = TagIO.read(tag);
    assertEquals(score.triad.size(), 149);
    // File target = ;
    ScoreIO.write(new File(tempDir, "asd.nvm").toPath(), score);
    ScoreIO.write(new File(tempDir, "asd.mxl").toPath(), score);
    ScoreIO.write(new File(tempDir, "asd.mid").toPath(), score);
    ScoreIO.write(Encoding.LILYPOND_PDF, tempDir.toPath(), "title", score, new LilypondParam());
  }
}
