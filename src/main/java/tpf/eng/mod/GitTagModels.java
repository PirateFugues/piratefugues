// code by jph
package tpf.eng.mod;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.stream.Stream;

import sys.io.DeleteDirectoryWrap;
import tpf.dat.Musedata;
import tpf.dat.Tag;

public class GitTagModels {
  static File getGitDirectory(Tag tag) {
    return new File(TagModel.getTagDirectory(tag), tag.title);
  }

  static void destroyGit(Tag tag) throws IOException {
    DeleteDirectoryWrap.of(getGitDirectory(tag), 5, 1000);
  }

  public static boolean gitDirectoryExists(Tag tag) {
    return TagModel.existsTagDirectory(tag) //
        && getGitDirectory(tag).exists();
  }

  /** @param collection
   * @return stream of tags that have git repo associated */
  static Stream<Tag> gitStream(Collection<Musedata> collection) {
    return collection.stream() //
        .flatMap(Musedata::getTagStream) //
        .filter(GitTagModels::gitDirectoryExists);
  }
}
