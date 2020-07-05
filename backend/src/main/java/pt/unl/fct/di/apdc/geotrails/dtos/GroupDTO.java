package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.Getter;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;

@Getter
@Setter
public class GroupDTO {

	private Long id;

	private String owner;
	
	private List<String> users;
	
	protected GroupDTO(GroupDAO dao) {
		this.id = dao.getId();
		this.owner = dao.getOwner();
		this.users = dao.getUsers();
	}

	public static GroupDTO newInstance(GroupDAO group) {
		return new GroupDTO(group);
	}
}