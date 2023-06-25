// code by jph
package tpf.plg.mus;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JToggleButton;

import eng.gui.ComponentFactory;
import sys.col.Colors;
import tpf.cfg.GlobalSwitch;
import tpf.cfg.TpfLocal;
import tpf.dat.Composer;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.eng.mod.TagModel;
import tpf.gui.row.AbstractRow;
import tpf.prj.bas.Conditioner;

class MusedataRow extends AbstractRow {
  public static final Color selectionRectColor = new Color(224, 224, 224, 128);
  public static final Color composerColor = new Color(96, 96, 96, 192);
  public static final Color opusColor = new Color(128, 128, 128, 192); // gray
  public static final Color opusColorSelected = new Color(64, 64, 64, 192); // gray
  public static final Color progressColor = Color.blue;
  private static final ImageIcon consistent = ComponentFactory.getIcon("icon.st2.png"); // star icon
  private static final ImageIcon pinned = ComponentFactory.getIcon("icon.rpn.gif"); // star icon
  // ---
  // final private JCheckBox myJCheckBox = new JCheckBox("");
  private JToggleButton jToggleButton = null; // ComponentFactory.getJToggleButton("icon.view0.png", "icon.view1.png", "expand view");
  final Composer composer;
  final Musedata musedata;
  final boolean isConsistent;
  // final String myHeader;
  final boolean isHeader;
  int count;
  // final ImageIcon myImageIcon;
  public Integer myInteger;
  boolean isListed = true;

