package javaapplication6;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Random;

public class AppUI extends JFrame {

	private final Random random = new Random(42);
	private GeneradorDatos generador;
	private EjemploEntrenamiento[] dataset;
	private RedNeuronal red;
	private Perceptron perceptron;
	private EjemploEntrenamiento ejemploActual;
	private double[] prediccionActual; // [p1x, p1y, p2x, p2y]

	private final JButton btnGenerar = new JButton("Generar datos");
	private final JButton btnEntrenarRed = new JButton("Entrenar red");
	private final JButton btnEvaluarRed = new JButton("Evaluar red");
	private final JButton btnEjemplo = new JButton("Predecir ejemplo");
	private final JButton btnPerc = new JButton("Perceptrón train/eval");
	private final JTextArea log = new JTextArea(10, 60);
	private final JPanel panelDibujo = new PanelDibujo();

	public AppUI() {
		super("Navegación con Redes Neuronales - Demo");
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		generador = new GeneradorDatos(random);
		red = new RedNeuronal(new int[]{8, 32, 32, 16, 4}, 0.05, new Random(123));
		perceptron = new Perceptron(8, 0.1, new Random(7));

		JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
		controles.add(btnGenerar);
		controles.add(btnEntrenarRed);
		controles.add(btnEvaluarRed);
		controles.add(btnEjemplo);
		controles.add(btnPerc);
		add(controles, BorderLayout.NORTH);

		panelDibujo.setPreferredSize(new Dimension(640, 480));
		add(panelDibujo, BorderLayout.CENTER);

		log.setEditable(false);
		JScrollPane scroll = new JScrollPane(log);
		add(scroll, BorderLayout.SOUTH);

		bindActions();
		pack();
		setLocationRelativeTo(null);
	}

	private void bindActions() {
		btnGenerar.addActionListener(this::onGenerar);
		btnEntrenarRed.addActionListener(this::onEntrenarRed);
		btnEvaluarRed.addActionListener(this::onEvaluarRed);
		btnEjemplo.addActionListener(this::onEjemplo);
		btnPerc.addActionListener(this::onPerceptron);
	}

	private void onGenerar(ActionEvent e) {
		btnGenerar.setEnabled(false);
		new SwingWorker<Void, Void>() {
			@Override protected Void doInBackground() {
				log.append("Generando 10.000 ejemplos...\n");
				dataset = generador.generarConjuntoDatos(10000);
				log.append("Listo.\n");
				return null;
			}
			@Override protected void done() { btnGenerar.setEnabled(true); repaint(); }
		}.execute();
	}

	private void onEntrenarRed(ActionEvent e) {
		if (dataset == null) { log.append("Primero generá datos.\n"); return; }
		btnEntrenarRed.setEnabled(false);
		new SwingWorker<Void, Void>() {
			@Override protected Void doInBackground() {
				log.append("Preparando entradas/salidas...\n");
				double[][] X = generador.construirEntradas(dataset);
				double[][] Y = generador.construirSalidas(dataset);
				log.append("Entrenando red (1000 épocas)...\n");
				red.entrenar(X, Y, 1000);
				log.append("Red entrenada.\n");
				return null;
			}
			@Override protected void done() { btnEntrenarRed.setEnabled(true); }
		}.execute();
	}

	private void onEvaluarRed(ActionEvent e) {
		if (dataset == null) { log.append("Primero generá datos.\n"); return; }
		new SwingWorker<Void, Void>() {
			@Override protected Void doInBackground() {
				log.append("Evaluando red...\n");
				double errorTotal = 0;
				int correctas = 0;
				int num = Math.min(1000, dataset.length);
				for (int i = 0; i < num; i++) {
					double[] y = dataset[i].toSalida();
					double[] p = red.predecir(dataset[i].toEntrada());
					double err = 0; for (int j = 0; j < p.length; j++) err += Math.abs((p[j]-y[j])*10);
					errorTotal += err;
					if (err/4 < 0.5) correctas++;
				}
				double mae = errorTotal / (num * 4);
				double prec = (double) correctas / num * 100.0;
				log.append(String.format("MAE: %.3f, Precisión<0.5u: %.1f%%%n", mae, prec));
				
				// NUEVO: Validar rutas predichas
				int rutasValidas = 0;
				for (int i = 0; i < Math.min(100, num); i++) {
					if (validarRutaPredicha(dataset[i], red.predecir(dataset[i].toEntrada()))) {
						rutasValidas++;
					}
				}
				log.append(String.format("Rutas válidas (sin cruzar obstáculo): %d/%d (%.1f%%)%n", 
					rutasValidas, Math.min(100, num), (double)rutasValidas/Math.min(100, num)*100));
				return null;
			}
		}.execute();
	}

