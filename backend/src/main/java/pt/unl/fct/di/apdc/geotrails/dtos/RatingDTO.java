package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RatingDTO {

	
	private Long id, path;
	private String owner;
	private int rating;
	
	public RatingDTO(RatingDAO obj) {
		this.id = obj.getId();
		this.path = obj.getPath();
		this.owner = obj.getOwner();
		this.rating = obj.getRating();
	}
}
