package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.Getter;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.utils.types.LatLng;

@Getter
@Setter
public class CoordinatesDTO {

	private LatLng southwest, northeast;
}