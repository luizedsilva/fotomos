# Fotomos

Aplicação Java (AWT) para montagem de mosaicos de fotos.

## Estrutura de pastas

- `src`: código-fonte (`.java`)
- `lib`: dependências (`.jar`), se houver
- `bin`: classes compiladas (`.class`), geradas na compilação
- `Imagens`: imagens usadas pelo programa (a tela de abertura carrega `Imagens/abertura.gif`)

## Requisitos

- JDK 8 ou mais recente (testado com OpenJDK 21)

## Compilação e execução pelo terminal

Execute os comandos **a partir da raiz do projeto**: o programa procura a pasta `Imagens` no diretório atual.

Compilar todos os fontes para `bin`:

```sh
javac -encoding UTF-8 -d bin -cp "bin:lib/*" src/*.java
```

Executar:

```sh
java -cp "bin:lib/*" Fotomos
```

No Windows, use `;` no lugar de `:` no classpath (`"bin;lib/*"`).

## Compilação e execução pelo VS Code (Code Runner)

O projeto já vem configurado para a extensão **Code Runner** em `.vscode/settings.json`.

1. Instale a extensão Code Runner (`formulahendry.code-runner`).
2. Abra `src/Fotomos.java`.
3. Clique em **Run Code** (ou pressione `Ctrl+Alt+N`).

O Code Runner compila todos os arquivos de `src` para `bin` e executa a classe do arquivo aberto, a partir da raiz do projeto. A execução acontece no terminal integrado. Para rodar outra classe com `main` (por exemplo `App`), abra o arquivo dela e clique em **Run Code**.

## Arquivos gerados

Durante o uso, o programa grava `mosaic.ppm` e `correlacao.ppm` no diretório atual.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
