/**------------------------------------------------------------------------
  * FOTOMOSAICO DE IMAGENS MULTIESPECTRAIS USANDO MORFOLOGIA MATEMATICA.
  * -------------------------------------------------------------------
  * MODULO PRINCIPAL - Define a janela principal e as opcoes disponiveis
  *                     neste programa.
  *                                                             
  * @author Luiz Eduardo da Silva                                         
  * @version 1.00, 15 Setembro 1997
  +------------------------------------------------------------------------*/

import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

//--------------------------------------------------------------------------
// Classe principal que cria um FRAME com uma AREA de DESENHO e um MENU
//-------------------------------------------------------------------------

public class Fotomos extends Frame {

  tamDialog tamD;
  fotomosCanvas fotoC;
  statusCanvas statC;
  imgCorrelacao imgCorrela;
  imgResult imgresult;
  Window window;
  Image image;

  boolean showGrid, showSeam, imgOk1, imgOk2;
  private Menu arquivo, operacoes, opcoes, subcorrela, subrecursive, subarquivo;
  private MenuBar mbar;
  private MenuItem loadItem1, loadItem2, exitItem, correlationItem1, correlationItem2, correlationItem3, recursiveItem1, recursiveItem2, recursiveItem3, recursiveItem4, mosaicItem, showGridItem, showSeamItem, setWindowItem, saveCorrelaItem, saveMosaicItem;
  private MenuItemListener menuItemListener = new MenuItemListener();

