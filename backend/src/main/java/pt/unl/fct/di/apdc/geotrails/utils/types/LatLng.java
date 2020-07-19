package pt.unl.fct.di.apdc.geotrails.utils.types;

import java.io.Serializable;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "latlng")
public class LatLng implements Serializable {


	private static final long serialVersionUID = -6350802502860419448L;
	private Double lat, lng;

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		if (obj == this)
			return true;
		LatLng p = (LatLng) obj;
		return lat == p.lat && lng == p.lng;
	}
}