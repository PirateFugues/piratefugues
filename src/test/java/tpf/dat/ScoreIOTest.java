package tpf.dat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import tpf.eng.mus.Score;

class ScoreIOTest {
  @Test
  void testMd() {
    Tag tag = Tag.fromString("Bach_WellTemperedClavier1.bwv0846_1");
    Score score = ScoreIO.read(tag);
    assertEquals(score.voices(), 3);
  }

  @Test
  void testSt1() {
    Tag tag = Tag.fromString("Telemann_ChurchCantatas.twv0098_1");
    Score score = ScoreIO.read(tag);
    assertEquals(score.voices(), 4);
  }

  @Test
  void testSt2() {
    Tag tag = Tag.fromString("Haendel_Ariodante.hwv033_01a");
    Score score = ScoreIO.read(tag);
    assertEquals(score.voices(), 4);
  }

  @Test
  void testKrn() {
    Tag tag = Tag.fromString("Chopin_Mazurkas.mazurka07-1");
    Score score = ScoreIO.read(tag);
    assertEquals(score.voices(), 6);
  }

  @Test
  void testNvm() {
    Tag tag = Tag.fromString("Reicha_PianoFugues.are036_02");
    Score score = ScoreIO.read(tag);
    assertEquals(score.voices(), 4);
  }

  @Test
  void testMidi() {
    Tag myTag = Tag.findByTitle("bwv1006_6");
    System.out.println(myTag + " " + myTag.getEncoding());
    Score score = ScoreIO.read(myTag);
    assertEquals(score.voices(), 1);
  }
}