  public static void main(String args[]) {
    //     try {
    //     UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
    // } catch (Exception ex) {
    //     System.err.println(ex);
    //     ex.printStackTrace();
    // }

    java.awt.EventQueue.invokeLater(
      new Runnable() {
        public void run() {
          Fotomos f;
          try {
            f = new Fotomos("Fotomosaic");
            f.setBounds(200, 1, 550, 550);
            f.setVisible(true);
          } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
          }
        }
      }
    );
    // Fotomos F = new Fotomos ("Fotomosaic");
    // F.setBounds (200,1,550,550);
    // F.show();
  }

  public Fotomos(String s) throws IOException {
    super(s);
    ImageCanvas canvas;

    window = new Window(this);
    image = ImageIO.read(new File("./Imagens/abertura.gif"));
    // image = Toolkit.getDefaultToolkit().getImage ("abertura.gif");
    canvas = new ImageCanvas(image);

    window.add(canvas, "Center");

    Dimension scrnSize = Toolkit.getDefaultToolkit().getScreenSize();
    int imgWidth = image.getWidth(this), imgHeight = image.getHeight(this);

    window.setLocation(
      scrnSize.width / 2 - (imgWidth / 2),
      scrnSize.height / 2 - (imgHeight / 2)
    );

    window.setSize(imgWidth, imgHeight);
    window.setVisible(true);
    window.toFront();

    try {
      Thread.currentThread().sleep(10000);
    } catch (Exception e) {
      e.printStackTrace();
    }
    window.dispose();

    setLayout(new BorderLayout());
    fotoC = new fotomosCanvas(this, getSize());
    statC = new statusCanvas(getSize());
    tamD = new tamDialog(this);
    add("Center", fotoC);
    add("South", statC);

    MenuBar mbar = new MenuBar();

    arquivo = new Menu("Image", false);
    arquivo.add(loadItem1 = new MenuItem("Load Image 1"));
    arquivo.add(loadItem2 = new MenuItem("Load Image 2"));
    subarquivo = new Menu("Save", false);
    subarquivo.add(saveCorrelaItem = new MenuItem("Correlation Image"));
    subarquivo.add(saveMosaicItem = new MenuItem("Mosaic Image"));
    arquivo.add(subarquivo);
    arquivo.addSeparator();
    arquivo.add(exitItem = new MenuItem("Exit"));

    operacoes = new Menu("Transformations", false);
    subcorrela = new Menu("Correlation Image");
    subcorrela.add(
      correlationItem1 = new MenuItem("Trivial Correlation Image")
    );
    subcorrela.add(
      correlationItem2 = new MenuItem("Weighted Correlation Image")
    );
    subcorrela.add(
      correlationItem3 = new MenuItem("Weighted Correlation Image using L*u*v*")
    );
    operacoes.add(subcorrela);
    subrecursive = new Menu("Recursive Reconstruction");
    subrecursive.add(recursiveItem1 = new MenuItem("with 1/n \u03a3 f(x_i)"));
    subrecursive.add(
      recursiveItem2 =
        new MenuItem("with 1/n \u03a3 f(x_i) / \u03a3 |f(x_i)-f(x_(i-1))|")
    );
    subrecursive.add(recursiveItem3 = new MenuItem("with 1 / (MAX - MIN)"));
    subrecursive.add(
      recursiveItem4 = new MenuItem("with 1/n \u03a3 f(x_i) / (MAX - MIN)")
    );
    operacoes.add(subrecursive);
    operacoes.add(mosaicItem = new MenuItem("Mosaicking"));

    opcoes = new Menu("Options", false);
    opcoes.add(showGridItem = new MenuItem("Enable Show Grid"));
    opcoes.add(showSeamItem = new MenuItem("Enable Show Seam"));
    opcoes.add(setWindowItem = new MenuItem("Set Window Correlation"));
    showGrid = false;
    showSeam = false;
    imgOk1 = false;
    imgOk2 = false;
    operacoes.setEnabled(false);

    mbar.add(arquivo);
    mbar.add(operacoes);
    mbar.add(opcoes);
    setMenuBar(mbar);

    loadItem1.addActionListener(menuItemListener);
    loadItem2.addActionListener(menuItemListener);
    saveCorrelaItem.addActionListener(menuItemListener);
    saveMosaicItem.addActionListener(menuItemListener);
    exitItem.addActionListener(menuItemListener);
    correlationItem1.addActionListener(menuItemListener);
    correlationItem2.addActionListener(menuItemListener);
    correlationItem3.addActionListener(menuItemListener);
    recursiveItem1.addActionListener(menuItemListener);
    recursiveItem2.addActionListener(menuItemListener);
    recursiveItem3.addActionListener(menuItemListener);
    recursiveItem4.addActionListener(menuItemListener);
    mosaicItem.addActionListener(menuItemListener);
    showGridItem.addActionListener(menuItemListener);
    showSeamItem.addActionListener(menuItemListener);
    setWindowItem.addActionListener(menuItemListener);

    addWindowListener(
      new WindowAdapter() {
        public void windowClosing(WindowEvent event) {
          imgresult.dispose();
          imgCorrela.dispose();
          dispose();
          System.exit(0);
        }
      }
    );

    imgCorrela = new imgCorrelacao();
    imgCorrela.setResizable(true);
    imgCorrela.setLocation(1, 1);
    imgCorrela.setVisible(true);

    imgresult = new imgResult();
    imgresult.setResizable(true);
    imgresult.setLocation(1, 250);
    imgresult.setVisible(true);
  }

  class MenuItemListener implements ActionListener {

    public void actionPerformed(ActionEvent event) {
      MenuItem item = (MenuItem) event.getSource();
      System.out.println(item.getLabel());
      if (item == exitItem) {
        imgresult.dispose();
        imgCorrela.dispose();
        dispose();
        System.exit(0);
      }
      if (item == loadItem1) {
        carregaImagem(1);
        imgOk1 = true;
        if (imgOk2) operacoes.setEnabled(true);
      }
      if (item == loadItem2) {
        carregaImagem(2);
        imgOk2 = true;
        if (imgOk1) operacoes.setEnabled(true);
      }
      if (item == saveCorrelaItem) {
        if (imgCorrela.imgC.Ok) {
          try {
            imgCorrela.imgC.salvaImagem();
          } catch (IOException e) {
            System.err.println("Erro na ESCRITA do arquivo");
            e.printStackTrace();
          }
        }
      }
      if (item == saveMosaicItem) {
        if (imgresult.imgRC.Ok) {
          try {
            imgresult.imgRC.salvaImagem();
          } catch (IOException e) {
            System.err.println("Erro na ESCRITA do arquivo");
            e.printStackTrace();
          }
        }
      }
      if (item == correlationItem1) {
        imgCorrela.imgC.medeCorrelacao(fotoC, 1, tamD.tam);
      }
      if (item == correlationItem2) {
        imgCorrela.imgC.medeCorrelacao(fotoC, 2, tamD.tam);
      }
      if (item == correlationItem3) {
        imgCorrela.imgC.medeCorrelacao(fotoC, 3, tamD.tam);
      }
      if (
        item == recursiveItem1 ||
        item == recursiveItem2 ||
        item == recursiveItem3 ||
        item == recursiveItem4
      ) {
        int tipoAvalia = 1;
        if (item == recursiveItem1) tipoAvalia = 1;
        if (item == recursiveItem2) tipoAvalia = 2;
        if (item == recursiveItem3) tipoAvalia = 3;
        if (item == recursiveItem4) tipoAvalia = 4;
        fotoC.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        imgCorrela.imgC.fazMarcacao(null, 0, false);
        imgCorrela.imgC.reconstrucao();
        imgCorrela.imgC.raiz =
          imgCorrela.imgC.reconstrucaoRec(null, 0, 0, "0", null, 0, tipoAvalia);
        imgCorrela.imgC.montaImagem();
        System.out.println("\nArvore:");
        imgCorrela.imgC.mostraArvore(imgCorrela.imgC.raiz, 0);
        fotoC.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
      }
      if (item == mosaicItem) {
        imgCorrela.imgC.fazMarcacao(imgCorrela.imgC.melhorLinha, 3, showSeam);
        fotoC.mosaico(imgCorrela.imgC.M, imgCorrela.imgC.w, imgCorrela.imgC.h);
      }
      if (item == showGridItem) {
        if (showGrid) {
          showGrid = false;
          showGridItem.setLabel("Enable Show Grid");
        } else {
          showGrid = true;
          showGridItem.setLabel("Disable Show Grid");
        }
        fotoC.repaint();
      }
      if (item == showSeamItem) {
        if (showSeam) {
          showSeam = false;
          showSeamItem.setLabel("Enable Show Seam");
        } else {
          showSeam = true;
          showSeamItem.setLabel("Disable Show Seam");
        }
      }
      if (item == setWindowItem) {
        tamD.setLocation(10, 10);
        tamD.setVisible(true);
      }
    }
  }

  public void carregaImagem(int num) {
    FileDialog fd = new FileDialog(this, "Load Image", FileDialog.LOAD);
    fd.setFilenameFilter(new DotGifFilter());
    fd.setVisible(true);
    String file = fd.getFile();
    if (
      file == null
    ) return; // Cancel
    fotoC.obtemimagem(file, num);
  }
}

