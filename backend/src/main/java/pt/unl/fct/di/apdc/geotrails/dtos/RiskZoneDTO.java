package pt.unl.fct.di.apdc.geotrails.dtos;

import com.google.cloud.datastore.LatLng;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.RiskZoneDAO;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RiskZoneDTO {

	private Long id;
	private LatLng location;
	private String description;
	
	public RiskZoneDTO(RiskZoneDAO risk) {
		this.id = risk.getId();
		this.location = risk.getLocation();
		this.description = risk.getDescription();
	}
}