# Fotomos

Fotomosaico de imagens multiespectrais usando morfologia matemática, em Java (Swing).

O programa junta duas fotos que se sobrepõem. Ele calcula uma imagem de correlação na região de sobreposição, busca a melhor linha de costura com watershed e reconstrução morfológica (algoritmos de Meyer, aplicados recursivamente) e monta o mosaico ao longo dessa linha.

## Uso

Tudo acontece numa única janela, com três abas:

- **Images**: carregue as duas imagens (menu *Image → Load Image 1/2*) e posicione uma sobre a outra.
  - Arraste as imagens com o mouse.
  - As setas movem a imagem 2 um pixel por vez; *Page Up*, *Page Down*, *Home* e *End* movem a imagem 1.
- **Correlation Image**: resultado de *Transformations → Correlation Image* e, depois, de *Recursive Reconstruction*. As linhas de costura encontradas aparecem em preto e a melhor em vermelho.
- **Mosaic**: resultado de *Transformations → Mosaicking*. Com *Options → Show Seam* ligado, a costura aparece em vermelho e a borda da sobreposição em azul.

Cada etapa só fica disponível depois da anterior. O processamento roda em segundo plano, com o progresso na barra de status. *Image → Save* grava a imagem de correlação ou o mosaico em PPM (P3) ou PNG; o formato segue a extensão do nome do arquivo.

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
- **Command**: cada item de menu é uma `Action` do Swing, que também controla se o item está habilitado.

Outras pastas:

- `lib`: dependências (`.jar`), se houver
- `bin`: classes compiladas, geradas na compilação
- `Imagens`: imagens de exemplo; a tela de abertura carrega `Imagens/abertura.gif`

## Requisitos

- JDK 17 ou mais recente (testado com OpenJDK 21)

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

```sh
javadoc -encoding UTF-8 -charset UTF-8 -d doc -sourcepath src -subpackages fotomos
```

Abra `doc/index.html` no navegador.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