	// NUEVO: Método para validar rutas más inteligentemente
	private boolean validarRutaPredicha(EjemploEntrenamiento ej, double[] prediccion) {
		Punto A = ej.A;
		Punto B = ej.B;
		Punto P1_pred = new Punto(prediccion[0] * 10, prediccion[1] * 10);
		Punto P2_pred = new Punto(prediccion[2] * 10, prediccion[3] * 10);
		
		// Probar diferentes rutas posibles
		boolean rutaDirecta = !ej.obstaculo.intersecta(ej.A, ej.B);
		if (rutaDirecta) return true; // No necesita desvío
		
		// NUEVO: Validar según la ruta real elegida durante el entrenamiento
		switch (ej.rutaElegida) {
			case DIRECTA_P1:
				// Ruta A → P1 → B
				return !ej.obstaculo.intersecta(ej.A, P1_pred) && !ej.obstaculo.intersecta(P1_pred, ej.B);
			case DIRECTA_P2:
				// Ruta A → P2 → B
				return !ej.obstaculo.intersecta(ej.A, P2_pred) && !ej.obstaculo.intersecta(P2_pred, ej.B);
			case P1_P2:
				// Ruta A → P1 → P2 → B
				return !ej.obstaculo.intersecta(ej.A, P1_pred) && 
					   !ej.obstaculo.intersecta(P1_pred, P2_pred) && 
					   !ej.obstaculo.intersecta(P2_pred, ej.B);
			case P2_P1:
				// Ruta A → P2 → P1 → B
				return !ej.obstaculo.intersecta(ej.A, P2_pred) && 
					   !ej.obstaculo.intersecta(P2_pred, P1_pred) && 
					   !ej.obstaculo.intersecta(P1_pred, ej.B);
			default:
				// Fallback: probar todas las rutas
				boolean ruta1 = !ej.obstaculo.intersecta(ej.A, P1_pred) && !ej.obstaculo.intersecta(P1_pred, ej.B);
				boolean ruta2 = !ej.obstaculo.intersecta(ej.A, P2_pred) && !ej.obstaculo.intersecta(P2_pred, ej.B);
				boolean ruta3 = !ej.obstaculo.intersecta(ej.A, P1_pred) && 
							   !ej.obstaculo.intersecta(P1_pred, P2_pred) && 
							   !ej.obstaculo.intersecta(P2_pred, ej.B);
				boolean ruta4 = !ej.obstaculo.intersecta(ej.A, P2_pred) && 
							   !ej.obstaculo.intersecta(P2_pred, P1_pred) && 
							   !ej.obstaculo.intersecta(P1_pred, ej.B);
				return ruta1 || ruta2 || ruta3 || ruta4;
		}
	}

	private void onEjemplo(ActionEvent e) {
		if (dataset == null) { log.append("Primero generá datos.\n"); return; }
		EjemploEntrenamiento elegido = null;
		for (int t = 0; t < 200; t++) {
			EjemploEntrenamiento cand = dataset[random.nextInt(dataset.length)];
			if (cand.obstaculo.intersecta(cand.A, cand.B)) { elegido = cand; break; }
		}
		if (elegido == null) elegido = dataset[random.nextInt(dataset.length)];
		ejemploActual = elegido;
		prediccionActual = red != null ? red.predecir(ejemploActual.toEntrada()) : null;
		log.append("Ejemplo seleccionado. Intersección A-B con obstáculo: " +
				(ejemploActual.obstaculo.intersecta(ejemploActual.A, ejemploActual.B) ? "sí" : "no") + "\n");
		log.append("Ruta elegida durante entrenamiento: " + ejemploActual.rutaElegida + "\n");
		repaint();
	}

