package fotomos.io;

import fotomos.dominio.ImagemRGB;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.util.Optional;
import javax.imageio.ImageIO;

/**
 * Grava imagens em arquivo, em PNG ou em PPM texto (P3), o formato da versão
 * original.
 *
 * @author Luiz Eduardo da Silva
 */
public final class GravadorImagem {

  /** Formatos de arquivo suportados. */
  public enum Formato {
    /** PNG, compactado e sem perdas. */
    PNG("PNG image", "png"),
    /** PPM texto (P3), como na versão original. */
    PPM("PPM image (P3)", "ppm");

    private final String descricao;
    private final String extensao;

    Formato(String descricao, String extensao) {
      this.descricao = descricao;
      this.extensao = extensao;
    }

    /**
     * Descrição do formato, para exibir na interface.
     *
     * @return a descrição
     */
    public String getDescricao() {
      return descricao;
    }

    /**
     * Extensão de arquivo do formato, sem o ponto.
     *
     * @return a extensão, por exemplo {@code "png"}
     */
    public String getExtensao() {
      return extensao;
    }

    /**
     * Identifica o formato pela extensão do nome do arquivo.
     *
     * @param arquivo arquivo a examinar
     * @return o formato, ou vazio se a extensão não for reconhecida
     */
    public static Optional<Formato> pelaExtensao(File arquivo) {
      String nome = arquivo.getName().toLowerCase(Locale.ROOT);
      for (Formato f : values()) {
        if (nome.endsWith("." + f.extensao)) {
          return Optional.of(f);
        }
      }
      return Optional.empty();
    }
  }

  private static final String COMENTARIO_PPM =
      "# CREATOR: Fotomosaic using JAVA - by Luiz Eduardo NOV/1997";
  private static final int PIXELS_POR_LINHA = 5;

  /** Cria um gravador. */
  public GravadorImagem() {
    // sem estado
  }

  /**
   * Grava a imagem no formato dado.
   *
   * @param imagem  imagem a gravar
   * @param arquivo arquivo de destino; é sobrescrito se já existir
   * @param formato formato do arquivo
   * @throws IOException se houver erro de escrita
   */
  public void gravar(ImagemRGB imagem, File arquivo, Formato formato) throws IOException {
    switch (formato) {
      case PNG -> gravarPng(imagem, arquivo);
      case PPM -> gravarPpm(imagem, arquivo);
      default -> throw new IllegalArgumentException("Formato desconhecido: " + formato);
    }
  }

  /**
   * Grava a imagem em PNG.
   *
   * @param imagem  imagem a gravar
   * @param arquivo arquivo de destino
   * @throws IOException se houver erro de escrita
   */
  public void gravarPng(ImagemRGB imagem, File arquivo) throws IOException {
    if (!ImageIO.write(imagem.comoBufferedImage(), "png", arquivo)) {
      throw new IOException("Não há gravador PNG disponível");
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
