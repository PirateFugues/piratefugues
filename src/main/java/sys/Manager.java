// code by jph
package sys;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Rectangle;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.SortedSet;
import java.util.StringTokenizer;
import java.util.TreeSet;

public class Manager {
  public final List<String> remark = new LinkedList<>();
  public final List<String> execute = new LinkedList<>();
  private Properties properties = new Properties();
  private File file = null; // place to read and possibly update properties
  public boolean debug_display = true;

  public Manager(File myFile, Class<?> myClass) {
    List<String> myList = new ArrayList<>();
    while (myClass != Object.class) {
      myList.add(myClass.getName());
      myClass = myClass.getSuperclass();
    }
    Collections.reverse(myList);
    for (String myString : myList)
      load(new File(myFile, myString + ".properties"));
  }

  public Manager(Class<?> myClass) {
    this(new File("get", "properties"), myClass);
  }

  public Manager(File myFile) {
    load(myFile);
  }

  public Manager() {
  }

  public static final Charset CHARSET = Charset.forName("UTF-8");

  private void load(File myFile) {
    try {
      this.file = myFile;
      boolean myBoolean = myFile.createNewFile();
      if (myBoolean)
        System.out.println("created " + myFile);
      try (BufferedReader myBufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(myFile), CHARSET))) {
        properties.load(myBufferedReader);
      }
      // ---
      try (BufferedReader myBufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(myFile), CHARSET))) {
        String myString = null;
        while ((myString = myBufferedReader.readLine()) != null) {
          if (myString.startsWith("#"))
            remark.add(myString.substring(1).trim());
          if (myString.startsWith("!"))
            execute.add(myString.substring(1).trim());
        }
      }
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }

  public void manifest() {
    if (Objects.nonNull(file))
      try (Writer writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), CHARSET))) {
        if (!remark.isEmpty()) {
          for (String myString : remark)
            writer.write("# " + myString + '\n');
          writer.write('\n');
        }
        SortedSet<String> mySortedSet = new TreeSet<>(properties.stringPropertyNames());
        if (!mySortedSet.isEmpty()) {
          for (String myString : mySortedSet)
            writer.write(myString.trim() + "=" + properties.getProperty(myString).trim() + '\n');
          writer.write('\n');
        }
        if (!execute.isEmpty()) {
          for (String myString : execute)
            writer.write("! " + myString + '\n');
          writer.write('\n');
        }
      } catch (Exception exception) {
        exception.printStackTrace();
      }
  }

  /** @return The returned set is not backed by the Properties object. Changes to this Properties are not reflected in the set, or vice versa. */
  public Set<String> keySet() {
    return properties.stringPropertyNames();
  }

  public Set<Entry<String, String>> entrySet() { // this could be a stream, but would have to case Object -> String
    Map<String, String> map = new HashMap<>();
    properties.entrySet().stream() //
        .forEach(myEntry -> map.put((String) myEntry.getKey(), (String) myEntry.getValue()));
    return map.entrySet();
  }

  public void setProperty(String key, String value) {
    properties.setProperty(key, value);
  }

  public void setProperty(String myKey, int myInt) {
    properties.setProperty(myKey, "" + myInt);
  }

  public void remove(String myString) {
    properties.remove(myString);
  }

  public void clear() {
    properties.clear();
  }

  public boolean containsKey(String string) {
    return properties.containsKey(string);
  }

  public boolean getBoolean(String string, boolean myBoolean) {
    try {
      return Boolean.parseBoolean(properties.getProperty(string).trim());
    } catch (Exception myException) {
      error(string, myException);
    }
    return myBoolean;
  }

  public int getInteger(String string, int myInteger) {
    try {
      return Integer.parseInt(properties.getProperty(string).trim());
    } catch (Exception myException) {
      error(string, myException);
    }
    return myInteger;
  }

  public long getLong(String string, long myLong) {
    try {
      return Long.parseLong(properties.getProperty(string).trim());
    } catch (Exception myException) {
      error(string, myException);
    }
    return myLong;
  }

  public float getFloat(String string, float myFloat) {
    try {
      return Float.parseFloat(properties.getProperty(string).trim());
    } catch (Exception myException) {
      error(string, myException);
    }
    return myFloat;
  }

  public double getDouble(String string, double myDouble) {
    try {
      return Double.parseDouble(properties.getProperty(string).trim());
    } catch (Exception myException) {
      error(string, myException);
    }
    return myDouble;
  }

  public String getString(String string, String myDefault) {
    try {
      if (properties.getProperty(string) == null)
        throw new Exception("null");
      return properties.getProperty(string).trim();
    } catch (Exception myException) {
      error(string, myException);
    }
    return myDefault.trim();
  }

  public List<String> getListString(String string, String myDefault, String myDelim) {
    List<String> list = new ArrayList<>();
    StringTokenizer myStringTokenizer = new StringTokenizer(getString(string, myDefault).replace("[", "").replace("]", ""), myDelim);
    while (myStringTokenizer.hasMoreTokens())
      list.add(myStringTokenizer.nextToken().trim());
    return list;
  }

  public List<Integer> getListInteger(String string, List<Integer> myDefault) {
    List<Integer> list = new ArrayList<>();
    boolean myBoolean = containsKey(string);
    if (myBoolean) {
      StringTokenizer myStringTokenizer = new StringTokenizer(getString(string, "").replace('[', ' ').replace(']', ' ').replace(',', ' '));
      while (myStringTokenizer.hasMoreTokens()) {
        string = myStringTokenizer.nextToken();
        try {
          list.add(Integer.parseInt(string));
        } catch (Exception myException) {
          error(string, myException);
          myBoolean = false;
        }
      }
      if (myBoolean)
        return list;
    }
    return myDefault;
  }

  public Insets getInsets(String string, Insets myInsets) {
    List<Integer> list = getListInteger(string, new ArrayList<>());
    try {
      return new Insets(list.get(0), list.get(1), list.get(2), list.get(3));
    } catch (Exception myException) {
      error(string, myException);
    }
    return myInsets;
  }

  public Color getColor(String string, Color myColor) {
    List<Integer> list = getListInteger(string, new ArrayList<>());
    try {
      return new Color(list.get(0), list.get(1), list.get(2));
    } catch (Exception myException) {
      error(string, myException);
    }
    return myColor;
  }

  public Dimension getDimension(String string, Dimension myDimension) {
    List<Integer> list = getListInteger(string, new ArrayList<>());
    try {
      return new Dimension(list.get(0), list.get(1));
    } catch (Exception myException) {
      error(string, myException);
    }
    return myDimension;
  }

  Rectangle getRectangle(String string, Rectangle myRectangle) {
    List<Integer> list = getListInteger(string, new ArrayList<>());
    try {
      return new Rectangle(list.get(0), list.get(1), list.get(2), list.get(3));
    } catch (Exception myException) {
      error(string, myException);
    }
    return myRectangle;
  }

  static Set<String> error = new HashSet<>();

  private void error(String string, Exception myException) {
    if (debug_display && error.add(string)) {
      System.out.println(string + '@' + file + " error: " + myException);
      // myException.printStackTrace();
    }
  }
}
