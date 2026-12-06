package fotomos.io;

import fotomos.dominio.ImagemRGB;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import javax.imageio.ImageIO;

/**
 * Grava imagens em arquivo. O formato é escolhido pela extensão do nome:
 * {@code .png} grava PNG; qualquer outra grava PPM texto (P3), o formato da
 * versão original.
 *
 * @author Luiz Eduardo da Silva
 */
public final class GravadorImagem {

  private static final String COMENTARIO_PPM =
      "# CREATOR: Fotomosaic using JAVA - by Luiz Eduardo NOV/1997";
  private static final int PIXELS_POR_LINHA = 5;

  /** Cria um gravador. */
  public GravadorImagem() {
    // sem estado
  }

  /**
   * Grava a imagem no arquivo, no formato indicado pela extensão.
   *
   * @param imagem  imagem a gravar
   * @param arquivo arquivo de destino; é sobrescrito se já existir
   * @throws IOException se houver erro de escrita
   */
  public void gravar(ImagemRGB imagem, File arquivo) throws IOException {
    if (arquivo.getName().toLowerCase(Locale.ROOT).endsWith(".png")) {
      if (!ImageIO.write(imagem.comoBufferedImage(), "png", arquivo)) {
        throw new IOException("Não há gravador PNG disponível");
      }
    } else {
      gravarPpm(imagem, arquivo);
    }
  }

  /**
   * Grava a imagem em PPM texto (P3), com cinco pixels por linha.
   *
   * @param imagem  imagem a gravar
   * @param arquivo arquivo de destino
   * @throws IOException se houver erro de escrita
   */
  public void gravarPpm(ImagemRGB imagem, File arquivo) throws IOException {
    int w = imagem.getLargura();
    int h = imagem.getAltura();
    int[] pixels = imagem.copiarPixels();
    try (BufferedWriter bw = Files.newBufferedWriter(arquivo.toPath(), StandardCharsets.US_ASCII);
        PrintWriter ps = new PrintWriter(bw)) {
      ps.println("P3");
      ps.println(COMENTARIO_PPM);
      ps.println(w + " " + h);
      ps.println("255");
      for (int k = 0; k < pixels.length; k++) {
        int p = pixels[k];
        ps.print(((p >> 16) & 0xff) + " " + ((p >> 8) & 0xff) + " " + (p & 0xff) + " ");
        if (k % PIXELS_POR_LINHA == PIXELS_POR_LINHA - 1) {
          ps.println();
        }
      }
      ps.flush();
      if (ps.checkError()) {
        throw new IOException("Erro ao gravar " + arquivo);
      }
    }
  }
}
