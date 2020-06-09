package pt.unl.fct.di.apdc.geotrails.daos;

import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzResultsDTO;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.types.Result;

@Setter
@Getter
@Entity(name = Constants.Sterotype.RESULTS)
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizzResultsDAO {

	@Id
	private Long id;
	
	private String owner;
	
	@Unindexed
	private List<String> access;
	
	private Long quizz;
	
	@Unindexed
	private List<Result> results;
	
	@Unindexed
	private List<Long> questions;
	
	protected QuizzResultsDAO(QuizzResultsDTO dto) {
		this.id = null;
		this.owner = dto.getOwner();
		this.quizz = dto.getQuizz();
		this.access = dto.getAccess();
		this.results = dto.getResults();
		this.questions = dto.getQuestions();
	}
	
	public static QuizzResultsDAO newInstance(QuizzResultsDTO dto) {
		return new QuizzResultsDAO(dto);
	}
}