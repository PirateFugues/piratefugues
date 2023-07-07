// code by jph
package tpf.prj.mat;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.MousePosition;
import ch.alpine.bridge.awt.WindowBounds;
import ch.alpine.bridge.swing.SpinnerLabel;
import eng.enc.ly.LilypondWriter;
import eng.scr.Score;
import mid.put.rmi.RuntimeMidiPut;
import sys.gui.WindowAncestor;
import tmp.Manager;
import tpf.cfg.LocalStatic;
import tpf.dat.TagIO;
import tpf.eng.mod.AudioConfiguration;
import tpf.eng.mod.ScoreModel;
import tpf.gui.ComponentFactory;
import tpf.gui.ZoomSpinner;
import tpf.gui.dat.EncodingIcon;
import tpf.gui.win.AbstractFrame;
import tpf.gui.win.WindowType;
import tpf.plg.Plugin;
import tpf.prj.bas.Condition;

/** does not stop any playing audio */
public class MatchDialog {
  public static final Set<Plugin> plugin_set = EnumSet.of(Plugin.Editor, Plugin.Tower);
  // ObjProp: various
  final Manager manager = LocalStatic.getUserManager(getClass());
  Plugin plugin;
  public int zoom = manager.getInteger("Zoom", 0);
  final MatchList matchList;
  final JDialog jDialog;
  final String myHeader;
  final JList<MatchItem> jList;
  JPanel jPanel = new JPanel(new BorderLayout());
  /** model of currently displayed score */
  private ScoreModel scoreModel = null;
  private AbstractFrame abstractFrame = null;

