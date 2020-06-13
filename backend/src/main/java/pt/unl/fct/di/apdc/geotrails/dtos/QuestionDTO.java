package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;

@NoArgsConstructor
@Getter
@AllArgsConstructor
public class QuestionDTO {
	
	@Setter
	private Long id;
	private int diff, right;
	private String question;
	private List<String> answers;
	
	protected QuestionDTO(QuestionDAO dao) {
		this.id = dao.getId();
		this.right = dao.getRight();
		this.diff = dao.getDiff();
		this.question = dao.getQuestion();
		this.answers = dao.getAnswers();
	}
	
	public static QuestionDTO newInstance(QuestionDAO dao) {
		return new QuestionDTO(dao);
	}
}