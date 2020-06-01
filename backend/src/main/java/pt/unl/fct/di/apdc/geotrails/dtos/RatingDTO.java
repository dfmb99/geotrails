package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;

@Getter
@NoArgsConstructor
public class RatingDTO {

	
	private Long id, path;
	private String owner;
	private int rating;
	
	protected RatingDTO(RatingDAO obj) {
		this.id = obj.getId();
		this.path = obj.getPath();
		this.owner = obj.getOwner();
		this.rating = obj.getRating();
	}
	
	public static RatingDTO newInstance(RatingDAO rating) {
		return new RatingDTO(rating);
	}
}
