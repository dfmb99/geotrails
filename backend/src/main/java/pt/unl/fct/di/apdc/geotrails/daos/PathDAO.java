package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.evaluate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;
import pt.unl.fct.di.apdc.geotrails.utils.types.Marker;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.PATH)
public class PathDAO implements DAO {

	private static final long serialVersionUID = -5130568959390110367L;

	@Id
	private Long id;
	
	private Long quizId;

	private String owner, title;

	@Unindexed
	private String description;

	private Double euclidean, rating;

	private Integer diff;
	
	@Transient
	private boolean favourite;

	@Unindexed
	private Set<String> topics, followers, photos;

	@Unindexed
	private List<Marker> points, riskZones;

	protected PathDAO(PathDTO path) {
		this.owner = path.getOwner();
		this.title = path.getTitle();
		this.rating = path.getRating();
		this.quizId = path.getQuizId();
		this.description = path.getDescription();
		this.euclidean = path.getEuclidean();
		this.diff = path.getDiff();
		this.topics = path.getTopics();
		this.points = path.getPoints();
		this.riskZones = path.getRiskZones();
		this.followers = new HashSet<>();
	}

	public static PathDAO newInstance(PathDTO path) {
		PathDAO dao = new PathDAO(path);
		dao.validOrThrow();
		return dao;
	}

	@Override
	public void validOrThrow() {
		if (owner == null || title == null || topics == null || topics.size() == 0 || points == null
				|| points.size() < 2)
			throw new BadRequest400Exception(BAD_REQUEST);
		topics.forEach(Utils::evaluate);
		points.forEach(p -> {
			evaluate(p.getText());
			evaluate(p.getTitle());
		});
		if (riskZones != null)
			riskZones.forEach(r -> {
				evaluate(r.getText());
				evaluate(r.getTitle());
			});
		evaluate(description);
		evaluate(title);
	}

	public void merge(PathDTO path) {
		String param = path.getTitle();
		if(param != null)
			setTitle(evaluate(param));
		param = path.getDescription();
		if(param != null)
			setDescription(evaluate(param));
		Double d = path.getEuclidean();
		if(d != null)
			setEuclidean(d);
		d = path.getRating();
		if(d != null)
			setRating(d);
		Integer diff = path.getDiff();
		if(diff != null)
			setDiff(diff);
		if(path.getPoints() != null)
			setPoints(path.getPoints());
		if(path.getRiskZones() != null)
			setRiskZones(path.getRiskZones());
	}
}