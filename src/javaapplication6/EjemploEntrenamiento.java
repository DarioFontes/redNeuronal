package javaapplication6;

public class EjemploEntrenamiento {

	public Punto A, B, P1, P2;
	public Obstaculo obstaculo;
	// NUEVO: Almacenar la ruta real elegida
	public TipoRuta rutaElegida;

	public EjemploEntrenamiento(Punto A, Punto B, Obstaculo obst, Punto P1, Punto P2) {
		this.A = A;
		this.B = B;
		this.obstaculo = obst;
		this.P1 = P1;
		this.P2 = P2;
		this.rutaElegida = TipoRuta.DIRECTA_P1; // Por defecto, pero se debe establecer correctamente
	}

	// NUEVO: Constructor que incluye la ruta elegida
	public EjemploEntrenamiento(Punto A, Punto B, Obstaculo obst, Punto P1, Punto P2, TipoRuta rutaElegida) {
		this.A = A;
		this.B = B;
		this.obstaculo = obst;
		this.P1 = P1;
		this.P2 = P2;
		this.rutaElegida = rutaElegida;
	}

	// NUEVO: Enum para representar los tipos de ruta
	public enum TipoRuta {
		DIRECTA_P1,    // A → P1 → B
		DIRECTA_P2,    // A → P2 → B
		P1_P2,         // A → P1 → P2 → B
		P2_P1          // A → P2 → P1 → B
	}

	// NUEVO: Método para obtener los puntos en el orden correcto de la ruta
	public Punto[] obtenerPuntosRuta() {
		switch (rutaElegida) {
			case DIRECTA_P1:
				return new Punto[]{P1};
			case DIRECTA_P2:
				return new Punto[]{P2};
			case P1_P2:
				return new Punto[]{P1, P2};
			case P2_P1:
				return new Punto[]{P2, P1};
			default:
				return new Punto[]{P1, P2}; // Fallback
		}
	}

	// NUEVO: Método para validar si la ruta real evita el obstáculo
	public boolean esRutaValida() {
		Punto[] puntosRuta = obtenerPuntosRuta();
		
		if (puntosRuta.length == 1) {
			// Ruta directa: A → P → B
			Punto P = puntosRuta[0];
			return !obstaculo.intersecta(A, P) && !obstaculo.intersecta(P, B);
		} else {
			// Ruta con dos puntos: A → P1 → P2 → B
			Punto P1 = puntosRuta[0];
			Punto P2 = puntosRuta[1];
			return !obstaculo.intersecta(A, P1) && 
				   !obstaculo.intersecta(P1, P2) && 
				   !obstaculo.intersecta(P2, B);
		}
	}

	public double[] toEntrada() {
		return new double[]{
			A.x / 10.0, A.y / 10.0,
			B.x / 10.0, B.y / 10.0,
			obstaculo.inicio.x / 10.0, obstaculo.inicio.y / 10.0,
			obstaculo.fin.x / 10.0, obstaculo.fin.y / 10.0
		};
	}

	public double[] toEntradaNormalizada() {
		// Asegurar que todos los valores estén bien normalizados
		return new double[]{
			Math.max(0, Math.min(1, A.x / 10.0)), 
			Math.max(0, Math.min(1, A.y / 10.0)),
			Math.max(0, Math.min(1, B.x / 10.0)), 
			Math.max(0, Math.min(1, B.y / 10.0)),
			Math.max(0, Math.min(1, obstaculo.inicio.x / 10.0)), 
			Math.max(0, Math.min(1, obstaculo.inicio.y / 10.0)),
			Math.max(0, Math.min(1, obstaculo.fin.x / 10.0)), 
			Math.max(0, Math.min(1, obstaculo.fin.y / 10.0))
		};
	}

	public double[] toSalida() {
		return new double[]{
			P1.x / 10.0, P1.y / 10.0,
			P2.x / 10.0, P2.y / 10.0
		};
	}

	public double[] toSalidaNormalizada() {
		// Asegurar que todos los valores estén bien normalizados
		return new double[]{
			Math.max(0, Math.min(1, P1.x / 10.0)), 
			Math.max(0, Math.min(1, P1.y / 10.0)),
			Math.max(0, Math.min(1, P2.x / 10.0)), 
			Math.max(0, Math.min(1, P2.y / 10.0))
		};
	}
}


