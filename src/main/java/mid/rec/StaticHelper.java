// code by jph
package mid.rec;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

enum StaticHelper {
  ;
  public static String format(byte[] message) {
    return IntStream.range(0, message.length) //
        .mapToObj(index -> String.format("%02x", message[index])) //
        .collect(Collectors.joining(" "));
  }
}
