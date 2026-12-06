/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * Define a classe noArv = no da Arvore Binaria montada a partir da
  * reconstrucao recursiva.
  *
  * @author Luiz Eduardo da Silva                                          
  * @version 1.00, 15 Setembro 1997                                        
  +------------------------------------------------------------------------*/

/*+------------------------------------------------------------------------+
  | CLASSE ARVORE                                                          |
  | Utilizada para determinar cada passo recursivo. O resultado de cada re-|
  | cursao e' uma linha que divide a imagem de correlacao que esta' sendo  |
  | processada em duas fases. Esta linha de costura e' utilizada para de-  |
  | terminar cada novos dois descendentes desta arvore binaria. Usamos     |
  | a regiao acima desta linha como uma regiao ja' marcada para gerar um   |
  | um descendente e a regiao abaixo desta linha como ja' marcado para ge- |
  | rar o outro descendente e assim recursivamente.                        |
  +------------------------------------------------------------------------+*/
class noArv {
  String id;
  boolean ptosRuins;
  boolean estaNoCaminho;
  float valor;
  linha linhaCostura;
  noArv cima;
  noArv baixo;
  noArv pai;
}
