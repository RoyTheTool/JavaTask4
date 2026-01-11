import java.awt.Color;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;

public class LetterShape {
	private Polygon original;
	private double x, y;
	private double scale = 1.0;
	private double angle = 0.0;
	private Color color = Color.BLACK;

	public LetterShape(Polygon original, double x, double y) {
		this.original = original;
		this.x = x;
		this.y = y;
	}

	public void move(double dx, double dy) {
		x += dx;
		y += dy;
	}

	public void setScale(double s) {
		scale = s;
	}

	public void rotate(double da) {
		angle += da;
	}

	public void setColor(Color c) {
		color = c;
	}

	public Color getColor() {
		return color;
	}

	// בונה Shape עם טרנספורמציות (תרגום, סיבוב, סקייל)
	public Shape buildTransformedShape() {
		AffineTransform at = new AffineTransform();
		at.translate(x, y);
		at.scale(scale, scale);

		// סיבוב סביב המרכז של הפוליגון
		Rectangle b = original.getBounds();
		double cx = b.getCenterX();
		double cy = b.getCenterY();
		at.rotate(angle, cx, cy);

		return at.createTransformedShape(original);
	}
}