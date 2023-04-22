// code by jph
package tpf.gui.win;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.ScreenInsets;
import ch.alpine.bridge.awt.ScreenRectangle;
import sys.BuildInfo;
import sys.Manager;
import sys.OperatingSystem;
import sys.gui.ComponentFactory;
import tpf.Local;
import tpf.LocalItem;
import tpf.eng.mod.ScoreModel;
import tpf.eng.mod.TagModel;
import tpf.gui.SplashImage;
import tpf.gui.Textures;
import tpf.gui.ZoomSpinner;
import tpf.plg.AbstractPlugin;
import tpf.plg.Plugin;

public abstract class AbstractFrame {
  public final Manager manager = Local.getInstance().getUserManager(WindowType.class.getSimpleName() + "." + getWindowName().toLowerCase());
  public final JDialog jDialog = new JDialog(null, Dialog.ModalityType.MODELESS);
  public final ScoreModel scoreModel;
  public final JPanel contentPane = new JPanel(new BorderLayout());
  public int myViewportX = 0;
  // ---
  // public static final IntRange zoom_max = new IntRange(0, 7);
  public int zoom = manager.getInteger(getScreenProperty("Zoom"), 0);
  final JPanel centerTop = new JPanel(new BorderLayout()); // only holds toolbar of plugin
  public final JToolBar jToolBarWest = ComponentFactory.getJToolBar(true);
  public final ButtonGroup buttonGroup = new ButtonGroup();
  final JToolBar jToolBarEast = ComponentFactory.getJToolBar(true);
  // final SpinnerLabel<Integer> mySpinnerLabelZoom;
  public final JPanel centerPanel = new JPanel(new BorderLayout());
  private Integer height_max = null;
  // ---
  public final Map<Plugin, AbstractPlugin> abstractPlugins = new EnumMap<>(Plugin.class);
  /** selected plugin */
  private Plugin plugin;
  private Plugin pluginPrev = null;

