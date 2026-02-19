// code by jph
package usr.ana;

import ch.alpine.sonata.enc.ly.LilypondParam;
import ch.alpine.sonata.scr.Score;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Tag;
import tpf.dat.TagIO;

enum LilypondPreviewImageDemo {
  ;
  public static void main(String[] args) throws Exception {
    Tag tag = Tag.findByTitle("bwv0853_2");
    Score score = TagIO.read(tag);
    LilypondPreviewImage lilypondPreview = new LilypondPreviewImage(tag.title, score, new LilypondParam());
    GlobalSwitch.navigateTo(lilypondPreview.previewPng);
  }
}
