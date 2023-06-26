//// code by jph
//package tpf.gui;
//
//import java.awt.Color;
//
//import javax.swing.JMenu;
//import javax.swing.JMenuItem;
//import javax.swing.JPopupMenu;
//
//import eng.Diatone;
//import eng.Hepta;
//import eng.KeySignature;
//import eng.Tone;
//import sys.col.Colors;
//import sys.gui.StandardMenu;
//import sys.mat.IntRange;
//
//public abstract class HeptaModifyMenu extends StandardMenu {
//  final Hepta hepta;
//  final KeySignature keySignature;
//
//  public HeptaModifyMenu(Hepta hepta, KeySignature keySignature) {
//    this.hepta = hepta;
//    this.keySignature = keySignature;
//  }
//
//  @Override
//  protected void design(JPopupMenu jPopupMenu) {
//    for (Diatone diatone : Diatone.values()) {
//      int ivory = diatone.ordinal();
//      Tone tone = hepta.getTone(ivory);
//      JMenu jMenu = new JMenu(tone.diatoneAlter().toStringUnicode());
//      for (int alter : IntRange.closed(-2, 2)) {
//        Hepta heptaItem = hepta.withModified(diatone, alter);
//        if (heptaItem.isMonotonous()) {
//          Tone myAlter = Tone.from(ivory, alter);
//          JMenuItem jMenuItem = new JMenuItem( //
//              myAlter.toIvoryAccidentalUnicode()
//          // + " " + myHeptaItem.toString() //
//          );
//          {
//            boolean inScale = keySignature.chromaticScale().containsExact(myAlter.diatoneAlter());
//            if (!inScale)
//              jMenuItem.setForeground(Color.gray);
//          }
//          {
//            boolean inHepta = tone.equals(myAlter);
//            if (inHepta)
//              jMenuItem.setBackground(Colors.activeItem);
//          }
//          jMenuItem.addActionListener(myActionListener -> selectedAction(heptaItem));
//          jMenu.add(jMenuItem);
//        }
//      }
//      jPopupMenu.add(jMenu);
//    }
//  }
//
//  public abstract void selectedAction(Hepta hepta);
//}
