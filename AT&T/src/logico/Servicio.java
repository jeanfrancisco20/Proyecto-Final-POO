package logico;

import java.io.Serializable;
import java.sql.Date;

public abstract class Servicio implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 4659214418894767257L;

	protected String idServicio;
	protected boolean estado;
	
	public Servicio(String idServicio, boolean estado) {
		super();
		this.idServicio = idServicio;
		this.estado = estado;
	}

	public String getIdServicio() {
		return idServicio;
	}

	public void setIdServicio(String idServicio) {
		this.idServicio = idServicio;
	}

	public boolean isEstado() {
		return estado;
	}

	public void setEstado(boolean estado) {
		this.estado = estado;
	}
	
	public abstract float costoMensual();
	
}
