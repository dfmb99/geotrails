package pt.unl.fct.di.apdc.geotrails.exceptions;

public class FailedDependencyException extends RuntimeException {

	private static final long serialVersionUID = 4042631024079538507L;

	public FailedDependencyException(String arg0) {
		super(arg0);
	}
}