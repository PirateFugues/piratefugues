// code by jph
package tpf.eng.mod;

import tpf.syn.ten.TensionInlay;

public class TensionModel {
  final ScoreModel myScoreModel;
  public TensionInlay myTensionInlay = null;

  public TensionModel(ScoreModel myScoreModel) {
    this.myScoreModel = myScoreModel;
  }

  public void installTension(TensionInlay myTensionInlay) {
    uninstallTension();
    if (myTensionInlay == null) {
      myScoreModel.displayConfiguration.flashString("tensions empty");
    } else {
      this.myTensionInlay = myTensionInlay;
      myTensionInlay.increment(myScoreModel.myScore, 0);
      myScoreModel.fireChange(myTensionInlay.beg, myTensionInlay.end);
    }
  }

  public void finalizeTension() {
    if (myTensionInlay != null) {
      myScoreModel.fireChange(myTensionInlay.beg, myTensionInlay.end);
      myTensionInlay = null;
    }
  }

  public void uninstallTension() {
    if (myTensionInlay != null) {
      myTensionInlay.restore(myScoreModel.myScore);
      finalizeTension();
    }
  }
}
