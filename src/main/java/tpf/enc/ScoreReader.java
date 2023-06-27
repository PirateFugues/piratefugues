// code by jph
package tpf.enc;

import java.io.File;

import eng.scr.Score;

public interface ScoreReader {
  Score get(File file) throws Exception;
}
