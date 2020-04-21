package pt.unl.fct.di.apdc.geotrails.exceptions;

public class UnauthorizedException extends RuntimeException {

	private static final long serialVersionUID = -1113098974383990672L;

	public UnauthorizedException(String message) {
		super(message);
	}
}