package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;

@NoArgsConstructor
@Getter
public class QuestionDTO {
	
	@Setter
	private long id;
	private int diff;
	private String question;
	private List<String> answers;
	
	protected QuestionDTO(QuestionDAO dao) {
		this.id = dao.getId();
		this.diff = dao.getDiff();
		this.question = dao.getQuestion();
		this.answers = dao.getAnswers();
	}
	
	public static QuestionDTO newInstance(QuestionDAO dao) {
		return new QuestionDTO(dao);
	}
}