package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import com.google.cloud.datastore.LatLng;
import pt.unl.fct.di.apdc.geotrails.dtos.RiskZoneDTO;

@Setter
@Getter
@NoArgsConstructor
@Entity(name = "riskZone")
public class RiskZoneDAO implements DAO {

	private static final long serialVersionUID = 2713771443011449639L;

	@Id
	private Long id;
	
	private LatLng location;
	
	@Unindexed
	private String description;
	
	protected RiskZoneDAO(RiskZoneDTO dto) {
		this.location = dto.getLocation();
		this.description = dto.getDescription();
	}
	
	public static RiskZoneDAO newInstance(RiskZoneDTO dto) {
		RiskZoneDAO dao = new RiskZoneDAO(dto);
		dao.validOrThrow();
		return dao;
	}
	
	@Override
	public void validOrThrow() {
		if(location == null || description == null)
			throw new BadRequestException(BAD_REQUEST);
	}
}