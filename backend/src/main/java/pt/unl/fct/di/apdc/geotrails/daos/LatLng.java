package pt.unl.fct.di.apdc.geotrails.daos;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "latlng")
public class LatLng {

	private Double lat, lng;
	
}
