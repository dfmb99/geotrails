package pt.unl.fct.di.apdc.geotrails.exceptions;

public class NotFound404Exception extends RuntimeException {

	private static final long serialVersionUID = 1510484855206266518L;

	public NotFound404Exception(String message) {
		super(message);
	}
}