  private MatchDialog(MatchList matchList) {
    this.matchList = matchList;
    try {
      plugin = Plugin.valueOf(manager.getString("Plugin", "Editor"));
    } catch (Exception e) {
      // ---
    }
    if (plugin == null)
      plugin = Plugin.Editor;
    // ---
    jDialog = new JDialog(null, Dialog.ModalityType.APPLICATION_MODAL);
    myHeader = matchList.getTitle() + " [" + matchList.collection.size() + " found]";
    jDialog.setTitle(myHeader);
    jDialog.setIconImage(ComponentFactory.getIcon("icon32/sonic.png").getImage());
    jList = new JList<>(new Vector<>(matchList.collection));
    jList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    jList.addListSelectionListener(myListSelectionEvent -> {
      if (!myListSelectionEvent.getValueIsAdjusting())
        validatePanel();
    });
    jList.setSelectedIndex(0);
    jList.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent keyEvent) {
        switch (keyEvent.getKeyChar()) {
        case ' ':
          if (scoreModel != null) {
            AudioConfiguration audioConfiguration = scoreModel.audioModel.getAudioConfiguration(scoreModel.myScore.voices);
            scoreModel.audioModel.togglePlay(audioConfiguration);
          }
          break;
        }
      }
    });
    Container container = jDialog.getContentPane();
    container.setLayout(new BorderLayout());
    {
      JPanel jPanel = new JPanel(new BorderLayout()); // holds list
      JScrollPane jScrollPane = new JScrollPane(jList, //
          ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, //
          ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
      jPanel.add("Center", jScrollPane);
      {
        JToolBar jToolBar = ComponentFactory.createJToolBar();
        SpinnerLabel<Plugin> spinnerLabel = SpinnerLabel.of(new LinkedList<>(plugin_set));
        spinnerLabel.addSpinnerListener(this::setPlugin);
        spinnerLabel.addToComponent(jToolBar, "plugin");
        spinnerLabel.setValue(plugin);
        ZoomSpinner.install(jToolBar, zoom, this::setZoom);
        JButton jButton = ComponentFactory.createJButton("icon.lyb.png", "export matches to " + LilypondWriter.class.getSimpleName());
        jButton.addActionListener(actionEvent -> MatchExport.of(matchList));
        jToolBar.add(jButton);
        jPanel.add("North", jToolBar);
      }
      container.add("West", jPanel);
    }
    container.add("Center", jPanel);
    Dimension dimension = new Dimension(1280, 600);
    Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
    Point point = MousePosition.get().orElseThrow();
    point.x = Math.min(point.x, screen.width - dimension.width); // oh well: all effort in vain
    point.y = Math.min(point.y, screen.height - dimension.height);
    File file = new File(LocalStatic.getBranch("properties"), "bounds_" + getClass().getSimpleName() + ".properties");
    WindowBounds.persistent(jDialog, file);
    jDialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent windowEvent) { // when the window close "x" is pressed
        RuntimeMidiPut.INSTANCE.getMidiPut().stopSequencers();
        Rectangle rectangle = jDialog.getBounds();
        manager.setProperty("Bounds", rectangle.x + " " + rectangle.y + " " + rectangle.width + " " + rectangle.height);
        manager.manifest();
        // System.out.println("closing");
        if (scoreModel != null)
          scoreModel.close(); // need to stop timer etc
      }

      @Override
      public void windowClosed(WindowEvent myWindowEvent) {
        // System.out.println("windowClosed");
      }
    });
  }

  public void setZoom(int zoom) {
    this.zoom = zoom;
    manager.setProperty("Zoom", "" + zoom);
    if (abstractFrame != null)
      abstractFrame.setZoom(zoom);
  }

  public void setPlugin(Plugin plugin) {
    this.plugin = plugin;
    manager.setProperty("Plugin", "" + plugin);
    validatePanel();
  }

  private void validatePanel() {
    if (scoreModel != null)
      scoreModel.close(); // need to stop timer etc
    scoreModel = null;
    abstractFrame = null;
    // ---
    MatchItem matchItem = jList.getSelectedValue();
    Score score = TagIO.read(matchItem.tag());
    scoreModel = new ScoreModel(new Manager(), score, Condition.matcherDefault) {
      @Override
      public void manualClose() {
        // System.out.println("manual closed");
        jDialog.setVisible(false);
        jDialog.dispose();
      }
    };
    scoreModel.displayConfiguration.redline_ticks = matchItem.scoreEntry().ticks();
    scoreModel.displayConfiguration.matchRange = matchItem.ticksRange();
    scoreModel.audioModel.setSelectionStart(matchItem.ticksRange().min());
    scoreModel.audioModel.setSelectionEnd(matchItem.ticksRange().max());
    abstractFrame = WindowType.customizedFrame("COMPOSER", scoreModel, EnumSet.of(Plugin.Editor, Plugin.Tower));
    abstractFrame.setPlugin(plugin);
    abstractFrame.setZoom(zoom);
    scoreModel.metaSubscribers.forEach(myMetaSubscriber -> myMetaSubscriber.changed(score));
    scoreModel.fireChange(0, score.ticks());
    int ticks_unit = abstractFrame.getTicks_unit();
    // System.out.println(myMatchItem.ticks * ticks_unit - 200);
    // System.out.println( myMatchItem.myTicksRange.min * ticks_unit);
    abstractFrame.getAbstractPlugin().jViewport.setViewPosition( //
        new Point(Math.max(0, Math.min(matchItem.scoreEntry().ticks() * ticks_unit - 160, matchItem.ticksRange().min() * ticks_unit)), 0));
    scoreModel.frameGroup.list.add(abstractFrame);
    jPanel.removeAll();
    //
    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append(matchItem.tag() + "\u3000");
    stringBuilder.append("(in " + score.keySignature);
    if (score.isKeyModeValid)
      stringBuilder.append(" " + score.keyMode());
    stringBuilder.append(")\u3000");
    stringBuilder.append(score.title + "\u3000" + score.comment);
    // number rows are absent because projections are missing
    {
      JLabel jLabel = new JLabel(stringBuilder.toString());
      jLabel.setIcon(EncodingIcon.MAP.get(matchItem.tag().getEncoding()));
      jLabel.setPreferredSize(new Dimension(400, 28));
      // jLabel.setBackground(Color.WHITE);
      jLabel.setOpaque(true);
      WindowAncestor.movesBy(jLabel);
      jPanel.add("North", jLabel);
    }
    jPanel.add("Center", abstractFrame.getAbstractPlugin().jScrollPane); // required for correct scroll bar behavior
    jPanel.validate();
    // myJDialog.setTitle();
  }

  private void show() {
    if (jDialog.isUndecorated())
      try {
        // AWTUtilities.setWindowOpaque(jDialog, false);
        // AWTUtilities.setWindowOpacity(jDialog, 0.5f);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    jDialog.setVisible(true);
  }

  public static void browse(MatchList matchList) {
    if (!matchList.isEmpty())
      new MatchDialog(matchList).show();
  }
}
