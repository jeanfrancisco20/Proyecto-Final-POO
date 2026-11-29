package logico;

public class Internet extends Servicio {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private int velocidadBajada;
	private int velocidadSubida;
	private String tipoConexion;
	private float limiteDatosGB;
	
	public Internet(String idServicio, boolean estado, int velocidadBajada, int velocidadSubida,
			String tipoConexion, float limiteDatosGB) {
		super(idServicio, estado);
		this.velocidadBajada = velocidadBajada;
		this.velocidadSubida = velocidadSubida;
		this.tipoConexion = tipoConexion;
		this.limiteDatosGB = limiteDatosGB;
	}


	public int getVelocidadBajada() {
		return velocidadBajada;
	}


	public void setVelocidadBajada(int velocidadBajada) {
		this.velocidadBajada = velocidadBajada;
	}


	public int getVelocidadSubida() {
		return velocidadSubida;
	}


	public void setVelocidadSubida(int velocidadSubida) {
		this.velocidadSubida = velocidadSubida;
	}


	public String getTipoConexion() {
		return tipoConexion;
	}


	public void setTipoConexion(String tipoConexion) {
		this.tipoConexion = tipoConexion;
	}


	public float getLimiteDatosGB() {
		return limiteDatosGB;
	}


	public void setLimiteDatosGB(float limiteDatosGB) {
		this.limiteDatosGB = limiteDatosGB;
	}


	@Override
	public float costoMensual() {
		float tarifaBase = 0;

		if ("Fibra Optica".equalsIgnoreCase(tipoConexion)) {
	        tarifaBase = 800;
	    } else if ("HFC".equalsIgnoreCase(tipoConexion)) {
	        tarifaBase = 600;
	    } else if ("ADSL".equalsIgnoreCase(tipoConexion) || "Inalambrico".equalsIgnoreCase(tipoConexion)) {
	        tarifaBase = 400;
	    } else {
	        tarifaBase = 500;
	    }
	    
	    float costoVelocidad = (velocidadBajada * 8.0f) + (velocidadSubida * 4.0f);
	    
	    float costoDatos = (limiteDatosGB <= 0 || limiteDatosGB > 500) ? 300.0f : 0.0f;
	    
	    return tarifaBase + costoVelocidad + costoDatos;	
	}

}
