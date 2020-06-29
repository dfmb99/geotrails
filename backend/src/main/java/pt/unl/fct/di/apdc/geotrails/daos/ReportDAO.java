package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;

import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.ReportDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Entity(name = Constants.Sterotype.REPORT)
public class ReportDAO implements DAO {

	private static final long serialVersionUID = 2633616573620694072L;

	@Id
	private Long id;
	
	private String owner, type;
	
	@Unindexed
	private String description;
	
	@Unindexed
	private Boolean feedback;
	
	@Unindexed
	private Integer status;
	
	@Unindexed
	private List<String> screenshots;

	@Unindexed
	private List<Long> related;
	
	protected ReportDAO(ReportDTO dto) {
		this.owner = dto.getOwner();
		this.type = dto.getType();
		this.description = dto.getDescription();
		this.feedback = dto.getFeedback();
		this.status = dto.getStatus();
		this.screenshots = dto.getScreenshots();
		this.related = dto.getRelated();
	}
	
	public static ReportDAO newInstance(ReportDTO dto) {
		ReportDAO rep = new ReportDAO(dto);
		rep.validOrThrow();
		return rep;
	}
	
	@Override
	public void validOrThrow() {
		if(owner == null || type == null || description == null)
			throw new BadRequest400Exception(BAD_REQUEST);
	}
}