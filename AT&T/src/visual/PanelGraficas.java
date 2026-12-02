package visual;

import java.awt.Color;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot3D;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.util.Rotation;

import logico.Comercial;
import logico.Contrato;
import logico.Empleado;
import logico.Plan;
import logico.Sistema;

public class PanelGraficas extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final int INTERVALO_MS = 5000;

	private DefaultCategoryDataset datasetVentas;
	private DefaultPieDataset datasetPlanes;

	private volatile boolean ejecutando = true;
	private Thread hiloActualizacion;

	public PanelGraficas() {
		setLayout(new GridLayout(1, 2, 16, 16));
		setBorder(new EmptyBorder(16, 16, 16, 16));

		datasetVentas = new DefaultCategoryDataset();
		datasetPlanes = new DefaultPieDataset();

		actualizarDatos();

		JFreeChart chartVentas = ChartFactory.createBarChart3D(
				"Ventas por Comercial",
				"Comercial",
				"Ventas",
				datasetVentas,
				PlotOrientation.VERTICAL,
				true,
				true,
				false
		);
		estilizarGraficoBarras(chartVentas);

		JFreeChart chartPlanes = ChartFactory.createPieChart3D(
				"Planes M\u00E1s Contratados",
				datasetPlanes,
				true,
				true,
				false
		);
		estilizarGraficoCircular(chartPlanes);

		ChartPanel panelVentas = new ChartPanel(chartVentas);
		ChartPanel panelPlanes = new ChartPanel(chartPlanes);

		panelVentas.setMouseWheelEnabled(true);
		panelPlanes.setMouseWheelEnabled(true);

		add(panelVentas);
		add(panelPlanes);

		iniciarHiloActualizacion();
	}

	private void estilizarGraficoBarras(JFreeChart chart) {
		chart.setBackgroundPaint(new Color(1, 31, 101));
		if (chart.getTitle() != null) {
			chart.getTitle().setPaint(new Color(248, 250, 252));
		}
		if (chart.getLegend() != null) {
			chart.getLegend().setBackgroundPaint(new Color(2, 12, 71));
			chart.getLegend().setItemPaint(new Color(248, 250, 252));
		}
		CategoryPlot plot = chart.getCategoryPlot();
		plot.setBackgroundPaint(new Color(2, 12, 71));
		plot.setRangeGridlinePaint(new Color(32, 120, 207));
		plot.getDomainAxis().setTickLabelPaint(new Color(248, 250, 252));
		plot.getDomainAxis().setLabelPaint(new Color(248, 250, 252));
		plot.getRangeAxis().setTickLabelPaint(new Color(248, 250, 252));
		plot.getRangeAxis().setLabelPaint(new Color(248, 250, 252));
	}

	private void estilizarGraficoCircular(JFreeChart chart) {
		chart.setBackgroundPaint(new Color(1, 31, 101));
		if (chart.getTitle() != null) {
			chart.getTitle().setPaint(new Color(248, 250, 252));
		}
		if (chart.getLegend() != null) {
			chart.getLegend().setBackgroundPaint(new Color(2, 12, 71));
			chart.getLegend().setItemPaint(new Color(248, 250, 252));
		}
		PiePlot3D plot = (PiePlot3D) chart.getPlot();
		plot.setBackgroundPaint(new Color(2, 12, 71));
		plot.setDepthFactor(0.35);
		plot.setStartAngle(290D);
		plot.setDirection(Rotation.CLOCKWISE);
		plot.setForegroundAlpha(0.85f);
	}

	public synchronized void actualizarDatos() {
		datasetVentas.clear();
		for (Empleado emp : Sistema.getInstance().getMisEmpleados()) {
			if (emp instanceof Comercial) {
				Comercial com = (Comercial) emp;
				String etiqueta = (com.getNombre() != null && !com.getNombre().trim().isEmpty())
						? com.getNombre()
						: com.getIdEmpleado();
				datasetVentas.addValue(com.getVentasRealizadas(), "Ventas", etiqueta);
			}
		}

		Map<String, Integer> conteoPlanes = new LinkedHashMap<>();
		for (Contrato c : Sistema.getInstance().getMisContratos()) {
			if (c != null && c.getPlan() != null) {
				Plan p = c.getPlan();
				String nombrePlan = (p.getNombre() != null && !p.getNombre().trim().isEmpty())
						? p.getNombre()
						: p.getIdPlan();
				conteoPlanes.put(nombrePlan, conteoPlanes.getOrDefault(nombrePlan, 0) + 1);
			}
		}

		datasetPlanes.clear();
		for (Map.Entry<String, Integer> entry : conteoPlanes.entrySet()) {
			datasetPlanes.setValue(entry.getKey(), entry.getValue());
		}
	}

	private void iniciarHiloActualizacion() {
		ejecutando = true;
		hiloActualizacion = new Thread(new Runnable() {
			@Override
			public void run() {
				while (ejecutando) {
					try {
						Thread.sleep(INTERVALO_MS);
						if (!ejecutando) {
							break;
						}
						SwingUtilities.invokeLater(new Runnable() {
							@Override
							public void run() {
								if (ejecutando && isDisplayable()) {
									actualizarDatos();
								}
							}
						});
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
						break;
					}
				}
			}
		}, "Hilo-Actualizacion-Graficas");

		hiloActualizacion.setDaemon(true);
		hiloActualizacion.start();
	}

	public void detenerHilo() {
		ejecutando = false;
		if (hiloActualizacion != null) {
			hiloActualizacion.interrupt();
		}
	}
}
