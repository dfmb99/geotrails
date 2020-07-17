package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;

@Getter
@Setter
public class GroupDTO {

	private Long id;
	private String owner, name;
	private List<String> users, titles;
	private Map<Long, String> paths, quizzes;
	
	protected GroupDTO(GroupDAO dao) {
		this.id = dao.getId();
		this.name = dao.getName();
		this.owner = dao.getOwner();
		this.users = dao.getUsers();
		this.paths = dao.getPaths();
		this.titles = dao.getTitles();
		this.quizzes = dao.getQuizzes();
	}

	public static GroupDTO newInstance(GroupDAO group) {
		return new GroupDTO(group);
	}
}