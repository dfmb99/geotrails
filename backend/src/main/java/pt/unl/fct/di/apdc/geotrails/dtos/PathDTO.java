package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.LatLng;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PathDTO {
	
	private Long id;
	private String owner, title, description;
	private Double euclidean, rating;
	private Integer diff;
	private List<String> topics, photos;
	private List<LatLng> points;
	
	public PathDTO(PathDAO path) {
		this.id = path.getId();
		this.owner = path.getOwner();
		this.description = path.getDescription();
		this.title = path.getTitle();
		this.rating = path.getRating();
		this.photos = path.getPhotos();
		this.diff = path.getDiff();
		this.topics = path.getTopics();
		this.points = path.getPoints();
		this.euclidean = path.getEuclidean();
	}
}