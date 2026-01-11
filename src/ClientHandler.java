import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class ClientHandler extends Thread {

	private final Socket socket;
	private final List<Client> clients;

	public ClientHandler(Socket socket, List<Client> clients) {
		this.socket = socket;
		this.clients = clients;
	}

	@Override
	public void run() {
		System.out.println("New client connected: " + socket.getInetAddress());

		try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
			String line;

			while ((line = in.readLine()) != null) {

				if (line.equalsIgnoreCase("DISCONNECT")) {
					System.out.println("Client requested DISCONNECT");
					out.println("100");
					break;
				}

				if (line.trim().isEmpty()) {
					out.println("200");
					continue;
				}

				String[] parts = line.split(";");
				if (parts.length != 4) {
					out.println("200");
					continue;
				}

				String name = parts[0].trim();
				String number = parts[1].trim();
				String itemStr = parts[2].trim();
				String qtyStr = parts[3].trim();

				if (name.isEmpty() || number.isEmpty() || itemStr.isEmpty() || qtyStr.isEmpty()) {
					out.println("200");
					continue;
				}

				if (!number.matches("\\d{5}")) {
					out.println("202");
					continue;
				}

				int itemCode, quantity;
				try {
					itemCode = Integer.parseInt(itemStr);
					quantity = Integer.parseInt(qtyStr);
				} catch (NumberFormatException ex) {
					out.println("202");
					continue;
				}

				if (itemCode < 1 || itemCode > 3 || quantity <= 0) {
					out.println("202");
					continue;
				}

				int itemIndex = itemCode - 1;

				synchronized (clients) {
					Client found = null;
					for (Client c : clients) {
						if (c.getBusinessNumber().equals(number)) {
							found = c;
							break;
						}
					}

					if (found == null) {
						Client newClient = new Client(name, number);
						newClient.addItem(itemIndex, quantity);
						clients.add(newClient);
						out.println("100");
					} else {
						if (!found.getBusinessName().equals(name)) {
							out.println("201");
						} else {
							found.addItem(itemIndex, quantity);
							out.println("100");
						}
					}
				}
			}

			// ✅ if we got here, readLine returned null => socket closed from client side
			System.out.println("Client connection closed (readLine returned null).");

		} catch (Exception e) {
			System.out.println("Client handler exception: " + e.getMessage());
		} finally {
			try {
				socket.close();
			} catch (Exception ignored) {
			}
			System.out.println("Socket closed for client.");
		}
	}
}