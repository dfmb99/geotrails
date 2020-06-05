package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import java.util.LinkedList;
import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;
import pt.unl.fct.di.apdc.geotrails.utils.types.Marker;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = Constants.Sterotype.PATH)
public class PathDAO implements DAO {

	private static final long serialVersionUID = -5130568959390110367L;

	@Id
	private Long id;

	private String owner, title;

	@Unindexed
	private String description;

	private Double euclidean, rating;

	private Integer diff;

	@Unindexed
	private List<String> topics, followers, photos;

	@Unindexed
	private List<Marker> points, riskZones;

	protected PathDAO(PathDTO path) {
		this.owner = path.getOwner();
		this.title = (path.getTitle());
		this.rating = path.getRating();
		this.description = (path.getDescription());
		this.euclidean = path.getEuclidean();
		this.diff = path.getDiff();
		this.topics = path.getTopics();
		this.points = path.getPoints();
		/*points.forEach((p) -> {
			Utils.evaluate(p.getText());
			Utils.evaluate(p.getTitle());
		});*/
		this.riskZones = path.getRiskZones();
		/*if(riskZones != null)
			riskZones.forEach((r) -> {
				Utils.evaluate(r.getText());
				Utils.evaluate(r.getTitle());
			});*/
		this.followers = new LinkedList<>();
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
			throw new BadRequestException(BAD_REQUEST);
	}
}