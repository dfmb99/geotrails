package pt.unl.fct.di.apdc.geotrails.daos;

import java.util.List;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.GroupDTO;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.GROUP)
public class GroupDAO {

	@Id
	private Long id;

	private String owner, name;
	
	@Unindexed
	private List<String> users;
	
	protected GroupDAO(GroupDTO dto) {
		this.id = null;
		this.owner = dto.getOwner();
		this.users = dto.getUsers();
	}
}