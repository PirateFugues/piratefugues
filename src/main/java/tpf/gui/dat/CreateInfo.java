// code by jph
package tpf.gui.dat;

import java.nio.file.Path;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

import ch.alpine.bridge.lang.FriendlyFormat;
import ch.alpine.sonata.enc.Encoding;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.scr.Score;
import ch.alpine.sonata.scr.Scores;
import tpf.dat.Musedata;
import tpf.dat.Tag;

class CreateInfo {
  final Musedata musedata;
  final String title;
  final int voices;

  CreateInfo(Musedata musedata, String string, int voices) {
    this.musedata = musedata;
    this.title = FriendlyFormat.sanitize(string);
    this.voices = voices;
  }

  boolean isValid() { // for gui status
    return !title.isEmpty();
  }

  Tag getTag() { // for gui status
    return Tag.from(musedata, title);
  }

  boolean exists() { // for gui status
    return getTag() != null;
  }

  Tag findByTitle() { // for gui status
    return Tag.findByTitle(title);
  }

  @Override
  public String toString() { // for gui status
    return musedata.directory + " " + title + " v=" + voices;
  }

  Tag createIfNotExists() {
    if (exists())
      return getTag();
    Score score = Scores.create(voices);
    score.comment = "created " + DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.US).format(new Date());
    return createNew(score);
  }

  Tag createIfNotExists(Score score) {
    if (exists())
      return getTag();
    return createNew(score);
  }

  private Tag createNew(Score score) {
    Path file = ScoreIO.write(Encoding.NATIVE, musedata.directory.toPath(), title, score, null);
    return new Tag(musedata, file.toFile());
  }
}
