package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.ReportDAO;

@Setter
@Getter
@NoArgsConstructor
public class ReportDTO {

	private Long id;
	private String owner, type, description;
	private Boolean feedback;
	private Integer status;
	private List<String> screenshots;
	private List<Long> related;
	
	protected ReportDTO(ReportDAO dao) {
		this.id = dao.getId();
		this.owner = dao.getOwner();
		this.type = dao.getType();
		this.description = dao.getDescription();
		this.feedback = dao.getFeedback();
		this.status = dao.getStatus();
		this.screenshots = dao.getScreenshots();
		this.related = dao.getRelated();
	}
	
	public static ReportDTO newInstance(ReportDAO dao) {
		return new ReportDTO(dao);
	}
}