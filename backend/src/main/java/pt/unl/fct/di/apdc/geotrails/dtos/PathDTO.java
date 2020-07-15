package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.utils.types.Marker;

@Getter
@NoArgsConstructor
public class PathDTO {
	
	private Long id, quizId;
	private String owner, title, description;
	private Double euclidean, rating;
	private Integer diff;
	private boolean favourite, isOfTheDay;
	private Set<String> topics, photos, completed;
	private List<Marker> points, riskZones;
	
	protected PathDTO(PathDAO path) {
		this.id = path.getId();
		this.owner = path.getOwner();
		this.description = path.getDescription();
		this.favourite = path.isFavourite();
		this.title = path.getTitle();
		this.rating = path.getRating();
		this.photos = path.getPhotos();
		this.diff = path.getDiff();
		this.topics = path.getTopics();
		this.points = path.getPoints();
		this.euclidean = path.getEuclidean();
		this.riskZones = path.getRiskZones();
		this.completed = path.getFollowers();
		this.quizId = path.getQuizId();
		this.isOfTheDay = path.getIsOfTheDay();
	}
	
	public static PathDTO newInstance(PathDAO path) {
		return new PathDTO(path);
	}
}