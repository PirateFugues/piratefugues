package usr.ana;

import tpf.cfg.GlobalSwitch;
import tpf.dat.ScoreIO;
import tpf.dat.Tag;
import tpf.dep.Score;
import tpf.enc.ExportOptions;

enum LilypondPreviewImageDemo {
  ;
  public static void main(String[] args) throws Exception {
    Tag tag = Tag.findByTitle("bwv0853_2");
    Score myScore = ScoreIO.read(tag);
    LilypondPreviewImage myLilypondPreview = new LilypondPreviewImage(tag.title, myScore, ExportOptions.natural(myScore));
    GlobalSwitch.navigateTo(myLilypondPreview.myPreviewPng);
  }
}
