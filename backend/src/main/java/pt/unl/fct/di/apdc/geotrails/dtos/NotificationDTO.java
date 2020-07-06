package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;

@Getter
@NoArgsConstructor
public class NotificationDTO {

	private Long id, eventTime;
	private int type;
	private String owner, target;
	private List<String> params;
	
	protected NotificationDTO(NotificationDAO dao) {
		this.id = dao.getId();
		this.eventTime = dao.getEventTime();
		this.owner = dao.getOwner();
		this.type = dao.getType();
		this.target = dao.getTarget();
		this.params = dao.getParams();
	}
	
	public static NotificationDTO newInstance(NotificationDAO dao) {
		return new NotificationDTO(dao);
	}
}
