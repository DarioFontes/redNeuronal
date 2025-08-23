package javaapplication6;

import java.util.Random;

public class JavaApplication6 {

	public static void main(String[] args) {
		System.out.println("=== Sistema de Navegación con Redes Neuronales ===\n");

		// 1. Generar datos
		System.out.println("1. Generación de datos sintéticos");
		Random rnd = new Random(42);
		GeneradorDatos generador = new GeneradorDatos(rnd);
		EjemploEntrenamiento[] ejemplos = generador.generarConjuntoDatos(10000);

		// 2. Preparar datos para entrenamiento (red)
		System.out.println("\n2. Preparación de datos para entrenamiento");
		double[][] entradas = generador.construirEntradas(ejemplos);
		double[][] salidas = generador.construirSalidas(ejemplos);

		// 3. Crear y entrenar red neuronal (regresión de P1,P2)
		System.out.println("\n3. Entrenamiento de la red neuronal");
		System.out.println("Arquitectura: 8 → 32 → 32 → 16 → 4");
		RedNeuronal red = new RedNeuronal(new int[]{8, 32, 32, 16, 4}, 0.05, new Random(123));
		red.entrenar(entradas, salidas, 1000);

		// 4. Evaluación red
		System.out.println("\n4. Evaluación del modelo");
		evaluarModelo(red, ejemplos);

		// 5. Caso de ejemplo
		System.out.println("\n5. Caso de ejemplo");
		probarEjemplo(red);

		// 6. Entrenamiento y evaluación de Perceptrón (clasificación intersección A-B con obstáculo)
		System.out.println("\n6. Entrenamiento del Perceptrón (clasificación de intersección)");
		int[] etiquetas = generador.construirEtiquetasClasificacion(ejemplos);
		double[][] X = entradas; // mismas 8 features normalizadas

		int n = X.length;
		int nTrain = (int) (n * 0.8);
		double[][] Xtrain = new double[nTrain][];
		int[] yTrain = new int[nTrain];
		double[][] Xvalid = new double[n - nTrain][];
		int[] yValid = new int[n - nTrain];
		for (int i = 0; i < nTrain; i++) { Xtrain[i] = X[i]; yTrain[i] = etiquetas[i]; }
		for (int i = nTrain; i < n; i++) { Xvalid[i - nTrain] = X[i]; yValid[i - nTrain] = etiquetas[i]; }

		Perceptron perc = new Perceptron(8, 0.1, new Random(7));
		perc.entrenar(Xtrain, yTrain, 50, true);
		double accTrain = perc.exactitud(Xtrain, yTrain);
		double accValid = perc.exactitud(Xvalid, yValid);
		System.out.printf("Exactitud Perceptrón - Train: %.2f%%, Valid: %.2f%%%n", accTrain * 100, accValid * 100);
	}

	private static void evaluarModelo(RedNeuronal red, EjemploEntrenamiento[] ejemplos) {
		double errorTotal = 0;
		int prediccionesCorrectas = 0;
		int numPruebas = Math.min(1000, ejemplos.length);

		for (int i = 0; i < numPruebas; i++) {
			EjemploEntrenamiento ejemplo = ejemplos[i];
			double[] entrada = ejemplo.toEntrada();
			double[] salidaEsperada = ejemplo.toSalida();
			double[] prediccion = red.predecir(entrada);

			double error = 0;
			for (int j = 0; j < prediccion.length; j++) {
				double diff = (prediccion[j] - salidaEsperada[j]) * 10; // Desnormalizar
				error += Math.abs(diff);
			}
			errorTotal += error;

			if (error / 4 < 0.5) {
				prediccionesCorrectas++;
			}
		}

		double mae = errorTotal / (numPruebas * 4);
		double precision = (double) prediccionesCorrectas / numPruebas * 100;

		System.out.printf("Error Medio Absoluto (MAE): %.3f unidades%n", mae);
		System.out.printf("Precisión: %.1f%% (predicciones con error < 0.5 unidades)%n", precision);
	}

	private static void probarEjemplo(RedNeuronal red) {
		Punto A = new Punto(1.0, 1.0);
		Punto B = new Punto(9.0, 9.0);
		Obstaculo obst = new Obstaculo(new Punto(4.0, 4.0), new Punto(6.0, 6.0));

		double[] entrada = {
			A.x / 10.0, A.y / 10.0,
			B.x / 10.0, B.y / 10.0,
			obst.inicio.x / 10.0, obst.inicio.y / 10.0,
			obst.fin.x / 10.0, obst.fin.y / 10.0
		};

		double[] prediccion = red.predecir(entrada);
		Punto P1_pred = new Punto(prediccion[0] * 10, prediccion[1] * 10);
		Punto P2_pred = new Punto(prediccion[2] * 10, prediccion[3] * 10);

		System.out.println("Entrada:");
		System.out.println("  A: " + A);
		System.out.println("  B: " + B);
		System.out.println("  Obstáculo: " + obst.inicio + " → " + obst.fin);
		System.out.println();
		System.out.println("Predicción de la red:");
		System.out.println("  P1: " + P1_pred);
		System.out.println("  P2: " + P2_pred);
		System.out.println();
		System.out.printf("Ruta total: A → P1 → P2 → B%n");
		System.out.printf("Distancia total: %.2f unidades%n",
				A.distancia(P1_pred) + P1_pred.distancia(P2_pred) + P2_pred.distancia(B));
	}
}


