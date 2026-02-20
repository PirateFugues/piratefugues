// code by jph
package tpf.dat;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.Objects;
import java.util.Set;

import org.junit.jupiter.api.Test;

import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.ext.UserName;
import tpf.cfg.GlobalPtr;

class MusedataIteratorTest {
  @Test
  void test() {
    assumeTrue(UserName.is("datahaki"));
    MusedataVisitor musedataVisitor = new MusedataVisitor() {
      @Override
      public void visit(Tag tag) {
        Score score = TagIO.read(tag);
        if (Objects.isNull(score))
          System.err.println(tag);
      }

      @Override
      public void beforeEach(Musedata musedata) {
        // TODO Auto-generated method stub
      }

      @Override
      public void beforeAll(int total) {
        // TODO Auto-generated method stub
      }

      @Override
      public void afterEach(Musedata musedata) {
        // TODO Auto-generated method stub
      }

      @Override
      public void afterAll() {
        // TODO Auto-generated method stub
      }
    };
    GlobalPtr.GLOBAL.database.directory = HomeDirectory.Database.resolve("PirateFugues", "Database").toFile();
    GlobalPtr.GLOBAL.scores.directory = HomeDirectory.Database.resolve("PirateFugues", "Scores").toFile();
    MusedataIterator.over(Musedatas.allValues(), Set.of(musedataVisitor));
  }
}
