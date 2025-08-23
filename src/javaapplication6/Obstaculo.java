package javaapplication6;

public class Obstaculo {

	public Punto inicio, fin;

	public Obstaculo(Punto inicio, Punto fin) {
		this.inicio = inicio;
		this.fin = fin;
	}

	// Verificar si el segmento p1->p2 intersecta este obstáculo (segmento inicio->fin)
	public boolean intersecta(Punto p1, Punto p2) {
		return interseccionSegmentos(p1, p2, inicio, fin);
	}

	// Algoritmo para detectar intersección entre segmentos
	private boolean interseccionSegmentos(Punto p1, Punto q1, Punto p2, Punto q2) {
		int o1 = orientacion(p1, q1, p2);
		int o2 = orientacion(p1, q1, q2);
		int o3 = orientacion(p2, q2, p1);
		int o4 = orientacion(p2, q2, q1);

		if (o1 != o2 && o3 != o4) {
			return true;
		}

		if (o1 == 0 && enSegmento(p1, p2, q1)) return true;
		if (o2 == 0 && enSegmento(p1, q2, q1)) return true;
		if (o3 == 0 && enSegmento(p2, p1, q2)) return true;
		if (o4 == 0 && enSegmento(p2, q1, q2)) return true;

		return false;
	}

	private int orientacion(Punto p, Punto q, Punto r) {
		double val = (q.y - p.y) * (r.x - q.x) - (q.x - p.x) * (r.y - q.y);
		if (Math.abs(val) < 1e-10) return 0; // Colinear
		return (val > 0) ? 1 : 2; // Horario o antihorario
	}

	private boolean enSegmento(Punto p, Punto q, Punto r) {
		return q.x <= Math.max(p.x, r.x) && q.x >= Math.min(p.x, r.x)
			&& q.y <= Math.max(p.y, r.y) && q.y >= Math.min(p.y, r.y);
	}
}


