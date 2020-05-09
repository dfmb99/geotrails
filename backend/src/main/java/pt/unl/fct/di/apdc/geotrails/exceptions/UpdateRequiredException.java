package pt.unl.fct.di.apdc.geotrails.exceptions;

public class UpdateRequiredException extends RuntimeException {

	private static final long serialVersionUID = 338674737902808364L;

	public UpdateRequiredException(String message) {
		super(message);
	}
}