package pt.unl.fct.di.apdc.geotrails.daos;

import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.SentimentAnalysisDTO;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.types.BadSentiment;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = Constants.Sterotype.SENTIMENT)
public class SentimentAnalysisDAO {

	@Id
	private Long id;
	
	private String owner;
	
	@Unindexed
	private String cause, decision;
	
	@Unindexed
	private Boolean warningOrBan;
	
	@Unindexed
	private List<BadSentiment> occurrences;
	
	protected SentimentAnalysisDAO(SentimentAnalysisDTO dto) {
		this.id = null;
		this.owner = dto.getOwner();
		this.occurrences = dto.getOccurrences();
		this.cause = null;
		this.decision = null;
		this.warningOrBan = null;
	}
	
	public static SentimentAnalysisDAO newInstance(SentimentAnalysisDTO dto) {
		return new SentimentAnalysisDAO(dto);
	}
}