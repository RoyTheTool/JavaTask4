import javax.swing.JFrame;

public class AnimApp {
	public static void main(String[] args) {
		JFrame frame = new JFrame("Dancing Letters - Galam & Maman");
		frame.setSize(600, 400);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		frame.add(new MyAnim());
		frame.setVisible(true);
	}
}