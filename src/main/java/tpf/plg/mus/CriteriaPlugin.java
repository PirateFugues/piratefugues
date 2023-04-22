// code by jph
package tpf.plg.mus;

import javax.swing.JToolBar;

import tpf.plg.PlainPlugin;
import tpf.plg.TitleRow;

public class CriteriaPlugin extends PlainPlugin {
  @Override
  public void design(JToolBar myJToolBar) {
    // n.a.
  }

  @Override
  public void designRows() {
    // addAbstractRow(new WatsonRow(myScoreModel));
    {
      addAbstractRow(new TitleRow("Mode Filter", "load only scores with selected key mode"));
      addAbstractRow(new KeymodeRow(scoreModel));
    }
    {
      addAbstractRow(new TitleRow("Transposition", "include transposed scores"));
      addAbstractRow(new HarmonyRow(scoreModel));
    }
    {
      addAbstractRow(new TitleRow("Conditioner Database [dynamic]", "determines suggestions for tower building"));
      addAbstractRow(new ConditionerGrid(scoreModel));
      addAbstractRow(new StatisticsRow(scoreModel));
    }
    {
      addAbstractRow(new TitleRow("Miscellaneous", "miscellaneous configuration"));
      addAbstractRow(new ActionsGrid(scoreModel));
    }
    {
      addAbstractRow(new TitleRow("Cadence Database [static]", "determines suggestions in the cadence plugin"));
      addAbstractRow(new CadenceGrid(scoreModel));
    }
    {
      addAbstractRow(new TitleRow("Manual Searches", "search options"));
      addAbstractRow(new SearchGrid(scoreModel));
    }
  }

  @Override
  public int getSeparatorWidth() {
    return 0;
  }
}
