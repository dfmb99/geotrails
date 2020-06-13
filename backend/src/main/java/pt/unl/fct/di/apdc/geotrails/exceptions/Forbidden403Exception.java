package pt.unl.fct.di.apdc.geotrails.exceptions;

public class Forbidden403Exception extends RuntimeException {

	private static final long serialVersionUID = 7312560570164392681L;

	public Forbidden403Exception(String message) {
		super(message);
	}
}