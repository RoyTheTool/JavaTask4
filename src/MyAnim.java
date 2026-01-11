import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

import javax.swing.JPanel;
import javax.swing.Timer;

public class MyAnim extends JPanel {

	private LetterShape gLetter;
	private LetterShape mLetter;

	private double dxG = 2; // תזוזה של G
	private double dxM = -2; // תזוזה של M
	private double scaleDir = 0.01;
	private double currentScale = 1.0;

	private int colorStep = 0;
	private Color[] colors = { Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, Color.ORANGE };

	private int colorIndex = 0;

	public MyAnim() {
		setBackground(Color.WHITE);

		// קריאה מהקבצים ויצירת פוליגונים
		Polygon gPoly = readPolygonFromFile("G.txt");
		Polygon mPoly = readPolygonFromFile("M.txt");

		// מיקום התחלתי על המסך
		gLetter = new LetterShape(gPoly, 80, 120);
		mLetter = new LetterShape(mPoly, 260, 120);

		// Timer לאנימציה (בערך 30fps)
		Timer timer = new Timer(33, (ActionEvent e) -> updateAnim());
		timer.start();
	}

	private void updateAnim() {
		// 1) תזוזה (יחד או בנפרד) - פה בנפרד
		gLetter.move(dxG, 0);
		mLetter.move(dxM, 0);

		// קפיצות בקצוות (bounce)
		if (gLetter.buildTransformedShape().getBounds().x < 0
				|| gLetter.buildTransformedShape().getBounds().x > getWidth() - 120) {
			dxG = -dxG;
		}
		if (mLetter.buildTransformedShape().getBounds().x < 0
				|| mLetter.buildTransformedShape().getBounds().x > getWidth() - 120) {
			dxM = -dxM;
		}

		// 2) שינוי גודל (Scaling)
		currentScale += scaleDir;
		if (currentScale > 1.4 || currentScale < 0.8) {
			scaleDir = -scaleDir;
		}
		gLetter.setScale(currentScale);
		mLetter.setScale(1.2 - (currentScale - 1.0)); // קצת הפוך כדי שיראה “רוקד”

		// 3) סיבוב (Rotation) של לפחות אות אחת - נסובב את G
		gLetter.rotate(0.05);

		// שינוי צבע
		colorStep++;
		if (colorStep % 20 == 0) { // כל 20 טיקים
			colorIndex = (colorIndex + 1) % colors.length;
			gLetter.setColor(colors[colorIndex]);
			mLetter.setColor(colors[(colorIndex + 2) % colors.length]);
		}

		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		// שימוש ב-Graphics2D לפי הדרישה
		Graphics2D g2 = (Graphics2D) g;

		drawLetter(g2, gLetter);
		drawLetter(g2, mLetter);
	}

	private void drawLetter(Graphics2D g2, LetterShape letter) {
		Shape s = letter.buildTransformedShape();
		g2.setColor(letter.getColor());
		g2.fill(s);
		g2.setColor(Color.DARK_GRAY);
		g2.draw(s);
	}

	private Polygon readPolygonFromFile(String fileName) {
		ArrayList<Integer> xs = new ArrayList<>();
		ArrayList<Integer> ys = new ArrayList<>();

		try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
			String line;
			while ((line = br.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty())
					continue;
				String[] parts = line.split(",");
				int x = Integer.parseInt(parts[0].trim());
				int y = Integer.parseInt(parts[1].trim());
				xs.add(x);
				ys.add(y);
			}
		} catch (Exception e) {
			// אם הקובץ לא נמצא/שגוי
			e.printStackTrace();
		}

		int[] xArr = new int[xs.size()];
		int[] yArr = new int[ys.size()];
		for (int i = 0; i < xs.size(); i++) {
			xArr[i] = xs.get(i);
			yArr[i] = ys.get(i);
		}

		return new Polygon(xArr, yArr, xs.size());
	}
}