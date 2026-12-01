package logico;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class Sistema implements Serializable {

	private static final long serialVersionUID = 7144875664777846294L;
	private ArrayList<Empleado> misEmpleados;
	private ArrayList<Plan> misPlanes;
	private ArrayList<Servicio> misServicios;
	private ArrayList<Contrato> misContratos;
	private ArrayList<Factura> misFacturas;
	private ArrayList<Cliente> misClientes;
	private Object usuarioLogueado;
	private static Sistema sistema = null;

	public Sistema() {
		super();
		this.misEmpleados = new ArrayList<Empleado>();
		this.misPlanes = new ArrayList<Plan>();
		this.misServicios = new ArrayList<Servicio>();
		this.misContratos = new ArrayList<Contrato>();
		this.misFacturas = new ArrayList<Factura>();
		this.misClientes = new ArrayList<Cliente>();
		this.usuarioLogueado = null;
	}

	public static Sistema getInstance() {
		if (sistema == null) {
			sistema = new Sistema();
		}
		return sistema;
	}

	public static Sistema getSistema() {
		return sistema;
	}

	public static void setSistema(Sistema sistema) {
		Sistema.sistema = sistema;
	}

	public Object getUsuarioLogueado() {
		return usuarioLogueado;
	}

	public void setUsuarioLogueado(Object usuarioLogueado) {
		this.usuarioLogueado = usuarioLogueado;
	}

	public ArrayList<Empleado> getMisEmpleados() {
		return misEmpleados;
	}

	public void setMisEmpleados(ArrayList<Empleado> misEmpleados) {
		this.misEmpleados = misEmpleados;
	}

	public ArrayList<Plan> getMisPlanes() {
		return misPlanes;
	}

	public void setMisPlanes(ArrayList<Plan> misPlanes) {
		this.misPlanes = misPlanes;
	}

	public ArrayList<Servicio> getMisServicios() {
		return misServicios;
	}

	public void setMisServicios(ArrayList<Servicio> misServicios) {
		this.misServicios = misServicios;
	}

	public ArrayList<Contrato> getMisContratos() {
		return misContratos;
	}

	public void setMisContratos(ArrayList<Contrato> misContratos) {
		this.misContratos = misContratos;
	}

	public ArrayList<Factura> getMisFacturas() {
		return misFacturas;
	}

	public void setMisFacturas(ArrayList<Factura> misFacturas) {
		this.misFacturas = misFacturas;
	}

	public ArrayList<Cliente> getMisClientes() {
		return misClientes;
	}

	public void setMisClientes(ArrayList<Cliente> misClientes) {
		this.misClientes = misClientes;
	}

	public Cliente buscarClientePorId(String id) {
		if (id == null) {
			return null;
		}
		for (Cliente c : misClientes) {
			if (c != null && c.getIdCliente() != null && id.equalsIgnoreCase(c.getIdCliente())) {
				return c;
			}
		}
		return null;
	}

	public Plan buscarPlanPorId(String id) {
		if (id == null) {
			return null;
		}
		for (Plan p : misPlanes) {
			if (p != null && p.getIdPlan() != null && id.equalsIgnoreCase(p.getIdPlan())) {
				return p;
			}
		}
		return null;
	}

	public Contrato buscarContratoPorId(String id) {
		if (id == null) {
			return null;
		}
		for (Contrato c : misContratos) {
			if (c != null && c.getIdContrato() != null && id.equalsIgnoreCase(c.getIdContrato())) {
				return c;
			}
		}
		return null;
	}

	public Factura buscarFacturaPorId(String id) {
		if (id == null) {
			return null;
		}
		for (Factura f : misFacturas) {
			if (f != null && f.getIdFactura() != null && id.equalsIgnoreCase(f.getIdFactura())) {
				return f;
			}
		}
		return null;
	}

	public void registrarPagoFactura(String idfactura) {
		Factura factura = buscarFacturaPorId(idfactura);
		if (factura != null && !factura.isPagada()) {
			factura.setPagada(true);
			factura.setFechaPago(new Date());

			if (factura.getCliente() != null) {
				factura.getCliente().facturasPorPagar();
			}
		}
	}

	public ArrayList<Factura> obtenerFacturasPendientes() {
		ArrayList<Factura> pendientes = new ArrayList<>();

		for (Factura f : misFacturas) {
			if (f != null && !f.isPagada()) {
				pendientes.add(f);
			}
		}
		return pendientes;
	}

	public void registrarCliente(Cliente cliente) {
		if (cliente == null || cliente.getIdCliente() == null) {
			return;
		}
		boolean existe = false;

		for (Cliente aux : misClientes) {
			if (aux != null && aux.getIdCliente() != null && aux.getIdCliente().equals(cliente.getIdCliente())) {
				existe = true;
				break;
			}
		}

		if (!existe) {
			misClientes.add(cliente);
		}
	}

	public void registrarPlan(Plan plan) {
		if (plan == null || plan.getIdPlan() == null) {
			return;
		}
		boolean existe = false;

		for (Plan aux : misPlanes) {
			if (aux != null && aux.getIdPlan() != null && aux.getIdPlan().equals(plan.getIdPlan())) {
				existe = true;
				break;
			}
		}

		if (!existe) {
			misPlanes.add(plan);
		}
	}

	public void registrarEmpleado(Empleado empleado) {
		if (empleado != null) {
			misEmpleados.add(empleado);
		}
	}

	public void registrarContrato(Contrato contrato) {
		if (contrato == null || contrato.getCliente() == null) {
			return;
		}

		if (misContratos == null) {
			misContratos = new ArrayList<Contrato>();
		}
		
		boolean existe = false;
		for (Contrato aux : misContratos) {
			if (aux != null && aux.getIdContrato() != null && contrato.getIdContrato() != null
					&& aux.getIdContrato().equals(contrato.getIdContrato())) {
				existe = true;
				break;
			}
		}

		Cliente cliente = contrato.getCliente();
		cliente.facturasPorPagar();
		boolean deuda = cliente.isDesactivado();

		if (!existe && !deuda) {
			contrato.setEstadoContrato(true);
			if (contrato.getPlan() != null) {
				contrato.getPlan().setEstado(true);
			}
			misContratos.add(contrato);

			if (cliente.getContratos() != null && !cliente.getContratos().contains(contrato)) {
				cliente.getContratos().add(contrato);
			}
			
			if (contrato.getComercialAsignado() instanceof Comercial) {
				Comercial comercial = (Comercial) contrato.getComercialAsignado();
				comercial.setVentasRealizadas(comercial.getVentasRealizadas() + 1);
			}
		}
	}

	private float calcularMontoCliente(Cliente cliente) {
		float total = 0.0f;
		if (cliente == null || cliente.getIdCliente() == null) {
			return total;
		}

		for (Contrato contrato : misContratos) {
			if (contrato != null && contrato.getCliente() != null && contrato.getCliente().getIdCliente() != null
					&& contrato.getCliente().getIdCliente().equalsIgnoreCase(cliente.getIdCliente())
					&& contrato.getPlan() != null) {
				total += contrato.getPlan().getPrecioBase();
			}
		}
		return total;
	}

	public ArrayList<Factura> generarFacturasTodosLosClientes() {
		ArrayList<Factura> generadas = new ArrayList<>();
		Date hoy = new Date();
		int numeroId = misFacturas.size() + 1;

		if(misContratos == null) {
			return generadas;
		}
		
		Calendar calHoy = Calendar.getInstance();
		calHoy.setTime(hoy);
		
		for (Contrato contrato : misContratos) {
			if (contrato == null || !contrato.getEstadoContrato()) {
				continue;
			}

			Cliente cliente = contrato.getCliente();
			Date fechaInicio = contrato.getFechaInicio();
			if (cliente == null || fechaInicio == null || fechaInicio.after(hoy)) {
				continue;
			}

			float monto = (contrato.getCargoFijoMensual() > 0)
					? contrato.getCargoFijoMensual()
					: (contrato.getPlan() != null ? contrato.getPlan().getPrecioBase() : 0.0f);

			if (monto <= 0) {
				continue;
			}

			Calendar calInicio = Calendar.getInstance();
			calInicio.setTime(fechaInicio);
			int diaCorte = calInicio.get(Calendar.DAY_OF_MONTH);

			Calendar ciclo = (Calendar) calInicio.clone();

			while (!ciclo.after(calHoy)) {
				Date fechaCiclo = ciclo.getTime();

				if (!yaTieneFacturaEnMes(cliente, fechaCiclo)) {
					String idFactura = "FAC-" + numeroId;
					numeroId++;

					Factura nuevaFactura = new Factura(idFactura, cliente, fechaCiclo, null, monto, false);

					misFacturas.add(nuevaFactura);
					generadas.add(nuevaFactura);

					if (contrato.getFacturas() != null) {
						contrato.getFacturas().add(nuevaFactura);
					}
					if (cliente.getFacturas() != null) {
						cliente.getFacturas().add(nuevaFactura);
					}
				}

				int siguienteMes = ciclo.get(Calendar.MONTH) + 1;
				int siguienteAnio = ciclo.get(Calendar.YEAR);
				if (siguienteMes > Calendar.DECEMBER) {
					siguienteMes = Calendar.JANUARY;
					siguienteAnio++;
				}

				Calendar siguienteCiclo = Calendar.getInstance();
				siguienteCiclo.set(Calendar.YEAR, siguienteAnio);
				siguienteCiclo.set(Calendar.MONTH, siguienteMes);
				int maxDia = siguienteCiclo.getActualMaximum(Calendar.DAY_OF_MONTH);
				siguienteCiclo.set(Calendar.DAY_OF_MONTH, Math.min(diaCorte, maxDia));
				siguienteCiclo.set(Calendar.HOUR_OF_DAY, calInicio.get(Calendar.HOUR_OF_DAY));
				siguienteCiclo.set(Calendar.MINUTE, calInicio.get(Calendar.MINUTE));
				siguienteCiclo.set(Calendar.SECOND, calInicio.get(Calendar.SECOND));
				siguienteCiclo.set(Calendar.MILLISECOND, calInicio.get(Calendar.MILLISECOND));

				ciclo = siguienteCiclo;
			}
			cliente.facturasPorPagar();
			}
		return generadas;
	}

	private boolean yaTieneFacturaEnMes(Cliente cliente, Date fechaCiclo) {
		if (cliente == null || cliente.getIdCliente() == null || fechaCiclo == null || misFacturas == null) {
			return false;
		}

		Calendar calCiclo = Calendar.getInstance();
		calCiclo.setTime(fechaCiclo);

		Calendar calFactura = Calendar.getInstance();

		for (Factura f : misFacturas) {
			if (f == null || f.getCliente() == null || f.getCliente().getIdCliente() == null
					|| f.getFechaEmision() == null) {
				continue;
			}

			if (f.getCliente().getIdCliente().equalsIgnoreCase(cliente.getIdCliente())) {
				calFactura.setTime(f.getFechaEmision());
				boolean mismoMes = calFactura.get(Calendar.MONTH) == calCiclo.get(Calendar.MONTH);
				boolean mismoAnio = calFactura.get(Calendar.YEAR) == calCiclo.get(Calendar.YEAR);
				if (mismoMes && mismoAnio) {
					return true;
				}
			}
		}

		return false;
	}

	private boolean clienteYaFacturado(Cliente cliente) {
		if (cliente == null || cliente.getIdCliente() == null) {
			return false;
		}
		for (Factura f : misFacturas) {
			if (f != null && f.getCliente() != null && f.getCliente().getIdCliente() != null
					&& f.getCliente().getIdCliente().equalsIgnoreCase(cliente.getIdCliente())) {
				return true;
			}
		}
		return false;
	}

	public void eliminarContrato(String id) {
		Contrato aux = buscarContratoPorId(id);
		if (aux != null && !aux.getEstadoContrato()) {
			misContratos.remove(aux);
		}
	}

	public boolean confirmarLogin(String usuario, String contrasena) {
		usuarioLogueado = null;

		if (usuario == null || contrasena == null) {
			return false;
		}

		if (misEmpleados != null) {
			for (Empleado emp : misEmpleados) {
				if (emp != null && usuario.equals(emp.getNombre()) && contrasena.equals(emp.getContrasena())) {
					usuarioLogueado = emp;
					return true;
				}
			}
		}

		if (misClientes != null) {
			for (Cliente cli : misClientes) {
				if (cli != null && usuario.equals(cli.getNombre()) && contrasena.equals(cli.getContrasena())) {
					usuarioLogueado = cli;
					return true;
				}
			}
		}

		return false;
	}

	public void desactivarDespuesDeFactura(String idContrato) {
		Contrato auxContrato = buscarContratoPorId(idContrato);
		if (auxContrato == null || auxContrato.getCliente() == null) {
			return;
		}

		if (auxContrato.getPlan() != null) {
			auxContrato.getPlan().setEstado(false);
		}
	}

	public Factura buscarFacturaDeContrato(Contrato target) {
		if (target == null || misFacturas == null) {
			return null;
		}

		Factura coincidenciaSinPagar = null;

		for (Factura f : misFacturas) {
			if (f == null || f.getCliente() == null || f.getCliente().getContratos() == null) {
				continue;
			}

			boolean contratoPerteneceAlCliente = false;
			for (Contrato c : f.getCliente().getContratos()) {
				if (c == null) {
					continue;
				}
				boolean mismaRef = (c == target) || c.equals(target);
				boolean mismoId = c.getIdContrato() != null && target.getIdContrato() != null
						&& c.getIdContrato().equals(target.getIdContrato());

				if (mismaRef || mismoId) {
					contratoPerteneceAlCliente = true;
					break;
				}
			}

			if (!contratoPerteneceAlCliente) {
				continue;
			}

			boolean coincideMonto = Math.abs(f.getMontoTotal() - target.getCargoFijoMensual()) < 0.01f;
			boolean esUnicoContrato = f.getCliente().getContratos().size() == 1;

			if (coincideMonto || esUnicoContrato) {
				if (f.isPagada()) {
					return f;
				}
				if (coincidenciaSinPagar == null) {
					coincidenciaSinPagar = f;
				}
			}
		}

		return coincidenciaSinPagar;
	}
}
