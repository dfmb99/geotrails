package pt.unl.fct.di.apdc.geotrails.exceptions;

public class NotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1510484855206266518L;

	public NotFoundException(String message) {
		super(message);
	}
}