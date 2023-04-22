// code by jph
package tpf.plg.cmp;

import java.awt.Dimension;

import javax.swing.JLabel;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;

import sys.col.Colors;
import tpf.eng.sub.TowerSubscriber;
import tpf.plg.PlainPlugin;
import tpf.prj.cmp.Rating;
import tpf.syn.Tower;

public class RatingPlugin extends PlainPlugin {
  @Override
  public void design(JToolBar jToolBar) {
    {
      JLabel jLabel = new JLabel();
      jLabel.setHorizontalAlignment(SwingConstants.RIGHT);
      jLabel.setPreferredSize(new Dimension(100, 28));
      jLabel.setBackground(Colors.selectionBrighter);
      jLabel.setOpaque(true);
      scoreModel.towerModel.towerSubscribers.add(new TowerSubscriber() {
        @Override
        public void installedTower(Tower tower) {
          boolean hasTower = tower != null;
          if (hasTower)
            jLabel.setText(String.format(" %d / %d ", tower.getFilterSize(), tower.getFinalListSize()));
          jLabel.setVisible(hasTower);
        }

        @Override
        public void deinstalledTower() {
          jLabel.setText("");
          jLabel.setVisible(false);
        }
      });
      jLabel.setVisible(false);
      jToolBar.add(jLabel);
    }
  }

  @Override
  public void designRows() {
    {
      RatingSummaryRow ratingSummaryRow = new RatingSummaryRow();
      scoreModel.towerModel.towerSubscribers.add(ratingSummaryRow.towerSubscriber);
      addAbstractRow(ratingSummaryRow);
    }
    {
      // int count = 0;
      for (Rating rating : Rating.values()) {
        RatingRow ratingRow = new RatingRow(rating, scoreModel);
        scoreModel.towerModel.towerSubscribers.add(ratingRow.towerSubscriber);
        scoreModel.selectorModel.selectorSubscribers.add(ratingRow.selectorSubscriber);
        addAbstractRow(ratingRow);
        // ++count;
        // if (count < Rating.values().length)
        // addAbstractRow(new SeparatorRow(1, 0));
      }
    }
  }

  @Override
  public int getSeparatorWidth() {
    return 64;
  }
}
