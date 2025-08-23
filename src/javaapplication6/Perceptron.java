package javaapplication6;

import java.util.Random;

public class Perceptron {

    private final double[] pesos;
    private double sesgo;
    private final double tasaAprendizaje;
    private final Random random;

    public Perceptron(int numEntradas, double tasaAprendizaje, Random random) {
        if (numEntradas <= 0) {
            throw new IllegalArgumentException("numEntradas debe ser > 0");
        }
        this.tasaAprendizaje = tasaAprendizaje;
        this.random = random == null ? new Random() : random;
        this.pesos = new double[numEntradas];
        this.sesgo = this.random.nextGaussian() * 0.01;

        for (int i = 0; i < numEntradas; i++) {
            pesos[i] = this.random.nextGaussian() * 0.01;
        }
    }

    private double sigmoide(double x) {
        double z = Math.max(-500, Math.min(500, x));
        return 1.0 / (1.0 + Math.exp(-z));
    }

    private double derivadaSigmoideDesdeSalida(double y) {
        return y * (1.0 - y);
    }

    public double predecirProbabilidad(double[] entradas) {
        if (entradas.length != pesos.length) {
            throw new IllegalArgumentException("Dimensión de entrada inválida");
        }
        double suma = sesgo;
        for (int i = 0; i < entradas.length; i++) {
            suma += entradas[i] * pesos[i];
        }
        return sigmoide(suma);
    }

    public int predecirEtiqueta(double[] entradas) {
        return predecirProbabilidad(entradas) >= 0.5 ? 1 : 0;
    }

    public void entrenarEjemplo(double[] entradas, int etiqueta) {
        double y = predecirProbabilidad(entradas);
        double error = etiqueta - y;
        double grad = error * derivadaSigmoideDesdeSalida(y);
        for (int i = 0; i < pesos.length; i++) {
            pesos[i] += tasaAprendizaje * grad * entradas[i];
        }
        sesgo += tasaAprendizaje * grad;
    }

    public void entrenar(double[][] X, int[] y, int epocas, boolean barajar) {
        if (X.length != y.length) {
            throw new IllegalArgumentException("X e y deben tener la misma cantidad de ejemplos");
        }
        int n = X.length;
        int[] indices = new int[n];
        for (int i = 0; i < n; i++) indices[i] = i;

        for (int epoca = 0; epoca < epocas; epoca++) {
            if (barajar) {
                for (int i = n - 1; i > 0; i--) {
                    int j = random.nextInt(i + 1);
                    int tmp = indices[i];
                    indices[i] = indices[j];
                    indices[j] = tmp;
                }
            }

            for (int k = 0; k < n; k++) {
                int i = indices[k];
                entrenarEjemplo(X[i], y[i]);
            }
        }
    }

    public double exactitud(double[][] X, int[] y) {
        int correctas = 0;
        for (int i = 0; i < X.length; i++) {
            if (predecirEtiqueta(X[i]) == y[i]) correctas++;
        }
        return (double) correctas / X.length;
    }
}