  // ---
  public AbstractFrame(ScoreModel scoreModel, Set<Plugin> pluginSet) {
    this.scoreModel = scoreModel;
    jDialog.setIconImage(ComponentFactory.getIcon("window" + File.separator + "window." + getWindowName().toLowerCase() + ".png").getImage());
    jDialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    jDialog.setContentPane(contentPane);
    try {
      List<Integer> list = manager.getListInteger(getScreenProperty("Bounds"), Arrays.asList(100, 100, 600, 600));
      jDialog.setBounds(new ScreenRectangle().allVisible(list.get(0), list.get(1), list.get(2), list.get(3)));
    } catch (Exception exception) {
      jDialog.setBounds(100, 100, 600, 600);
    }
    jDialog.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent windowEvent) {
        jDialog.setVisible(false);
      }
    });
    // ---
    jToolBarWest.setLayout(new FlowLayout(FlowLayout.LEFT, 2, 0));
    for (Plugin plugin : pluginSet) {
      AbstractPlugin abstractPlugin = plugin.supplier.get();
      abstractPlugin.abstractFrame = this;
      abstractPlugin.scoreModel = scoreModel;
      // ---
      Textures.getInstance().paint(abstractPlugin);
      // ---
      abstractPlugins.put(plugin, abstractPlugin);
      buttonGroup.add(abstractPlugin.jToggleButtonPlugin);
      jToolBarWest.add(abstractPlugin.jToggleButtonPlugin);
    }
    // ---
    ZoomSpinner.install(jToolBarEast, zoom, this::setZoom);
    // ---
    {
      final JButton jButton = ComponentFactory.getJButton("icon.exp.png", "options menu");
      jButton.addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent mouseEvent) {
          new TagMenu((TagModel) scoreModel, getAbstractPlugin()).southEast(jButton);
        }
      });
      if (scoreModel instanceof TagModel)
        jToolBarEast.add(jButton);
    }
    // ---
    JPanel jPanel = new JPanel(new BorderLayout());
    jPanel.add("West", jToolBarWest);
    jPanel.add("Center", centerTop);
    jPanel.add("East", jToolBarEast);
    contentPane.add("North", jPanel);
    contentPane.add("Center", centerPanel);
    // ---
    for (Entry<Plugin, AbstractPlugin> entry : abstractPlugins.entrySet()) {
      AbstractPlugin abstractPlugin = entry.getValue();
      abstractPlugin.completeDesign();
    }
    // ---
    {
      Manager manager = scoreModel.manager;
      String string = getWindowName().toString();
      myViewportX = manager.getInteger(string + ".JViewport.ticks", 0);
      if (!pluginSet.isEmpty()) {
        Plugin myDefault = pluginSet.iterator().next();
        try {
          Plugin plugin = Enum.valueOf(Plugin.class, manager.getString(string + ".Plugin", "" + myDefault));
          setPlugin(pluginSet.contains(plugin) ? plugin : myDefault);
        } catch (Exception exception) {
          System.out.println("correct plugin to " + myDefault);
          setPlugin(myDefault);
        }
      }
    }
    scoreModel.displayConfiguration.stringSubscribers.add( //
        myString -> jDialog.setTitle(getTitle() + (myString.isEmpty() ? "" : " " + myString)));
  }

  private String getTitle() {
    return scoreModel.getTitle() + " :: [" + plugin.toString().toLowerCase() + "]";
  }

  /** override setPlugin to have a change listener
   * 
   * @param plugin */
  public boolean setPlugin(Plugin plugin) {
    if (!plugin.equals(this.plugin)) {
      if (abstractPlugins.containsKey(plugin)) {
        this.plugin = plugin;
        pluginPrev = null;
        jDialog.setTitle(getTitle());
        AbstractPlugin abstractPlugin = getAbstractPlugin();
        final int copy = myViewportX;
        // ---
        Dimension dimension = abstractPlugin.initSizeBasedOnZoom(zoom);
        centerTop.removeAll();
        centerTop.add(abstractPlugin.jToolBar);
        // repaint and validate are necessary:
        centerTop.repaint();
        centerTop.validate();
        // ---
        centerPanel.removeAll();
        centerPanel.add(abstractPlugin.jScrollPane);
        // repaint and validate are necessary:
        centerPanel.repaint();
        centerPanel.validate();
        // ---
        abstractPlugin.jToggleButtonPlugin.setSelected(true);
        updateFrameHeight(dimension.height);
        // ---
        myViewportX = copy;
        abstractPlugin.notifySelected();
        abstractPlugin.notifyActive(this);
        return true;
      }
      throw new RuntimeException("plugin " + plugin + " not available");
    }
    return false;
  }

  public void setZoom(int zoom) {
    this.zoom = zoom;
    // zoom = zoom_max.getMinMax2(myInt);
    manager.setProperty(getScreenProperty("Zoom"), "" + zoom);
    // mySpinnerLabelZoom.setValue(zoom);
    validateSize();
  }

  public void validateSize() {
    AbstractPlugin myAbstractPlugin = getAbstractPlugin();
    Dimension myDimension = myAbstractPlugin.initSizeBasedOnZoom(zoom);
    // first update dialog height, then revalidate. the order minimized drawing effort:
    updateFrameHeight(myDimension.height);
    myAbstractPlugin.rowPanelHeader.jPanel.revalidate();
    myAbstractPlugin.rowPanelCenter.jPanel.revalidate();
  }

  public KeyListener keyListener = new KeyAdapter() {
    @Override
    public void keyPressed(KeyEvent myKeyEvent) {
      List<Plugin> myList = new ArrayList<>(abstractPlugins.keySet());
      int index = myKeyEvent.getKeyCode() - KeyEvent.VK_F1;
      if (0 <= index && index < myList.size()) {
        Plugin myTarget = myList.get(index);
        if (abstractPlugins.get(myTarget).jToggleButtonPlugin.isEnabled())
          setPlugin(myTarget);
      }
    }

    @Override
    public void keyTyped(KeyEvent myKeyEvent) {
      if ((myKeyEvent.getModifiersEx() & InputEvent.CTRL_DOWN_MASK) == InputEvent.CTRL_DOWN_MASK) {
        switch (myKeyEvent.getKeyChar()) {
        case 16: // ctrl + p
          if (BuildInfo.INSTANCE.isDevelopmentVersion()) {
            File splash_file = new File(Local.getInstance().getBranch(LocalItem.USER, "splash"), "oldpaper4.jpg");
            SplashImage.create("Some", splash_file);
          }
          break;
        }
      }
    }
  };

  public int updateFrameHeight(int height) {
    height += Math.max(jToolBarWest.getPreferredSize().height, jToolBarEast.getPreferredSize().height);
    height += 10; // this used to be 13
    // height += 3; // border of scroll
    height += getAbstractPlugin().addToHeight();
    if (!jDialog.isUndecorated())
      height += OperatingSystem.isLinux() ? 16 : 28; // used to be 28
    jDialog.setSize(new Dimension(jDialog.getSize().width, Math.min(height, getHeightMax())));
    return height;
  }

  private int getHeightMax() {
    if (height_max == null) {
      Dimension myScreen = Toolkit.getDefaultToolkit().getScreenSize();
      Insets myInsets = ScreenInsets.of(0, 0);
      // System.out.println(myScreen);
      // System.out.println(myInsets);
      height_max = myScreen.height - myInsets.top - myInsets.bottom;
      if (OperatingSystem.isLinux())
        height_max -= 50;
    }
    return height_max;
  }

  /** different criteria for score and repertoire views
   * 
   * @return */
  public final int getJComponentWidth() {
    return getAbstractPlugin().getJComponentWidth();
  }

  public final int getTicks_unit() {
    return getAbstractPlugin().getTicks_unit(zoom);
  }

  public final void manifest() {
    // score
    {
      Manager myManager = scoreModel.manager;
      String myString = getWindowName().toString();
      myManager.setProperty(myString + ".JViewport.ticks", "" + myViewportX);
      myManager.setProperty(myString + ".Plugin", plugin.toString());
    }
    // plugin
    Rectangle myRectangle = jDialog.getBounds();
    manager.setProperty(getScreenProperty("Bounds"), myRectangle.x + " " + myRectangle.y + " " + myRectangle.width + " " + myRectangle.height);
    manager.setProperty(getScreenProperty("Zoom"), "" + zoom);
    manager.manifest();
  }

  protected void destroy() {
    jDialog.setVisible(false);
    jDialog.dispose();
  }

  /** @return instance of selected plugin */
  public AbstractPlugin getAbstractPlugin() {
    return abstractPlugins.get(plugin);
  }

  private static String getScreenProperty(String myString) {
    Dimension myScreen = Toolkit.getDefaultToolkit().getScreenSize();
    return myString + "." + myScreen.width + "x" + myScreen.height;
  }

  public void setCanSwitchPlugin(boolean myBoolean) {
    for (Entry<Plugin, AbstractPlugin> myEntry : abstractPlugins.entrySet())
      myEntry.getValue().jToggleButtonPlugin.setEnabled(myBoolean || myEntry.getKey().equals(plugin));
  }

  public abstract String getWindowName();

  public final Point getViewpoint() {
    return new Point(myViewportX, 0);
  }

  public void push(Plugin myPluginNew) {
    final Plugin myCopy = plugin;
    setPlugin(myPluginNew);
    pluginPrev = myCopy;
  }

  public void pop() {
    if (pluginPrev != null)
      setPlugin(pluginPrev);
  }
}
