// code by jph
package tpf.enc;

import java.io.File;

import tpf.eng.mus.Score;

public interface ScoreReader {
  Score get(File file) throws Exception;
}
