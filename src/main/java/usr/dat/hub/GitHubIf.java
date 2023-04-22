package usr.dat.hub;

import java.io.File;

import tpf.dat.Musedata;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.Encoding;
import tpf.eng.mus.Score;

public class GitHubIf {
  public static File dest = new File("/home/datahaki/Documents/tpf-database");

  public GitHubIf() {
    process(Musedata.of("Bach_SchemelliSongbook"));
    process(Musedata.of("Bach_AnnaMagdalenaBook"));
    process(Musedata.of("Bach_Anhang"));
  }

  void process(Musedata musedata) {
    System.out.println(musedata);
    File directory = new File(dest, musedata.get1stPart() + "/" + musedata.get2ndPart());
    directory.mkdirs();
    for (Tag tag : musedata.getTagList()) {
      Score score = ScoreIO.read(tag);
      ScoreIO.write(Encoding.NATIVE, directory, tag.title, score, null);
    }
  }

  public static void main(String[] args) {
    new GitHubIf();
    System.out.println("done.");
  }
}
