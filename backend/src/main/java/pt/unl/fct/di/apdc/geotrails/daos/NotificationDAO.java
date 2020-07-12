package pt.unl.fct.di.apdc.geotrails.daos;

import java.util.List;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.NotificationDTO;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.NOTIFICATION)
@AllArgsConstructor
public class NotificationDAO {
	
	@Id
	private Long id;
	
	private String owner;
	
	private Long eventTime;
	
	@Unindexed
	private List<String> params;
	
	@Unindexed
	private String target, targetName;
	
	@Unindexed
	private int type;
	
	protected NotificationDAO(NotificationDTO dto) {
		this.id = null;
		this.eventTime = dto.getEventTime();
		this.owner = dto.getOwner();
		this.type = dto.getType();
		this.target = dto.getTarget();
		this.params = dto.getParams();
		this.targetName = dto.getTargetName();
	}

	public static NotificationDAO newInstance(NotificationDTO dto) {
		return new NotificationDAO(dto);
	}
}