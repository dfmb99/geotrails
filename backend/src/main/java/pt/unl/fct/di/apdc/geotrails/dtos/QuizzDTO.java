package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;

@Getter
@Setter
@NoArgsConstructor
public class QuizzDTO {

	private Long id, path;
	private Integer total;
	private String name, gen, owner;

	private List<Long> questions;
	
	protected QuizzDTO(QuizzDAO game) {
		this.id = game.getId();
		this.name = game.getName();
		this.gen = game.getGen();
		this.total = game.getNumQuestion();
		this.owner = game.getOwner();
		this.questions = game.getQuestions();
		this.path = game.getPath();
	}
	
	public static QuizzDTO newInstance(QuizzDAO dao) {
		return new QuizzDTO(dao);
	}
}