  /** @param isHeader true if myComposer.myList.get(0) == myMusedata
   * @param composer non-null
   * @param musedata */
  MusedataRow(Composer composer, Musedata musedata) {
    this.isHeader = composer.getList().get(0).equals(musedata);
    this.composer = composer;
    this.musedata = musedata;
    isConsistent = musedata.isKeyModeComplete();
    // this.myHeader = " " + myComposer.myPrefix + " ";
    // Composer myComposer = Composer.of(myMusedata);
    // myImageIcon = myComposer.myImageIcon;
    count = (int) musedata.getTagStream().count();
    // ---
    if (isHeader && 1 < composer.getList().size()) {
      jToggleButton = ComponentFactory.getJToggleButton("icon.view0.png", "icon.view1.png", "expand view");
      jToggleButton.setSelected(isListed);
      ActionListener actionListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent actionEvent) {
          // System.out.println("checkbox action " + myMusedata);
          MusedataPlugin musedataPlugin = (MusedataPlugin) abstractPlugin;
          musedataPlugin.setComposerListed(composer, jToggleButton.isSelected());
          musedataPlugin.revalidate();
        }
      };
      jToggleButton.addActionListener(actionListener);
      // myJToggleButton.setSelected(true);
      // myJToggleButton.setIcon(ComponentFactory.);
      // myJCheckBox.setSelected(true);
      // myJCheckBox.addActionListener();
      // myJCheckBox.setBorder(null);
      // myJPanel.add(myJCheckBox);
      jPanel.add(jToggleButton);
    }
  }

  @Override
  protected void render(Graphics2D graphics) {
    Dimension dimension = jComponent_getSize();
    if (myInteger != null) {
      int width = myInteger * dimension.width / count;
      graphics.setPaint(new GradientPaint(width - dimension.width / 3, 0, Colors.withAlpha(progressColor, 0), //
          width, 0, Colors.withAlpha(progressColor, 32 + 16)));
      graphics.fillRect(0, 0, width, dimension.height);
    }
    final boolean isSelected = scoreModel.musedataSet.contains(musedata);
    if (isSelected) {
      graphics.setColor(selectionRectColor);
      graphics.fill3DRect(0, 0, dimension.width, dimension.height, true);
    }
    final boolean isLoaded = Conditioner.getInstance().contains(musedata);
    // ---
    int baseline = dimension.height - 3;
    graphics.setFont(new Font(Font.DIALOG, Font.BOLD, dimension.height - 1)); // RH=13 -> -2, RH=14 -> -3
    FontMetrics fontMetrics = graphics.getFontMetrics();
    String myHeader = " " + composer.getName() + " ";
    int head = fontMetrics.stringWidth(myHeader);
    // final int icon_y = (myDimension.height - 16 + 1) / 2;
    final int icon_y = (dimension.height - 16) / 2;
    if (isHeader) {
      graphics.drawImage(composer.getImageIcon().getImage(), 2, icon_y, 16, 16, jComponent);
      // if (isHeader) {
      graphics.setColor(composerColor);
      graphics.drawString(myHeader, 2 + 16, baseline);
    }
    int cut = dimension.width - 20;
    String myNumber = "";
    if (isListed || 1 == composer.getList().size()) {
      final String string = musedata.get2ndPart();
      int name = fontMetrics.stringWidth(string);
      // myGraphics.setColor(myBoolean ? Colors.selection : opusColor);
      graphics.setColor(isLoaded ? Colors.withAlpha(Color.blue, 192) : isSelected ? opusColorSelected : opusColor);
      graphics.drawString(string, 2 + 16 + head, baseline);
      // ---
      myNumber = "" + count;
      // ---
      if (isConsistent) {
        int min = Math.min(dimension.height, 16);
        graphics.drawImage(consistent.getImage(), cut + 2, icon_y + 1, min, min, jPanel);
      }
      if (scoreModel instanceof TagModel tagModel)
        if (tagModel.sourceTag.musedata.equals(musedata)) {
          int min = Math.min(dimension.height, 16);
          int piy = (dimension.height - min) / 2; // icon_y;
          graphics.drawImage(pinned.getImage(), 2 + 16 + head + name + baseline - 8, piy, min, min, jPanel);// cut
        }
      jComponent.setToolTipText(musedata.getDescription(null));
    } else {
      int count = scoreModel.musedataSet.stream() //
          .filter(md -> composer.equals(TpfLocal.INSTANCE.composers.of(md))) //
          .mapToInt(md -> md.getTagList().size()) //
          .sum();
      // int total = myComposer.myList.stream() //
      // .mapToInt(md -> md.getTagList().size()).sum();
      if (0 < count)
        myNumber = String.format("(%d)", count);
      jComponent.setToolTipText(composer.getFullname());
    }
    graphics.drawString(myNumber, cut - fontMetrics.stringWidth(myNumber), baseline);
  }

  @Override
  public void mousePressed(MouseEvent mouseEvent) {
    scoreModel.frameGroup.musedataRow_drag = true;
    boolean myBoolean = scoreModel.musedataSet.contains(musedata);
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON1:
      if (!myBoolean)
        toggle();
      break;
    case MouseEvent.BUTTON3:
      if (myBoolean)
        toggle();
      break;
    }
  }

  @Override
  public void mouseReleased(MouseEvent myMouseEvent) {
    scoreModel.frameGroup.musedataRow_drag = false;
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    switch (mouseEvent.getButton()) {
    case MouseEvent.BUTTON2:
      GlobalSwitch.open(musedata.directory);
      break;
    }
  }

  @Override
  public void mouseEntered_protected(MouseEvent mouseEvent) {
    if (scoreModel.frameGroup.musedataRow_drag) { // myAbstractPlugin.myAbstractFrame.isFocused() &&
      boolean myBoolean = scoreModel.musedataSet.contains(musedata);
      if ((mouseEvent.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) == InputEvent.BUTTON1_DOWN_MASK && !myBoolean)
        toggle();
      if ((mouseEvent.getModifiersEx() & InputEvent.BUTTON3_DOWN_MASK) == InputEvent.BUTTON3_DOWN_MASK && myBoolean)
        toggle();
    }
  }

  private void toggle() {
    boolean myBoolean = scoreModel.musedataSet.add(musedata);
    if (!myBoolean)
      scoreModel.musedataSet.remove(musedata);
    count = (int) musedata.getTagStream().count();
    jComponent.repaint();
    // ---
    if (abstractPlugin instanceof MusedataPlugin musedataPlugin) {
      musedataPlugin.updateToolbar();
    }
  }

  @Override
  public int getPreferredRowHeight(int zoom) {
    return isHeader || isListed ? 12 + zoom : 0;
  }

  public void setListed(boolean isListed) {
    this.isListed = isListed;
    if (jToggleButton != null)
      jToggleButton.setSelected(isListed);
  }
}
