package usr.ana;

import eng.enc.ly.LilypondParam;
import eng.scr.Score;
import tpf.cfg.GlobalSwitch;
import tpf.dat.Tag;
import tpf.dat.TagIO;

enum LilypondPreviewImageDemo {
  ;
  public static void main(String[] args) throws Exception {
    Tag tag = Tag.findByTitle("bwv0853_2");
    Score score = TagIO.read(tag);
    LilypondPreviewImage lilypondPreview = new LilypondPreviewImage(tag.title, score, new LilypondParam(score));
    GlobalSwitch.navigateTo(lilypondPreview.previewPng);
  }
}
