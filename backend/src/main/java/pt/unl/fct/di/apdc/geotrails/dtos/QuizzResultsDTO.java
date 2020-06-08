package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;
import pt.unl.fct.di.apdc.geotrails.utils.types.Result;

@Getter
@Setter
@NoArgsConstructor
public class QuizzResultsDTO {

	private Long id, quizz;
	private String owner;
	private List<String> access;
	private List<Result> results;
	private List<Long> questions;
	
	protected QuizzResultsDTO(QuizzResultsDAO res) {
		this.id = res.getId();
		this.quizz = res.getQuizz();
		this.owner = res.getOwner();
		this.access = res.getAccess();
		this.results = res.getResults();
		this.questions = res.getQuestions();
	}
	
	public static QuizzResultsDTO newInstance(QuizzResultsDAO res) {
		return new QuizzResultsDTO(res);
	}
}