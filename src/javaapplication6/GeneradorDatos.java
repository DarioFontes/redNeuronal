package javaapplication6;

import java.util.Random;

    // NUEVA: Clase para almacenar el resultado de la desviación con la ruta elegida
class ResultadoDesviacion {
	public final Punto P1, P2;
	public final EjemploEntrenamiento.TipoRuta tipoRuta;
	
	public ResultadoDesviacion(Punto P1, Punto P2, EjemploEntrenamiento.TipoRuta tipoRuta) {
		this.P1 = P1;
		this.P2 = P2;
		this.tipoRuta = tipoRuta;
	}
}

public class GeneradorDatos {

	private final Random random;

	public GeneradorDatos(Random random) {
		this.random = random == null ? new Random(42) : random;
	}

	public EjemploEntrenamiento generarEjemplo() {
		Punto A = new Punto(random.nextDouble() * 10, random.nextDouble() * 10);
		Punto B = new Punto(random.nextDouble() * 10, random.nextDouble() * 10);

		double centroX = 2 + random.nextDouble() * 6;
		double centroY = 2 + random.nextDouble() * 6;
		double angulo = random.nextDouble() * 2 * Math.PI;

		Punto inicioObst = new Punto(
				centroX - Math.cos(angulo),
				centroY - Math.sin(angulo)
		);
		Punto finObst = new Punto(
				centroX + Math.cos(angulo),
				centroY + Math.sin(angulo)
		);

		Obstaculo obstaculo = new Obstaculo(inicioObst, finObst);
		ResultadoDesviacion resultado = calcularDesviacion(A, B, obstaculo);
		return new EjemploEntrenamiento(A, B, obstaculo, resultado.P1, resultado.P2, resultado.tipoRuta);
	}

	private ResultadoDesviacion calcularDesviacion(Punto A, Punto B, Obstaculo obst) {
		// Vector del obstáculo
		double dx = obst.fin.x - obst.inicio.x;
		double dy = obst.fin.y - obst.inicio.y;
		double longitud = Math.sqrt(dx * dx + dy * dy);
		
		// Vector perpendicular unitario al obstáculo
		double perpX = -dy / longitud;
		double perpY = dx / longitud;
		
		// Punto medio del obstáculo
		double medioX = (obst.inicio.x + obst.fin.x) / 2;
		double medioY = (obst.inicio.y + obst.fin.y) / 2;
		
		// CORREGIR: Aumentar distancia base de desvío
		double distDesviacion = Math.max(3.0, longitud + 0.1); // Era muy pequeña
		
		// Generar dos puntos de desvío a cada lado del obstáculo
		Punto P1 = new Punto(medioX + perpX * distDesviacion, medioY + perpY * distDesviacion);
		Punto P2 = new Punto(medioX - perpX * distDesviacion, medioY - perpY * distDesviacion);
		
		// CORREGIR: Verificar todas las rutas posibles
		// Ruta 1: A -> P1 -> P2 -> B
		boolean ruta1Valida = !obst.intersecta(A, P1) && 
							 !obst.intersecta(P1, P2) && 
							 !obst.intersecta(P2, B);
		
		// Ruta 2: A -> P2 -> P1 -> B  
		boolean ruta2Valida = !obst.intersecta(A, P2) && 
							 !obst.intersecta(P2, P1) && 
							 !obst.intersecta(P1, B);
		
		// NUEVO: Verificar rutas directas con un solo punto
		boolean rutaDirectaP1 = !obst.intersecta(A, P1) && !obst.intersecta(P1, B);
		boolean rutaDirectaP2 = !obst.intersecta(A, P2) && !obst.intersecta(P2, B);
		
		// Calcular distancias para elegir la mejor ruta
		double dist1 = ruta1Valida ? A.distancia(P1) + P1.distancia(P2) + P2.distancia(B) : Double.MAX_VALUE;
		double dist2 = ruta2Valida ? A.distancia(P2) + P2.distancia(P1) + P1.distancia(B) : Double.MAX_VALUE;
		double distDirectaP1 = rutaDirectaP1 ? A.distancia(P1) + P1.distancia(B) : Double.MAX_VALUE;
		double distDirectaP2 = rutaDirectaP2 ? A.distancia(P2) + P2.distancia(B) : Double.MAX_VALUE;
		
		// Elegir la ruta más corta válida
		double minDist = Math.min(Math.min(dist1, dist2), Math.min(distDirectaP1, distDirectaP2));
		
		if (minDist == distDirectaP1) {
			return new ResultadoDesviacion(P1, B, EjemploEntrenamiento.TipoRuta.DIRECTA_P1);
		} else if (minDist == distDirectaP2) {
			return new ResultadoDesviacion(P2, B, EjemploEntrenamiento.TipoRuta.DIRECTA_P2);
		} else if (minDist == dist1) {
			return new ResultadoDesviacion(P1, P2, EjemploEntrenamiento.TipoRuta.P1_P2);
		} else if (minDist == dist2) {
			return new ResultadoDesviacion(P2, P1, EjemploEntrenamiento.TipoRuta.P2_P1);
		}
		
		// Si nada funciona, aumentar distancia y reintentar
		distDesviacion *= 2.0;
		P1 = new Punto(medioX + perpX * distDesviacion, medioY + perpY * distDesviacion);
		P2 = new Punto(medioX - perpX * distDesviacion, medioY - perpY * distDesviacion);
		
		return new ResultadoDesviacion(P1, P2, EjemploEntrenamiento.TipoRuta.P1_P2); // Fallback
	}

