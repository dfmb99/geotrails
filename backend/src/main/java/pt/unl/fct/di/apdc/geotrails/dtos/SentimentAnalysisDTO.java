package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;
import pt.unl.fct.di.apdc.geotrails.utils.types.BadSentiment;

@Getter
@Setter
@NoArgsConstructor
public class SentimentAnalysisDTO {

	private Long id;
	private String owner;
	private List<BadSentiment> occurrences;
	
	protected SentimentAnalysisDTO(SentimentAnalysisDAO dao) {
		this.id = dao.getId();
		this.owner = dao.getOwner();
		this.occurrences = dao.getOccurrences();
	}
	
	public static SentimentAnalysisDTO newInstance(SentimentAnalysisDAO dao) {
		return new SentimentAnalysisDTO(dao);
	}
}
