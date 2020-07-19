package pt.unl.fct.di.apdc.geotrails.utils.types;

import java.io.Serializable;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Entity(name = "marker")
public class Marker implements Serializable {

	private static final long serialVersionUID = -6033614411213974704L;
	private String title, text;
	private LatLng point;
	private Integer risk;

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;
		if (obj == this)
			return true;
		Marker m = (Marker) obj;
		return m.point.equals(point);
	}
}