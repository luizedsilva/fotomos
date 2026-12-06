package fotomos.dominio;

/**
 * Nó da árvore binária montada pela reconstrução recursiva.
 *
 * <p>Cada passo da recursão produz uma linha de costura que divide a imagem de
 * correlação em duas regiões. A região acima da linha é usada como já marcada
 * para gerar o filho {@linkplain #getCima() de cima}, e a região abaixo para
 * gerar o filho {@linkplain #getBaixo() de baixo}, e assim recursivamente.
 *
 * @author Luiz Eduardo da Silva
 */
public final class NoArvore {

  private final String id;
  private final NoArvore pai;
  private final LinhaCostura linhaCostura;
  private final float valor;
  private final boolean pontosRuins;
  private final boolean estaNoCaminho;
  private NoArvore cima;
  private NoArvore baixo;

  /**
   * Cria um nó sem filhos.
   *
   * @param id            identificador do nó: "0" na raiz, seguido de "1"
   *                      (cima) ou "2" (baixo) a cada nível
   * @param pai           nó pai, ou {@code null} na raiz
   * @param linhaCostura  linha de costura encontrada neste passo
   * @param valor         valor da linha, segundo a avaliação escolhida
   * @param pontosRuins   se a linha tem pontos considerados ruins
   * @param estaNoCaminho se a mesma linha já apareceu em um ancestral
   */
  public NoArvore(String id, NoArvore pai, LinhaCostura linhaCostura,
      float valor, boolean pontosRuins, boolean estaNoCaminho) {
    this.id = id;
    this.pai = pai;
    this.linhaCostura = linhaCostura;
    this.valor = valor;
    this.pontosRuins = pontosRuins;
    this.estaNoCaminho = estaNoCaminho;
  }

  /**
   * Define os filhos deste nó.
   *
   * @param cima  filho gerado a partir da região acima da linha
   * @param baixo filho gerado a partir da região abaixo da linha
   */
  public void setFilhos(NoArvore cima, NoArvore baixo) {
    this.cima = cima;
    this.baixo = baixo;
  }

  /**
   * Identificador do nó.
   *
   * @return o identificador, por exemplo {@code "0121"}
   */
  public String getId() {
    return id;
  }

  /**
   * Nó pai.
   *
   * @return o pai, ou {@code null} se este for a raiz
   */
  public NoArvore getPai() {
    return pai;
  }

  /**
   * Linha de costura encontrada neste passo.
   *
   * @return a linha de costura
   */
  public LinhaCostura getLinhaCostura() {
    return linhaCostura;
  }

  /**
   * Valor da linha de costura, segundo a avaliação escolhida.
   *
   * @return o valor da linha
   */
  public float getValor() {
    return valor;
  }

  /**
   * Indica se a linha de costura tem pontos considerados ruins.
   *
   * @return {@code true} se a linha tiver pontos ruins
   */
  public boolean temPontosRuins() {
    return pontosRuins;
  }

  /**
   * Indica se a mesma linha de costura já apareceu em algum ancestral.
   *
   * @return {@code true} se a linha já estiver no caminho até a raiz
   */
  public boolean estaNoCaminho() {
    return estaNoCaminho;
  }

  /**
   * Filho gerado a partir da região acima da linha.
   *
   * @return o filho de cima, ou {@code null}
   */
  public NoArvore getCima() {
    return cima;
  }

  /**
   * Filho gerado a partir da região abaixo da linha.
   *
   * @return o filho de baixo, ou {@code null}
   */
  public NoArvore getBaixo() {
    return baixo;
  }

  /**
   * Conta os nós da subárvore que começa neste nó.
   *
   * @return o número de nós, incluindo este
   */
  public int contarNos() {
    return 1 + (cima == null ? 0 : cima.contarNos())
        + (baixo == null ? 0 : baixo.contarNos());
  }

  /**
   * Descreve a subárvore em texto, percorrida em ordem (cima, nó, baixo), com
   * um recuo por nível. Cada linha mostra o identificador, o valor
   * ({@code V}), se a linha já estava no caminho ({@code E}) e se tem pontos
   * ruins ({@code R}).
   *
   * @return a descrição da árvore, uma linha por nó
   */
  public String descrever() {
    StringBuilder sb = new StringBuilder();
    descrever(sb, 0);
    return sb.toString();
  }

  private void descrever(StringBuilder sb, int nivel) {
    if (cima != null) {
      cima.descrever(sb, nivel + 1);
    }
    sb.append("   ".repeat(nivel))
        .append(id)
        .append("   V<").append(valor).append('>')
        .append(estaNoCaminho ? "  E<sim>" : "  E<nao>")
        .append(pontosRuins ? "  R<sim>" : "  R<nao>")
        .append('\n');
    if (baixo != null) {
      baixo.descrever(sb, nivel + 1);
    }
  }
}
