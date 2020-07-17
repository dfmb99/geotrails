package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.GroupDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.GROUP)
public class GroupDAO implements DAO {

	private static final long serialVersionUID = 781982998706329424L;

	@Id
	private Long id;

	private String owner, name;

	@Unindexed
	private List<String> users, titles;

	@Unindexed
	private Map<Long, String> paths, quizzes;

	protected GroupDAO(GroupDTO dto) {
		this.id = null;
		this.name = dto.getName();
		this.owner = dto.getOwner();
		this.users = dto.getUsers();
		this.paths = dto.getPaths();
		this.quizzes = dto.getQuizzes();
		this.titles = dto.getTitles();
	}

	public static GroupDAO newInstance(GroupDTO group) {
		return new GroupDAO(group);
	}

	@Override
	public void validOrThrow() {
		if (owner == null || name == null)
			throw new BadRequest400Exception(BAD_REQUEST);
	}
}