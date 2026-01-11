import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class CentralServer {

	private static final int PORT = 9999;
	private static List<Client> clients = new ArrayList<>();

	public static void main(String[] args) {
		System.out.println("Server started on port " + PORT);

		try (ServerSocket serverSocket = new ServerSocket(PORT)) {
			while (true) {
				Socket socket = serverSocket.accept();
				new ClientHandler(socket, clients).start();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}