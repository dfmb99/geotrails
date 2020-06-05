package pt.unl.fct.di.apdc.geotrails.utils.pdf;

public enum Spacing {
	
	BIG(2.0f), MEDIUM(1.75f), SMALL(1.5f);

	final float value;

	Spacing(float value) {
		this.value = value;
	}
}