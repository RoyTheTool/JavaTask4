import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class GUIClient extends JFrame {

	private JTextField nameField, numberField, quantityField;
	private JComboBox<String> itemBox;
	private JButton sendBtn, disconnectBtn;

	private Socket socket;
	private PrintWriter out;
	private BufferedReader in;

	public GUIClient() {
		setTitle("GUI Client - Orders");
		setSize(420, 280);
		setLayout(new GridLayout(6, 2));
		setDefaultCloseOperation(EXIT_ON_CLOSE);

		nameField = new JTextField();
		numberField = new JTextField();
		quantityField = new JTextField();

		itemBox = new JComboBox<>(new String[] { "1 - Sunglasses", "2 - Belt", "3 - Scarf" });

		sendBtn = new JButton("Send");
		disconnectBtn = new JButton("Disconnect");
		disconnectBtn.setVisible(false);

		add(new JLabel("Business Name:"));
		add(nameField);

		add(new JLabel("Business Number (5 digits):"));
		add(numberField);

		add(new JLabel("Item:"));
		add(itemBox);

		add(new JLabel("Quantity:"));
		add(quantityField);

		add(sendBtn);
		add(disconnectBtn);

		sendBtn.addActionListener(e -> sendData());
		disconnectBtn.addActionListener(e -> disconnect());

		setVisible(true);
	}

	private void ensureConnection() throws IOException {
		if (socket == null || socket.isClosed()) {
			socket = new Socket("localhost", 9999);
			out = new PrintWriter(socket.getOutputStream(), true);
			in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		}
	}

	private void sendData() {
		try {
			ensureConnection();

			String name = nameField.getText().trim();
			String number = numberField.getText().trim();
			String qty = quantityField.getText().trim();
			int itemCode = itemBox.getSelectedIndex() + 1;

			// basic client-side validation
			if (name.isEmpty() || number.isEmpty() || qty.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Missing data. Please fill all fields.");
				return;
			}

			// protocol: name;number;itemCode;quantity
			String msg = name + ";" + number + ";" + itemCode + ";" + qty;
			out.println(msg);

			String response = in.readLine();
			if (response == null) {
				JOptionPane.showMessageDialog(this, "Server closed connection. Try again.");
				safeClose();
				disconnectBtn.setVisible(false);
				return;
			}

			switch (response) {
			case "100":
				JOptionPane.showMessageDialog(this, "Success! Order saved/updated.");
				disconnectBtn.setVisible(true);
				break;

			case "200":
				JOptionPane.showMessageDialog(this, "Error (200): Missing data / wrong format.");
				break;

			case "201":
				JOptionPane.showMessageDialog(this, "Error (201): Business number exists with different name.");
				break;

			case "202":
				JOptionPane.showMessageDialog(this,
						"Error (202): Invalid values (5 digits number, item 1-3, quantity > 0).");
				break;

			default:
				JOptionPane.showMessageDialog(this, "Unknown server code: " + response);
				break;
			}

		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Connection error: " + ex.getMessage());
			safeClose();
			disconnectBtn.setVisible(false);
		}
	}

	private void disconnect() {
		try {
			if (socket != null && !socket.isClosed() && out != null) {
				out.println("DISCONNECT");
				out.flush(); // make sure it is sent
				if (in != null)
					in.readLine(); // wait for 100
			}
		} catch (Exception e) {
			System.out.println("Disconnect failed: " + e.getMessage());
		} finally {
			safeClose();
			dispose(); // close window
		}
	}

	// ✅ this method fixes your "safeClose not defined" error
	private void safeClose() {
		try {
			if (socket != null && !socket.isClosed()) {
				socket.close();
			}
		} catch (Exception ignored) {
		}

		socket = null;
		out = null;
		in = null;
	}

	public static void main(String[] args) {
		new GUIClient();
	}
}