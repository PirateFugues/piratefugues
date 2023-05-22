// code by jph
package tpf.mid.seq;

import java.io.File;

import mid.MidiListing;
import sys.Filename;

public enum MidiListings {
  ;
  /** @param file
   * @throws Exception when file is not valid MIDI format */
  public static File defaultExport(File file) throws Exception {
    File myListFile = new Filename(file).withExtension("listing.txt");
    new MidiListing(file).exportTo(myListFile);
    return myListFile;
  }

  /** @param file
   * @throws Exception when file is not valid MIDI format */
  public static File defaultExportHtml(File file) throws Exception {
    File myListFile = new Filename(file).withExtension("listing.html");
    new MidiListing(file).exportToHtml(myListFile);
    return myListFile;
  }
}
