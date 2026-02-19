// code by jph
package usr.dat.jrp;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import ch.alpine.tensor.ext.PathName;
import tpf.dat.Musedata;
import tpf.dat.Musedatas;

class JosquinProject {
  // TODO TPF NONO
  static final File root = new File("/media/datahaki/media/resource/josquin");
  static final String prefix = "Renaissance";
  // ---
  // {com=Renaissance_Compere, bus=Renaissance_Busnoys, rue=Renaissance_Rue, ...
  final Map<String, Musedata> myMap = new HashMap<>();
  int limit = 2000;

  JosquinProject() {
    for (Musedata myMusedata : Musedatas.allValues())
      if (myMusedata.get1stPart().equalsIgnoreCase(prefix))
        myMap.put(myMusedata.get2ndPart().substring(0, 3).toLowerCase(), myMusedata);
  }

  /** MusicXml is the preferred source format. The files are obtained online.
   * 
   * @return */
  Stream<File> streamOriginalXmlFiles() {
    return streamXmlFiles(new File(JosquinProject.root, "musicxml"));
  }

  /** Several original MusicXml files have inconsistencies. In order to standardize the encoding, each file is parsed by
   * MuseScore and stored again as MusicXml.
   * 
   * @return */
  Stream<File> streamMscoreXmlFiles() {
    return streamXmlFiles(new File(JosquinProject.root, "mscore"));
  }

  private Stream<File> streamXmlFiles(File myDirectory) {
    return Stream.of(myDirectory.listFiles()) //
        .filter(myFile -> PathName.of(myFile.toPath()).hasExtension("xml")) //
        .sorted() //
        .limit(limit);
  }
  // public static void main(String[] args) {
  // JosquinProject myJosquinProject = new JosquinProject();
  // System.out.println(myJosquinProject.myMap);
  // }
}