	public EjemploEntrenamiento[] generarConjuntoDatos(int numEjemplos) {
		EjemploEntrenamiento[] ejemplos = new EjemploEntrenamiento[numEjemplos];
		System.out.println("Generando " + numEjemplos + " ejemplos de entrenamiento...");
		int rutasValidas = 0;
		int[] contadorRutas = new int[4]; // Para contar cada tipo de ruta
		
		for (int i = 0; i < numEjemplos; i++) {
			ejemplos[i] = generarEjemplo();
			
			// Verificar que la ruta generada realmente evite el obstáculo
			EjemploEntrenamiento ej = ejemplos[i];
			boolean rutaValida = ej.esRutaValida();
			if (rutaValida) rutasValidas++;
			
			// Contar tipos de ruta
			switch (ej.rutaElegida) {
				case DIRECTA_P1: contadorRutas[0]++; break;
				case DIRECTA_P2: contadorRutas[1]++; break;
				case P1_P2: contadorRutas[2]++; break;
				case P2_P1: contadorRutas[3]++; break;
			}
			
			if ((i + 1) % 1000 == 0) {
				System.out.println("Generados: " + (i + 1) + "/" + numEjemplos + 
								 " (Rutas válidas: " + rutasValidas + ")");
			}
		}
		
		System.out.println("Total rutas válidas generadas: " + rutasValidas + "/" + numEjemplos);
		System.out.println("Distribución de rutas:");
		System.out.println("  A → P1 → B: " + contadorRutas[0]);
		System.out.println("  A → P2 → B: " + contadorRutas[1]);
		System.out.println("  A → P1 → P2 → B: " + contadorRutas[2]);
		System.out.println("  A → P2 → P1 → B: " + contadorRutas[3]);
		
		return ejemplos;
	}

	public double[][] construirEntradas(EjemploEntrenamiento[] ejemplos) {
		double[][] X = new double[ejemplos.length][];
		for (int i = 0; i < ejemplos.length; i++) {
			X[i] = ejemplos[i].toEntradaNormalizada();
		}
		return X;
	}

	public double[][] construirSalidas(EjemploEntrenamiento[] ejemplos) {
		double[][] Y = new double[ejemplos.length][];
		for (int i = 0; i < ejemplos.length; i++) {
			Y[i] = ejemplos[i].toSalidaNormalizada();
		}
		return Y;
	}

	public int[] construirEtiquetasClasificacion(EjemploEntrenamiento[] ejemplos) {
		int[] y = new int[ejemplos.length];
		for (int i = 0; i < ejemplos.length; i++) {
			boolean interseccion = ejemplos[i].obstaculo.intersecta(ejemplos[i].A, ejemplos[i].B);
			y[i] = interseccion ? 1 : 0;
		}
		return y;
	}
}


