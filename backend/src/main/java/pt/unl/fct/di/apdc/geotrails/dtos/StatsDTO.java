package pt.unl.fct.di.apdc.geotrails.dtos;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StatsDTO implements Serializable {

	private static final long serialVersionUID = 6323436428278658858L;
	private long end, premium, backOffice, root, diff0Path, diff1Path, diff2Path, diff3Path;

}