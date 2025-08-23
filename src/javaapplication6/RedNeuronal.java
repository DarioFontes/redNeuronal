package javaapplication6;

import java.util.Random;

public class RedNeuronal {

	private final int[] arquitectura;
	private final double[][][] pesos; // [capa][neurona_salida][neurona_entrada]
	private final double[][] sesgos;  // [capa][neurona]
	private final double[][] activaciones; // [capa][neurona]
	private final double tasaAprendizaje;
	private final Random random;

	public RedNeuronal(int[] arquitectura, double tasaAprendizaje) {
		this(arquitectura, tasaAprendizaje, new Random());
	}

	public RedNeuronal(int[] arquitectura, double tasaAprendizaje, Random random) {
		this.arquitectura = arquitectura.clone();
		this.tasaAprendizaje = tasaAprendizaje;
		this.random = random == null ? new Random() : random;

		int numCapas = this.arquitectura.length - 1;
		pesos = new double[numCapas][][];
		sesgos = new double[numCapas][];
		activaciones = new double[this.arquitectura.length][];

		for (int capa = 0; capa < this.arquitectura.length; capa++) {
			activaciones[capa] = new double[this.arquitectura[capa]];
		}

		for (int capa = 0; capa < numCapas; capa++) {
			int neuronasSalida = this.arquitectura[capa + 1];
			int neuronasEntrada = this.arquitectura[capa];

			pesos[capa] = new double[neuronasSalida][neuronasEntrada];
			sesgos[capa] = new double[neuronasSalida];

			double limite = Math.sqrt(6.0 / (neuronasEntrada + neuronasSalida));
			for (int j = 0; j < neuronasSalida; j++) {
				sesgos[capa][j] = this.random.nextGaussian() * 0.1;
				for (int i = 0; i < neuronasEntrada; i++) {
					pesos[capa][j][i] = (this.random.nextDouble() * 2 - 1) * limite;
				}
			}
		}
	}

	private double relu(double x) { return Math.max(0, x); }
	private double derivadaRelu(double x) { return x > 0 ? 1 : 0; }
	private double sigmoide(double x) {
		double z = Math.max(-500, Math.min(500, x));
		return 1.0 / (1.0 + Math.exp(-z));
	}
	private double derivadaSigmoideDesdeSalida(double y) { return y * (1 - y); }

	public double[] predecir(double[] entrada) {
		System.arraycopy(entrada, 0, activaciones[0], 0, entrada.length);
		for (int capa = 0; capa < pesos.length; capa++) {
			for (int neurona = 0; neurona < arquitectura[capa + 1]; neurona++) {
				double suma = sesgos[capa][neurona];
				for (int entradaIdx = 0; entradaIdx < arquitectura[capa]; entradaIdx++) {
					suma += activaciones[capa][entradaIdx] * pesos[capa][neurona][entradaIdx];
				}
				if (capa < pesos.length - 1) {
					activaciones[capa + 1][neurona] = relu(suma);
				} else {
					// CORREGIR: Usar función lineal en lugar de sigmoide para regresión
					activaciones[capa + 1][neurona] = suma; // Activación lineal
				}
			}
		}
		return activaciones[activaciones.length - 1].clone();
	}

	public void entrenar(double[] entrada, double[] salidaDeseada) {
		predecir(entrada);
		int numCapas = pesos.length;
		double[][] errores = new double[numCapas][];
		for (int capa = 0; capa < numCapas; capa++) {
			errores[capa] = new double[arquitectura[capa + 1]];
		}
		int capaSalida = numCapas - 1;
		for (int neurona = 0; neurona < arquitectura[capaSalida + 1]; neurona++) {
			double salida = activaciones[capaSalida + 1][neurona];
			double error = salidaDeseada[neurona] - salida;
			// CORREGIR: Para activación lineal, la derivada es 1
			errores[capaSalida][neurona] = error; // Era: error * derivadaSigmoideDesdeSalida(salida)
		}
		for (int capa = numCapas - 2; capa >= 0; capa--) {
			for (int neurona = 0; neurona < arquitectura[capa + 1]; neurona++) {
				double error = 0.0;
				for (int siguiente = 0; siguiente < arquitectura[capa + 2]; siguiente++) {
					error += errores[capa + 1][siguiente] * pesos[capa + 1][siguiente][neurona];
				}
				double activacion = activaciones[capa + 1][neurona];
				errores[capa][neurona] = error * derivadaRelu(activacion);
			}
		}
		for (int capa = 0; capa < numCapas; capa++) {
			for (int neurona = 0; neurona < arquitectura[capa + 1]; neurona++) {
				sesgos[capa][neurona] += tasaAprendizaje * errores[capa][neurona];
				for (int entradaIdx = 0; entradaIdx < arquitectura[capa]; entradaIdx++) {
					double delta = tasaAprendizaje * errores[capa][neurona] * activaciones[capa][entradaIdx];
					pesos[capa][neurona][entradaIdx] += delta;
				}
			}
		}
	}

	public void entrenar(double[][] datosEntrada, double[][] salidaDeseada, int epocas) {
		for (int epoca = 0; epoca < epocas; epoca++) {
			double errorTotal = 0.0;
			for (int i = 0; i < datosEntrada.length; i++) {
				entrenar(datosEntrada[i], salidaDeseada[i]);
				double[] prediccion = predecir(datosEntrada[i]);
				for (int j = 0; j < salidaDeseada[i].length; j++) {
					double error = salidaDeseada[i][j] - prediccion[j];
					errorTotal += error * error;
				}
			}
			if (epoca % 100 == 0) {
				double mse = errorTotal / (datosEntrada.length * salidaDeseada[0].length);
				System.out.printf("Época %d, MSE: %.6f%n", epoca, mse);
				
				// Debugging: mostrar algunos ejemplos de entrada/salida
				if (epoca == 0) {
					System.out.println("=== DEBUG: Ejemplos de entrada/salida ===");
					for (int i = 0; i < Math.min(3, datosEntrada.length); i++) {
						double[] entrada = datosEntrada[i];
						double[] salidaEsperada = salidaDeseada[i];
						double[] prediccion = predecir(entrada);
						System.out.printf("Ejemplo %d:%n", i);
						System.out.printf("  Entrada: [%.3f, %.3f, %.3f, %.3f, %.3f, %.3f, %.3f, %.3f]%n", 
							entrada[0], entrada[1], entrada[2], entrada[3], entrada[4], entrada[5], entrada[6], entrada[7]);
						System.out.printf("  Salida esperada: [%.3f, %.3f, %.3f, %.3f]%n", 
							salidaEsperada[0], salidaEsperada[1], salidaEsperada[2], salidaEsperada[3]);
						System.out.printf("  Predicción: [%.3f, %.3f, %.3f, %.3f]%n", 
							prediccion[0], prediccion[1], prediccion[2], prediccion[3]);
						System.out.println();
					}
					System.out.println("=== FIN DEBUG ===");
				}
			}
		}
	}
}


