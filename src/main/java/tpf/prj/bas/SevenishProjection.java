//// code by jph
//package tpf.prj.bas;
//
//import sys.mat.IntRange;
//import tpf.eng.mod.HeptaModel;
//import tpf.prj.BooleanProjection;
//import tpf.prj.ScoreImages;
//
//public class SevenishProjection extends BooleanProjection {
//  @Override
//  protected void protected_update(ScoreImages myScoreImages, int beg, int end) {
//    // System.out.println("here");
//    // System.out.println(myScoreImages.myScore.hepta);
//    HeptaModel myHeptaModel = new HeptaModel(myScoreImages.myScore);
//    for (int ticks : new IntRange(beg, end)) {
//      final int score_ticks = myScoreImages.mapToScoreTicks(ticks);
//      boolean myBoolean = true;
//      for (int voice : IntRange.positive(myScoreImages.scoreArray.voices())) {
//        Integer myInteger = myScoreImages.scoreArray.getInteger(voice, ticks);
//        if (myInteger != null)
//          myBoolean &= myHeptaModel.containsPitch(score_ticks, myInteger);
//      }
//      if (!myBoolean)
//        addViolationAt(ticks);
//    }
//  }
//
//  @Override
//  public char getChar() {
//    return '7';
//  }
//}
