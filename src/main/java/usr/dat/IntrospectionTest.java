// code by jph
package usr.dat;

import java.lang.reflect.Field;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ch.alpine.sonata.ScoreEntry;

class IntrospectionTest {
  double asdf = 2.3;

  static void main() throws IllegalArgumentException, IllegalAccessException {
    IntrospectionTest myIntroTest = new IntrospectionTest();
    myIntroTest.asdf = 1.23;
    for (Field myField : IntrospectionTest.class.getDeclaredFields()) {
      System.out.println(myField.getGenericType());
      System.out.println(myField + " " + myField.get(myIntroTest));
    }
    List<ScoreEntry> myL = new LinkedList<>();
    myL.add(new ScoreEntry(3, 2));
    myL.add(new ScoreEntry(13, 1));
    myL.add(new ScoreEntry(20, 4));
    myL.add(new ScoreEntry(7, 2));
    myL.add(new ScoreEntry(9, 2));
    Map<Integer, List<ScoreEntry>> myM = myL.stream().collect(Collectors.groupingBy(se -> se.voice()));
    System.out.println(myM);
  }
}
