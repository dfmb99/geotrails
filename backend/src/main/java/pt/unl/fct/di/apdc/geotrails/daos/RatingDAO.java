package pt.unl.fct.di.apdc.geotrails.daos;

import java.io.Serializable;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.RatingDTO;

@Setter
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Entity(name = "rating")
public class RatingDAO implements Serializable {

	private static final long serialVersionUID = 1005668565361785191L;

	@Id
	private Long id;
	
	private String owner;
	
	private Long path;
	
	private int rating;
	
	public static RatingDAO newInstance(RatingDTO dto) {
		return new RatingDAO(dto.getId(), dto.getOwner(), dto.getPath(), dto.getRating());
	}
}