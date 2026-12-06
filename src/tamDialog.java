import java.awt.*;
import java.awt.event.*;

public class tamDialog extends Dialog {
	private Panel	buttonPanel  = new Panel();
	private Panel	controlPanel = new Panel();
	private Button setButton	  = new Button("Set");
	private Button cancelButton = new Button("Cancel"); 
	int tam = 1;

	private Label xLabel = new Label("Window Size:");

	private TextField xField = new TextField("1",3);

	public tamDialog(Fotomos f) {
		super(f, "Set Window");
		FieldListener listener = new FieldListener();

		GridBagLayout	    gbl = new GridBagLayout();
		GridBagConstraints gbc = new GridBagConstraints();

		controlPanel.setLayout(gbl);

		gbl.setConstraints(xLabel, gbc);
		controlPanel.add(xLabel);

		gbc.gridwidth = GridBagConstraints.REMAINDER;
		gbl.setConstraints(xField, gbc);
		controlPanel.add(xField);

		buttonPanel.add(setButton);
		buttonPanel.add(cancelButton);

		setLayout(new BorderLayout());
		add(controlPanel, "Center");
		add(buttonPanel, "South");

		xField.addActionListener(listener); 

		cancelButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				dispose();
			}
		});
		setButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				tam = Integer.parseInt(xField.getText());
				System.out.println ("Tamanho da Janela de Correlacao:"+tam);
				dispose();
			}
		});
	}
	class FieldListener implements ActionListener {
		public void actionPerformed(ActionEvent event) {
			tam = Integer.parseInt(xField.getText());
			System.out.println ("Tamanho da Janela de Correlacao:"+tam);
			dispose();
		}
	}

    @Override
  public void setVisible (boolean b) {
    pack();
    xField.requestFocus();
    super.setVisible(b);
  }

  //public void show() {
  //	pack();
  //	xField.requestFocus();
  //	super.show();
  //}
}
