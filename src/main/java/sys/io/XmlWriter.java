// code by jph
package sys.io;

import java.io.Writer;
import java.util.Stack;

public abstract class XmlWriter {
  /** preallocated buffer of spaces */
  private static final String SPACING = " ".repeat(32);

  public static String convertChars(String myString) {
    
    myString = myString.replaceAll("<", "&lt;");
    myString = myString.replaceAll(">", "&gt;");
    return myString;
  }

  private final Writer writer;
  private final Stack<String> stack = new Stack<>();

  public XmlWriter(Writer writer) {
    this.writer = writer;
  }

  protected void push(String string) throws Exception {
    writeln("<" + string + ">");
    stack.push(string);
  }

  protected void push(String string, String params) throws Exception {
    writeln("<" + string + " " + params + ">");
    stack.push(string);
  }

  protected void pop(String myString) throws Exception {
    String verify = stack.peek(); // the object at the top of this stack without removing it from the stack
    if (!verify.equals(myString))
      throw new RuntimeException(myString + ", but expected: " + verify);
    pop();
  }

  protected void pop() throws Exception {
    String string = stack.pop();
    writeln("</" + string + ">");
  }

  protected void content(String string) throws Exception {
    writeln(convertChars(string));
  }

  protected void writeln(String string) throws Exception {
    writer.write(SPACING.substring(0, stack.size()) + string);
    writer.write('\n');
  }

  protected boolean isStackEmpty() {
    return stack.isEmpty();
  }

  protected void checkStackEmpty() {
    if (!isStackEmpty())
      new RuntimeException("stack not empty").printStackTrace();
  }

  protected void flush() throws Exception {
    writer.flush();
  }

  protected void close() throws Exception {
    writer.close();
    // ---
    checkStackEmpty();
  }
}
