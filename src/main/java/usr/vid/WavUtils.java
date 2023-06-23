// code by jph
package usr.vid;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import sys.mat.IntRange;

public enum WavUtils {
  ;
  public static void cropSilence(File file, File myDest) {
    try {
      int offset = 0;
      try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(file)) {
        final int frames = (int) audioInputStream.getFrameLength();
        // System.out.println(myAudioInputStream.getFormat());
        byte[] myByte = new byte[audioInputStream.available()];
        audioInputStream.read(myByte);
        // myAudioInputStream.close();
        ByteBuffer byteBuffer = ByteBuffer.wrap(myByte).order(ByteOrder.LITTLE_ENDIAN);
        // ---
        final int header = 44100; // 2 sec
        int max = 0;
        for (@SuppressWarnings("unused")
        int __ : IntRange.positive(header * 2))
          max = Math.max(max, Math.abs(byteBuffer.getShort()));
        max *= 2;
        // ---
        System.out.println(String.format("silence threshold: %d/%d", max, 32768));
        for (@SuppressWarnings("unused")
        int __ : IntRange.positive(frames)) {
          int s0 = Math.abs(byteBuffer.getShort());
          int s1 = Math.abs(byteBuffer.getShort());
          if (max < s0 && max < s1)
            break;
        }
        offset = byteBuffer.position() / 4;
        offset -= 512 * 2;
        System.out.println(String.format("audio begin        %9d", offset));
        System.out.println(String.format("                of %9d", frames));
      }
      try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(file)) {
        audioInputStream.read(new byte[4 * offset]);
        AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, myDest);
        audioInputStream.close();
      }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
  }
}
