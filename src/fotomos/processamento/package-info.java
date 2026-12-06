/**
 * Algoritmos do fotomosaico, sem dependência da interface gráfica.
 *
 * <p>O fluxo de processamento é:
 * <ol>
 *   <li>{@link fotomos.processamento.CalculadoraCorrelacao} calcula a
 *       {@link fotomos.processamento.ImagemCorrelacao} na região em que as
 *       imagens se sobrepõem, usando uma
 *       {@link fotomos.processamento.MedidaCorrelacao};</li>
 *   <li>{@link fotomos.processamento.ReconstrucaoRecursiva} busca a melhor
 *       linha de costura com watershed e reconstrução morfológica, avaliando
 *       cada linha com uma {@link fotomos.processamento.AvaliacaoCostura};</li>
 *   <li>{@link fotomos.processamento.MontadorMosaico} junta as duas imagens ao
 *       longo da melhor linha.</li>
 * </ol>
 *
 * <p>{@code MedidaCorrelacao} e {@code AvaliacaoCostura} seguem o padrão
 * <em>Strategy</em>: cada constante do {@code enum} é uma estratégia.
 */
package fotomos.processamento;
