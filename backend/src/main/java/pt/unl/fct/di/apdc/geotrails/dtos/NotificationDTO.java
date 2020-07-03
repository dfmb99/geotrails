package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;

@Getter
@NoArgsConstructor
public class NotificationDTO {

	private Long id, eventTime;
	private int type;
	private String owner;
	
	protected NotificationDTO(NotificationDAO dao) {
		this.id = dao.getId();
		this.eventTime = dao.getEventTime();
		this.owner = dao.getOwner();
		this.type = dao.getType();
	}
	
	public static NotificationDTO newInstance(NotificationDAO dao) {
		return new NotificationDTO(dao);
	}
}
