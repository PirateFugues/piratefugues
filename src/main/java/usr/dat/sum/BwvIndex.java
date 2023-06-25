// code by jph
package usr.dat.sum;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import sys.mat.IntRange;
import tpf.cfg.TpfLocal;
import tpf.dat.Composers;
import tpf.dat.Musedata;
import tpf.dat.Tag;

public class BwvIndex {
  public static int bwvMax = 1128;
  // ---
  final Pattern myPattern = Pattern.compile("\\d+");
  final Map<Integer, List<Tag>> myIndexMap;
  final NavigableMap<Musedata, IntRange> myMusedataMap = new TreeMap<>();

  public BwvIndex() {
    myIndexMap = TpfLocal.INSTANCE.composers.fromString("Bach").getList().stream() //
        .flatMap(myMusedata -> myMusedata.getTagStream()) //
        .filter(tag -> tag.title.startsWith("bwv")) //
        .collect(Collectors.groupingBy(tag -> getInt(tag.title.substring(3)), Collectors.toList()));
    // ---
    for (Musedata myMusedata : TpfLocal.INSTANCE.composers.fromString("Bach").getList()) {
      String myString = myMusedata.getDescription(null);
      int beg = myString.indexOf("(BWV");
      int end = myString.indexOf(")");
      if (beg < end) {
        int dsh = myString.indexOf("-", beg);
        int bwv0 = -1;
        int bwv1 = -1;
        try {
          if (0 < dsh) {
            bwv0 = getInt(myString.substring(beg + 5, dsh));
            bwv1 = getInt(myString.substring(dsh + 1, end));
          } else {
            bwv0 = getInt(myString.substring(beg + 5, end));
            bwv1 = bwv0;
          }
        } catch (Exception exception) {
          exception.printStackTrace();
        }
        if (0 < bwv0 && 0 < bwv1) {
          // String myNew = String.format("%04d-%04d_%s", bwv0, bwv1, myMusedata.get2ndPart());
          // System.out.println(myNew);
          myMusedataMap.put(myMusedata, new IntRange(bwv0, bwv1 + 1));
        }
      }
    }
  }

  int getInt(String myString) {
    Matcher myMatcher = myPattern.matcher(myString);
    myMatcher.find();
    return Integer.parseInt(myMatcher.group());
  }

  static void listOutOfBounds() {
    BwvIndex myBwvIndex = new BwvIndex();
    for (Entry<Integer, List<Tag>> myEntry : myBwvIndex.myIndexMap.entrySet()) {
      int bwv = myEntry.getKey();
      for (Tag tag : myEntry.getValue()) {
        Musedata myMusedata = tag.musedata;
        if (myBwvIndex.myMusedataMap.containsKey(myMusedata)) {
          if (!myBwvIndex.myMusedataMap.get(myMusedata).contains(bwv)) {
            System.out.println(tag);
          }
        } else {
          System.out.println(myMusedata);
        }
      }
    }
  }

  static void copyDirStruct() {
    for (File myFile : new File("/media/datahaki/data/TPF_sheet/bach").listFiles())
      if (myFile.isDirectory()) {
        System.out.println(myFile);
        new File("e:/mbach", myFile.getName()).mkdir();
      }
  }

  public static void main(String[] args) {
    // listOutOfBounds();
    copyDirStruct();
  }
}
