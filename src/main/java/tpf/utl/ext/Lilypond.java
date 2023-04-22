// code by jph
// http://www.javacreed.com/running-a-batch-file-with-processbuilder/
package tpf.utl.ext;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

import sys.Filename;
import sys.OperatingSystem;
import sys.ProcessManager;
import tpf.Local;
import tpf.LocalItem;
import tpf.ThePirateFugues;

/** We write "Lilypond" since it represents a single concept (the official spelling is "LilyPond").
 * 
 * Quote from:
 * 
 * <pre>
 * GNU Lilypond 2.19.13
 * Usage: lilypond [OPTION]... FILE...
 * 
 * Typeset music and/or produce MIDI from FILE.
 * LilyPond produces beautiful music notation. For more information, see http://lilypond.org
 * 
 * Options:
 * -d, --define-default=SYM[=VAL] set Scheme option SYM to VAL (default: #t). Use -dhelp for help.
 * -e, --evaluate=EXPR evaluate scheme code
 * -f, --formats=FORMATs dump FORMAT,... Also as separate options:
 * --pdf generate PDF (default)
 * --png generate PNG
 * --ps generate PostScript
 * -h, --help show this help and exit
 * -H, --header=FIELD dump header field FIELD to file named BASENAME.FIELD
 * -I, --include=DIR add DIR to search path
 * -i, --init=FILE use FILE as init file
 * -l, --loglevel=LOGLEVEL print log messages according to LOGLEVEL. Possible values are: NONE, ERROR, WARNING, BASIC, PROGRESS, INFO (default) and DEBUG.
 * -o, --output=FILE or FOLDER
 * Set the default output file to FILE or, if a folder with that name exists,
 * direct the output to FOLDER, taking the file name from the input file.
 * The appropriate suffix will be added (e.g. .pdf for pdf) in both cases.
 * --relocate relocate using directory of lilypond program
 * -s, --silent no progress, only error messages (equivalent to loglevel=ERROR)
 * -v, --version show version number and exit
 * -V, --verbose be verbose (equivalent to loglevel=DEBUG)
 * -w, --warranty show warranty and copyright
 * 
 * Report bugs via http://post.gmane.org/post.php?group=gmane.comp.gnu.lilypond.bugs
 * </pre>
 * 
 * Course of development: <a href="http://code.google.com/p/lilypond/issues/list">link</a>.
 * 
 * List of known bugs and discussions: <a href="http://news.gmane.org/gmane.comp.gnu.lilypond.bugs">link</a>.
 * 
 * Bugs reported by {@link ThePirateFugues}: <a href="http://code.google.com/p/lilypond/issues/detail?id=3790">3790</a>. */
public class Lilypond {
  static final Set<String> extensions = new HashSet<>(Arrays.asList("bat", "log", "svg", "png", "pdf"));

  private static String getExecutable() {
    return Local.getInstance().getFile(LocalItem.Lilypond).toString();
  }

  public static String version() {
    ProcessManager processManager = new ProcessManager(new ProcessBuilder(Arrays.asList(getExecutable(), "--version")));
    try {
      Process process = processManager.executeSafeWaitFor(Local.getInstance().getProcessFile(Lilypond.class));
      try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
        return bufferedReader.lines().findFirst().get();
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return null;
  }

  /** @param myTitle
   * @param myExt e.g. "png"
   * @return */
  public static Collection<File> getPageFiles(String myTitle, final String myExt) {
    final String string = myTitle + "-page";
    NavigableMap<Integer, File> navigableMap = new TreeMap<>();
    for (File file : Local.getInstance().getExportBranch("lilypond").listFiles(new FileFilter() {
      @Override
      public boolean accept(File file) {
        Filename filename = new Filename(file);
        return filename.title().startsWith(string) //
            && filename.extension().equalsIgnoreCase(myExt);
      }
    })) {
      Filename filename = new Filename(file);
      int myInt = Integer.parseInt(filename.title().substring(string.length()));
      navigableMap.put(myInt, file);
    }
    return navigableMap.values();
  }

  public List<File> getFiles() {
    return Arrays.asList(directory.listFiles(new FileFilter() {
      @Override
      public boolean accept(File file) {
        if (file.isFile()) {
          Filename filename = new Filename(file);
          return (filename.title().equals(myFilename.title()) //
              || filename.title().startsWith(myFilename.title() + "-page")) //
              && extensions.contains(filename.extension().toLowerCase());
        }
        return false;
      }
    }));
  }

  final File lyFile;
  final Filename myFilename;
  final File directory;
  public boolean delete_old = false;
  /** Create preview images in addition to normal output. */
  public boolean preview = false;
  /** Generate pictures of each page, in PNG format. This implies --ps. The resolution in DPI of the image may be set with -dresolution=110. */
  public boolean png = false;
  /** Scalable Vector Graphics. This creates a single SVG file, without embedded fonts, for every page of output. It is recommended to install the Century
   * Schoolbook fonts, included with your LilyPond installation, for optimal rendering. Under UNIX, simply copy these fonts from the LilyPond directory
   * (typically /usr/share/lilypond/VERSION/fonts/otf/) to ~/.fonts/. The SVG output should be compatible with any SVG editor or user agent. There is also an
   * option svg-woff for use of woff font files in the SVG backend. */
  public boolean svg = false;
  /** Generate PDF. This implies --ps. */
  public boolean pdf = false;
  /** default 101 */
  private String resolution = null;
  // final FileFilter myFileFilter =

  /** @param lyFile lilypond .ly file */
  public Lilypond(File lyFile) {
    this.lyFile = lyFile;
    myFilename = new Filename(lyFile);
    directory = lyFile.getParentFile();
  }

  /** <pre>
   * 1920x1080: 254 (because 1 inch = 2.54 cm = 25.4 mm)
   * 1280x0720: 169.333
   * </pre> */
  public void setResolutionFor1280x720() {
    resolution = "169.333";
  }

  /** Function clears previous png and pdf files in the directory of myFile. Then, a batch file is generated and executed to process the ly file. The console
   * output by Lilypond is redirected to a log file. */
  public void compile() {
    /** delete old files */
    if (delete_old)
      for (File file : getFiles()) {
        System.out.println("delete " + file);
        file.delete();
      }
    // ---
    List<String> list = new ArrayList<>();
    list.add(getExecutable());
    if (resolution != null)
      list.add("-dresolution=" + resolution);
    list.add("-dno-point-and-click"); // drops all hyper-links, resulting in significantly smaller
                                      // pdf files
    // for transparency use:
    // myList.add("-dpixmap-format=pngalpha"); // (does not work with all resolutions!)
    // ---
    if (OperatingSystem.TYPE.equals(OperatingSystem.LINUX)) {
      // set resolution for generating PNG pixmaps to given value (in dpi):
      // http://lilypond.org/doc/v2.19/Documentation/usage/command_002dline-usage#advanced-command-line-options-for-lilypond
      list.add("-danti-alias-factor=4");
    }
    if (preview) {
      /** according to doc, useful in combination with preview */
      list.add("-dno-print-pages");
      list.add("-dno-include-book-title-preview");
      list.add("-dpreview"); // produces .. of first system
    }
    if (svg)
      list.add("-dbackend=svg");
    if (png)
      list.add("--png");
    if (pdf)
      list.add("--pdf");
    list.add(lyFile.getName());
    // ---
    ProcessManager processManager = new ProcessManager(new ProcessBuilder(list));
    try {
      processManager.executeSafeWaitFor(lyFile);
    } catch (Exception myException) {
      myException.printStackTrace();
    }
    // myProcessBuilder.redirectError(myFilename.withExtension("log"));
  }
}