class DotGifFilter implements FilenameFilter {

  public boolean accept(File dir, String name) {
    return name.endsWith(".gif");
  }
}

class statusCanvas extends Canvas {

  int x1, y1, x2, y2;
  Dimension size;
  String nomeImg1, nomeImg2;

  public statusCanvas(Dimension size) {
    x1 = 0;
    y1 = 0;
    x2 = 50;
    y2 = 50;
    nomeImg1 = "sem imagem";
    nomeImg2 = "sem imagem";
    this.size = size;
    setSize(size.width - 11, 20);
  }

  public void paint(Graphics g) {
    g.drawRect(0, 0, size.width - 11, 18);
    g.drawString(
      "  Image 1: " +
      nomeImg1 +
      " (" +
      x1 +
      "," +
      y1 +
      ")" +
      "      Image 2: " +
      nomeImg2 +
      " (" +
      x2 +
      "," +
      y2 +
      ")",
      0,
      16
    );
  }

  public void setName1(String nomeImg1) {
    this.nomeImg1 = nomeImg1;
    repaint();
  }

  public void setName2(String nomeImg2) {
    this.nomeImg2 = nomeImg2;
    repaint();
  }

  public void setPosition(int x1, int y1, int x2, int y2) {
    this.x1 = x1;
    this.y1 = y1;
    this.x2 = x2;
    this.y2 = y2;
    repaint();
  }
}

class ImageCanvas extends Canvas {

  private Image image;

  public ImageCanvas(Image image) {
    MediaTracker mt = new MediaTracker(this);
    mt.addImage(image, 0);

    try {
      mt.waitForID(0);
    } catch (Exception e) {
      e.printStackTrace();
    }
    this.image = image;
  }

  public void paint(Graphics g) {
    g.drawImage(image, 0, 0, this);
  }

  public void update(Graphics g) {
    paint(g);
  }
  //     public Dimension preferredSize () {
  //     return new Dimension (image.getWidth (this),
  //                      image.getHeight (this));
  //}

}