	private void onPerceptron(ActionEvent e) {
		if (dataset == null) { log.append("Primero generá datos.\n"); return; }
		btnPerc.setEnabled(false);
		new SwingWorker<Void, Void>() {
			@Override protected Void doInBackground() {
				log.append("Entrenando Perceptrón...\n");
				double[][] X = generador.construirEntradas(dataset);
				int[] y = generador.construirEtiquetasClasificacion(dataset);
				int n = X.length, nTrain = (int)(n*0.8);
				double[][] Xtr = new double[nTrain][]; int[] ytr = new int[nTrain];
				double[][] Xva = new double[n-nTrain][]; int[] yva = new int[n-nTrain];
				for (int i = 0; i < nTrain; i++) { Xtr[i] = X[i]; ytr[i] = y[i]; }
				for (int i = nTrain; i < n; i++) { Xva[i-nTrain] = X[i]; yva[i-nTrain] = y[i]; }
				perceptron.entrenar(Xtr, ytr, 50, true);
				double accTr = perceptron.exactitud(Xtr, ytr);
				double accVa = perceptron.exactitud(Xva, yva);
				log.append(String.format("Perceptrón Exactitud - Train: %.2f%%, Valid: %.2f%%%n", accTr*100, accVa*100));
				return null;
			}
			@Override protected void done() { btnPerc.setEnabled(true); }
		}.execute();
	}

	private class PanelDibujo extends JPanel {
		@Override protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g;
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int w = getWidth(), h = getHeight();
			int pad = 40;
			int xmin = pad, ymin = pad, xmax = w - pad, ymax = h - pad;

			g2.setColor(Color.WHITE);
			g2.fillRect(0, 0, w, h);
			g2.setColor(Color.GRAY);
			g2.drawRect(xmin, ymin, xmax - xmin, ymax - ymin);
			for (int i = 1; i < 10; i++) {
				int x = xmin + i * (xmax - xmin) / 10;
				int y = ymin + i * (ymax - ymin) / 10;
				g2.drawLine(x, ymin, x, ymax);
				g2.drawLine(xmin, y, xmax, y);
			}

			if (ejemploActual != null) {
				// Escala 0..10 -> panel
				Punto A = ejemploActual.A;
				Punto B = ejemploActual.B;
				Obstaculo obst = ejemploActual.obstaculo;
				int ax = mapX(A.x, xmin, xmax), ay = mapY(A.y, ymin, ymax);
				int bx = mapX(B.x, xmin, xmax), by = mapY(B.y, ymin, ymax);
				int ox1 = mapX(obst.inicio.x, xmin, xmax), oy1 = mapY(obst.inicio.y, ymin, ymax);
				int ox2 = mapX(obst.fin.x, xmin, xmax), oy2 = mapY(obst.fin.y, ymin, ymax);

				g2.setStroke(new BasicStroke(2f));
				g2.setColor(new Color(200,0,0));
				g2.drawLine(ox1, oy1, ox2, oy2);

				g2.setColor(new Color(0,120,255));
				drawPoint(g2, ax, ay, "A");
				g2.setColor(new Color(0,170,80));
				drawPoint(g2, bx, by, "B");

				if (prediccionActual != null) {
					int p1x = mapX(prediccionActual[0]*10, xmin, xmax);
					int p1y = mapY(prediccionActual[1]*10, ymin, ymax);
					int p2x = mapX(prediccionActual[2]*10, xmin, xmax);
					int p2y = mapY(prediccionActual[3]*10, ymin, ymax);

					g2.setColor(new Color(255,140,0));
					drawPoint(g2, p1x, p1y, "P1");
					drawPoint(g2, p2x, p2y, "P2");

					// Colorear en rojo si algún segmento cruza el obstáculo
					Punto p1World = new Punto(prediccionActual[0]*10, prediccionActual[1]*10);
					Punto p2World = new Punto(prediccionActual[2]*10, prediccionActual[3]*10);
					boolean inter1 = obst.intersecta(A, p1World);
					boolean inter2 = obst.intersecta(p1World, p2World);
					boolean inter3 = obst.intersecta(p2World, B);
					boolean anyInter = inter1 || inter2 || inter3;

					g2.setColor(anyInter ? new Color(220,0,0) : new Color(50,50,50));
					g2.setStroke(new BasicStroke(1.8f));
					g2.drawLine(ax, ay, p1x, p1y);
					g2.drawLine(p1x, p1y, p2x, p2y);
					g2.drawLine(p2x, p2y, bx, by);
				}
			}
		}

		private int mapX(double x, int xmin, int xmax) {
			return xmin + (int) Math.round((x / 10.0) * (xmax - xmin));
		}

		private int mapY(double y, int ymin, int ymax) {
			// Y aumenta hacia abajo
			return ymax - (int) Math.round((y / 10.0) * (ymax - ymin));
		}

		private void drawPoint(Graphics2D g2, int x, int y, String label) {
			int r = 5;
			g2.fillOval(x - r, y - r, 2 * r, 2 * r);
			g2.drawString(label, x + 6, y - 6);
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new AppUI().setVisible(true));
	}
}


