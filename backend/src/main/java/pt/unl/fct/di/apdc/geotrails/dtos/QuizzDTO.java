package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;

@Getter
@Setter
@NoArgsConstructor
public class QuizzDTO {

	private Long id;

	private String name, gen, owner;

	private List<Long> questions1, questions2, questions3, questions4;

	private Set<String> users;
	
	protected QuizzDTO(QuizzDAO game) {
		this.id = game.getId();
		this.name = game.getName();
		this.gen = game.getGen();
		this.owner = game.getOwner();
		this.questions1 = game.getQuestions1();
		this.questions2 = game.getQuestions2();
		this.questions3 = game.getQuestions3();
		this.questions4 = game.getQuestions4();
		this.users = game.getUsers();
	}
	
	public static QuizzDTO newInstance(QuizzDAO dao) {
		return new QuizzDTO(dao);
	}
}