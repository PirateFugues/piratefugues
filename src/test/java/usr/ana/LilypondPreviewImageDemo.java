package usr.ana;

import eng.scr.Score;
import tpf.cfg.GlobalSwitch;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.enc.ExportOptions;

enum LilypondPreviewImageDemo {
  ;
  public static void main(String[] args) throws Exception {
    Tag tag = Tag.findByTitle("bwv0853_2");
    Score score = ScoreIO.read(tag);
    LilypondPreviewImage lilypondPreview = new LilypondPreviewImage(tag.title, score, ExportOptions.natural(score));
    GlobalSwitch.navigateTo(lilypondPreview.previewPng);
  }
}
