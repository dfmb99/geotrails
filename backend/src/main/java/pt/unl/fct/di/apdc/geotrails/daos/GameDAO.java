package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;

import java.util.Set;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;

import com.google.appengine.tools.cloudstorage.BadRangeException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Entity(name = "game")
public class GameDAO implements DAO {

	private static final long serialVersionUID = 7563728976015719982L;

	@Id
	private Long id;

	private String name;

	@Unindexed
	private String owner;

	@Unindexed
	private Set<Long> questions1, questions2, questions3, questions4;

	@Unindexed
	private Set<String> users;
	
	

	@Override
	public void validOrThrow() {
		if (name == null || questions1 == null || questions1.size() < 4 || questions2 == null || questions2.size() < 4
				|| questions3 == null || questions3.size() < 4 || questions4 == null || questions4.size() < 4)
			throw new BadRangeException(BAD_REQUEST);
	}
}