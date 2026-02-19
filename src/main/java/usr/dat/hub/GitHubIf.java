// code by jph
package usr.dat.hub;

import java.io.File;

import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;
import tpf.dat.Tag;
import tpf.dat.TagIO;

public class GitHubIf {
  public static File dest = new File("/home/datahaki/Documents/tpf-database");

  public GitHubIf() {
    process(Musedatas.of("Bach_SchemelliSongbook"));
    process(Musedatas.of("Bach_AnnaMagdalenaBook"));
    process(Musedatas.of("Bach_Anhang"));
  }

  void process(Musedata musedata) {
    System.out.println(musedata);
    File directory = new File(dest, musedata.get1stPart() + "/" + musedata.get2ndPart());
    directory.mkdirs();
    for (Tag tag : musedata.getTagList()) {
      Score score = TagIO.read(tag);
      ScoreIO.write(Encoding.NATIVE, directory.toPath(), tag.title, score, null);
    }
  }

  public static void main(String[] args) {
    new GitHubIf();
    System.out.println("done.");
  }
}
