// code by jph
package tpf.enc.put.depr;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import ch.alpine.bridge.io.HtmlUtf8;
import ch.alpine.sonata.Voice;
import ch.alpine.sonata.enc.api.ExportScoreFormat;
import ch.alpine.sonata.scr.Score;
import sys.img.ImageExport;
import sys.mat.IntRange;
import tpf.cfg.LocalStatic;
import tpf.gui.ColorUtil;
import tpf.gui.Offscreen;
import tpf.plg.Plugin;

public class HtmlFormat implements ExportScoreFormat {
  @Override
  public void put(Path file, Score score, Object object) throws Exception {
    Files.createDirectories(file);
    int height = 100;
    {
      int count = 0;
      for (BufferedImage bufferedImage : Offscreen.scoreView(score, 0, Plugin.Editor, 1, false)) {
        Dimension dimension = new Dimension(bufferedImage.getWidth(), bufferedImage.getHeight());
        Graphics2D graphics = bufferedImage.createGraphics();
        int piy = dimension.height - 1;
        graphics.setColor(ColorUtil.alpha064(Color.lightGray));
        graphics.drawLine(0, piy, dimension.width - 1, piy);
        graphics.dispose();
        ImageExport.of(file.resolve(String.format("m%03d.png", count)), bufferedImage);
        ++count;
      }
    }
    {
      BufferedImage bufferedImage = Offscreen.macroView(score, 0, Plugin.Macro);
      ImageExport.of(file.resolve("macro.png"), bufferedImage);
      height = bufferedImage.getHeight() + 40;
    }
    HtmlUtf8.index(file.resolve("index.html"), score.title, "cols='370,*'", "menu.html", "menu", "split.html", "split");
    HtmlUtf8.index(file.resolve("split.html"), score.title, "rows='" + height + ",*'", "macro.png", "macro", "score.html", "score");
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(file.resolve("menu.html"))) {
      htmlUtf8.append("<h2>" + score.title + "</h2>\n");
      htmlUtf8.append("<p>" + score.comment + "</p>\n");
      htmlUtf8.append("<img src=\"material.png\">\n");
      htmlUtf8.append("<p>exported by <a href=\"" + LocalStatic.getLink() + "\" target=\"_top\">The Pirate Fugues</a></p>\n");
    }
    try (HtmlUtf8 htmlUtf8 = HtmlUtf8.page(file.resolve("score.html"))) {
      htmlUtf8.append("<p>");
      for (Voice myVoice : score.voices)
        htmlUtf8.append(myVoice.clef.toString().toLowerCase() + " ");
      htmlUtf8.append("</p>");
      for (int c0 : IntRange.positive(score.measures()))
        htmlUtf8.append("<img src='" + String.format("m%03d.png", c0) + "'>");
      htmlUtf8.close();
    }
  }
}
