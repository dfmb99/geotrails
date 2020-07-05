package pt.unl.fct.di.apdc.geotrails.daos;

import java.io.Serializable;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.RatingDTO;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Setter
@Getter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.RATING)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class RatingDAO implements Serializable {

	private static final long serialVersionUID = 1005668565361785191L;

	@Id
	private Long id;
	
	private String owner;
	
	private Long path;
	
	private Integer rating;
	
	public static RatingDAO newInstance(RatingDTO dto) {
		return new RatingDAO(null, dto.getOwner(), dto.getPath(), dto.getRating());
	}
}