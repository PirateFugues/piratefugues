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
  public static void cropSilence(File myFile, File myDest) {
    try {
      int offset = 0;
      try (AudioInputStream myAudioInputStream = AudioSystem.getAudioInputStream(myFile)) {
        final int frames = (int) myAudioInputStream.getFrameLength();
        // System.out.println(myAudioInputStream.getFormat());
        byte[] myByte = new byte[myAudioInputStream.available()];
        myAudioInputStream.read(myByte);
        // myAudioInputStream.close();
        ByteBuffer myByteBuffer = ByteBuffer.wrap(myByte).order(ByteOrder.LITTLE_ENDIAN);
        // ---
        final int header = 44100; // 2 sec
        int max = 0;
        for (@SuppressWarnings("unused")
        int __ : new IntRange(header * 2))
          max = Math.max(max, Math.abs(myByteBuffer.getShort()));
        max *= 2;
        // ---
        System.out.println(String.format("silence threshold: %d/%d", max, 32768));
        for (@SuppressWarnings("unused")
        int __ : new IntRange(frames)) {
          int s0 = Math.abs(myByteBuffer.getShort());
          int s1 = Math.abs(myByteBuffer.getShort());
          if (max < s0 && max < s1)
            break;
        }
        offset = myByteBuffer.position() / 4;
        offset -= 512 * 2;
        System.out.println(String.format("audio begin        %9d", offset));
        System.out.println(String.format("                of %9d", frames));
      }
      try (AudioInputStream myAudioInputStream = AudioSystem.getAudioInputStream(myFile)) {
        myAudioInputStream.read(new byte[4 * offset]);
        AudioSystem.write(myAudioInputStream, AudioFileFormat.Type.WAVE, myDest);
        myAudioInputStream.close();
      }
    } catch (Exception myException) {
      myException.printStackTrace();
    }
  }
}
