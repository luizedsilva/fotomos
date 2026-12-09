# Fotomos

**Documentação (Javadoc):** https://luizedsilva.github.io/fotomos/

Fotomosaico de imagens coloridas usando morfologia matemática, em Java (Swing).

O programa junta duas fotos que se sobrepõem. Ele calcula uma imagem de correlação na região de sobreposição, busca a melhor linha de costura com watershed e reconstrução morfológica (algoritmos de Meyer, aplicados recursivamente) e monta o mosaico ao longo dessa linha.

## Uso

1. Carregue as duas imagens (botões *Load Image 1* e *Load Image 2*, ou menu *Image*) e posicione uma sobre a outra na aba **Images**.
   - Arraste as imagens com o mouse.
   - As setas movem a imagem 2 um pixel por vez; *Page Up*, *Page Down*, *Home* e *End* movem a imagem 1.
2. Escolha as configurações no menu **Settings**. A barra de status mostra um resumo das escolhas atuais (medida, avaliação e janela).
   - **Correlation Measure**: trivial, ponderada ou L\*u\*v\*.
   - **Recursive Reconstruction Evaluation**: uma das quatro fórmulas de avaliação das linhas de costura.
   - **Correlation Window Size**: lado da janela de suavização da correlação.

   Na barra de ferramentas da janela principal ficam as caixas de seleção:
   - **Show Seam**: desenha a costura (vermelho) e a borda da sobreposição (azul) no mosaico.
   - **Show Grid**: grade de posicionamento na aba Images.
3. Clique em **Fotomosaic** (ou pressione *F5*). O processo inteiro roda em segundo plano, com o andamento na barra de status:
   - a correlação, depois as linhas de costura encontradas (pretas) e a melhor (vermelha) aparecem na aba **Correlation Image**;
   - no fim, o mosaico aparece na aba **Mosaic**.
4. Grave os resultados em *Image → Save → Correlation Image* ou *Mosaic Image*. O formato padrão é **PNG**, e também é possível gravar em **PPM (P3)**. Escolha o formato no diálogo ou digite a extensão no nome do arquivo.

## Estrutura do código

```
src/fotomos/
├── Fotomos.java     ponto de entrada (main)
├── dominio/         dados: ImagemRGB, Ponto, LinhaCostura, NoArvore
├── processamento/   algoritmos, sem dependência da interface gráfica
├── modelo/          ModeloMosaico: estado observável da aplicação
├── visao/           janela Swing, abas, painéis e barra de status
├── controle/        ControladorMosaico: ações dos menus e tarefas em segundo plano
└── io/              gravação de imagens (PPM e PNG)
```

Padrões de projeto usados:

- **MVC**: `ModeloMosaico` (modelo), pacote `visao` (visão) e `ControladorMosaico` (controlador).
- **Observer**: o modelo dispara `PropertyChangeEvent` e os componentes da visão se redesenham quando ele muda.
- **Strategy**: `MedidaCorrelacao` (trivial, ponderada, L\*u\*v\*) e `AvaliacaoCostura` (as quatro fórmulas de avaliação da costura). Cada constante do `enum` é uma estratégia.
- **Facade**: `ProcessoFotomosaico` executa correlação, reconstrução recursiva e montagem numa só chamada, avisando um observador a cada etapa.
- **Command**: cada item de menu e botão é uma `Action` do Swing, que também controla se o item está habilitado.

Outras pastas:

- `lib`: dependências (`.jar`), se houver
- `bin`: classes compiladas, geradas na compilação
- `Imagens`: imagens de exemplo; a tela de abertura carrega `Imagens/abertura.gif`

## Requisitos

- JDK 17 ou mais recente (testado com OpenJDK 21)

## Compilação e execução com Ant

O projeto tem um `build.xml` para o [Apache Ant](https://ant.apache.org/). Na raiz do projeto:

```sh
ant            # compila e executa (alvo padrão)
ant compile    # só compila, de src para bin
ant run        # compila e executa fotomos.Fotomos
ant jar        # gera dist/fotomos.jar executável (java -jar dist/fotomos.jar)
ant javadoc    # gera a documentação em doc
ant clean      # apaga bin e dist
```

Use `ant -p` para listar os alvos.

## Compilação e execução pelo terminal

Execute os comandos **a partir da raiz do projeto**: o programa procura a pasta `Imagens` no diretório atual.

Compilar todos os fontes para `bin`:

```sh
javac -encoding UTF-8 -d bin -cp "lib/*" $(find src -name '*.java')
```

Executar:

```sh
java -cp "bin:lib/*" fotomos.Fotomos
```

No Windows, use `;` no lugar de `:` no classpath (`"bin;lib/*"`) e compile com:

```bat
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d bin @fontes.txt
```

## Compilação e execução pelo VS Code (Code Runner)

O projeto já vem configurado para a extensão **Code Runner** em `.vscode/settings.json`.

1. Instale a extensão Code Runner (`formulahendry.code-runner`).
2. Abra qualquer arquivo `.java` do projeto.
3. Clique em **Run Code** (ou pressione `Ctrl+Alt+N`).

O Code Runner limpa `bin`, compila todos os arquivos de `src` e executa `fotomos.Fotomos` a partir da raiz do projeto, no terminal integrado.

A extensão Java do VS Code compila sozinha para `build/vscode`, e não para `bin`. Ela usa o próprio JDK, que pode ser mais novo que o instalado no sistema, e as duas compilações não podem se misturar.

## Documentação (Javadoc)

A documentação é publicada em **https://luizedsilva.github.io/fotomos/** e é atualizada automaticamente a cada push na branch `main`, pelo workflow [`.github/workflows/javadoc.yml`](.github/workflows/javadoc.yml).

Para gerar localmente na pasta `doc`:

```sh
javadoc -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -author -version \
  -windowtitle "Fotomos" -doctitle "Fotomos &ndash; Fotomosaico por morfologia matemática" \
  -link https://docs.oracle.com/en/java/javase/21/docs/api/ \
  -d doc -sourcepath src -subpackages fotomos
```

Abra `doc/index.html` no navegador.

## Referência

O método implementado neste programa está descrito em:

> SILVA, Luiz Eduardo da. **Algoritmo de fotomosaico para imagens coloridas por morfologia matemática**. 1999. Dissertação (Mestrado em Ciência da Computação) – Universidade Estadual de Campinas, Campinas, 1999. Orientador: Neucimar Jerônimo Leite. Disponível em: <https://repositorio.unicamp.br/acervo/detalhe/175656>. Acesso em: 6 dez. 2026.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
