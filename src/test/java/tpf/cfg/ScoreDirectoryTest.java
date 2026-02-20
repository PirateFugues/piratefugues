// code by jph
package tpf.cfg;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.ext.UserName;

class ScoreDirectoryTest {
  @Test
  void testDatabase() {
    assumeTrue(UserName.is("datahaki"));
    ScoreDirectory scoreDirectory = new ScoreDirectory();
    scoreDirectory.directory = HomeDirectory.Database.resolve("PirateFugues", "Database").toFile();
    assertTrue(scoreDirectory.isValid());
  }

  @Test
  void testScores() {
    assumeTrue(UserName.is("datahaki"));
    ScoreDirectory scoreDirectory = new ScoreDirectory();
    scoreDirectory.directory = HomeDirectory.Database.resolve("PirateFugues", "Scores").toFile();
    assertTrue(scoreDirectory.isValid());
  }
}
