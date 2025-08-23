package javaapplication6;

public class Punto {

	public double x, y;

	public Punto(double x, double y) {
		this.x = x;
		this.y = y;
	}

	public double distancia(Punto otro) {
		return Math.sqrt((x - otro.x) * (x - otro.x) + (y - otro.y) * (y - otro.y));
	}

	@Override
	public String toString() {
		return String.format("(%.2f, %.2f)", x, y);
	}
}


