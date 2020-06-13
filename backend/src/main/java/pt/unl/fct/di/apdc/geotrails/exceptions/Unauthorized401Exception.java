package pt.unl.fct.di.apdc.geotrails.exceptions;

public class Unauthorized401Exception extends RuntimeException {

	private static final long serialVersionUID = -1113098974383990672L;

	public Unauthorized401Exception(String message) {
		super(message);
	}
}