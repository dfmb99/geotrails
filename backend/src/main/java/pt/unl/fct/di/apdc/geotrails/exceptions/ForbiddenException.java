package pt.unl.fct.di.apdc.geotrails.exceptions;

public class ForbiddenException extends RuntimeException {

	private static final long serialVersionUID = 7312560570164392681L;

	public ForbiddenException(String message) {
		super(message);
	}
}