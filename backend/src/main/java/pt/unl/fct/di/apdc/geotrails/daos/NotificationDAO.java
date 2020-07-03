package pt.unl.fct.di.apdc.geotrails.daos;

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
	
	private long eventTime;
	
	@Unindexed
	private int type;
	
	protected NotificationDAO(NotificationDTO dto) {
		this.id = null;
		this.eventTime = dto.getEventTime();
		this.owner = dto.getOwner();
		this.type = dto.getType();
	}

	public static NotificationDAO newInstance(NotificationDTO dto) {
		return new NotificationDAO(dto);
	}
}