// code by jph
package sys.io;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class XmlReader {
  /** guess UTF-8 ideally the charset should be taken from the first line, for instance:
   * <?xml version="1.0" encoding='UTF-8' standalone='no' ?> */
  public static final Charset CHARSET = Charset.forName("UTF-8");
  // ---
  private Stack<String> stack = null;
  private int line;

  /** override to access comments
   * 
   * @param group */
  protected void comment(String group) {
    // empty by default
  }

  /** @param token
   * @param string is trimmed
   * @throws Exception */
  protected abstract void string(String token, String string) throws Exception;

  protected abstract void pop(String token) throws Exception;

  /** myToken != peek()
   * 
   * @param token
   * @param group
   * @throws Exception */
  protected abstract void pushpop(String token, String group) throws Exception;

  protected abstract void push(String token, String group) throws Exception;

  /** @param inputStream is not closed inside parse function, but should to be closed outside
   * to allow for processing of ZipEntry
   * @throws Exception */
  public final void parse(InputStream inputStream) throws Exception {
    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, CHARSET));
    stack = new Stack<>();
    line = 0;
    Pattern pattern = Pattern.compile("<.+?>");
    StringBuffer lineBuffer = new StringBuffer();
    String myLine;
    try {
      while ((myLine = bufferedReader.readLine()) != null) {
        lineBuffer.append(myLine);
        // String myString = myStringBuilder.toString();
        Matcher matcher = pattern.matcher(lineBuffer);
        while (matcher.find()) {
          StringBuffer stringBuffer = new StringBuffer();
          matcher.appendReplacement(stringBuffer, "");
          {
            String content = stringBuffer.toString().trim();
            if (!content.isEmpty())
              if (stack.isEmpty()) {
                System.out.println("[" + line + "] " + lineBuffer);
                System.out.println(content);
              } else {
                String token = stack.pop();
                string(token, convertAmps(content));
                stack.push(token);
              }
          }
          // ---
          String group = matcher.group();
          if (group.startsWith("</")) { // closure
            String token = group.substring(2).split(" |>")[0];
            String verif = stack.pop();
            if (!verif.equals(token))
              throw new Exception(verif + " != " + token);
            pop(token);
          } else //
          if (group.startsWith("<!") || group.startsWith("<?")) { // comment
            comment(group);
          } else //
          if (group.endsWith("/>")) {
            String token = group.substring(1).split(" |/")[0];
            // myStack.push(myToken);
            pushpop(token, group);
            // myStack.pop();
          } else { // opening
            String token = group.substring(1).split(" |>")[0];
            push(token, group);
            stack.push(token);
          }
        }
        lineBuffer = new StringBuffer();
        matcher.appendTail(lineBuffer);
        ++line;
      }
      if (!stack.isEmpty()) {
        throw new Exception("xml file corrupt: " + stack);
      }
    } finally {
      stack = null;
    }
  }

  protected static String getValue(String group, String key) {
    Pattern pattern = Pattern.compile("\\s" + key + "\\s*=");
    Matcher matcher = pattern.matcher(group);
    if (matcher.find()) {
      int beg = group.indexOf('\"', matcher.end()) + 1;
      int end = group.indexOf('\"', beg);
      return group.substring(beg, end);
    }
    return null;
  }

  protected int getLine() {
    return line;
  }

  protected String peek() {
    return stack.peek();
  }

  protected boolean contains(String token) {
    return stack.contains(token);
  }

  public static String convertAmps(String string) {
    string = string.replaceAll("&lt;", "<");
    string = string.replaceAll("&gt;", ">");
    string = string.replaceAll("&apos;", "'");
    return string;
  }
}
