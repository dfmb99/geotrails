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
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Setter
@Getter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.QUIZZ)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizzDAO implements DAO {

	private static final long serialVersionUID = 7563728976015719982L;

	@Id
	private Long id;
	
	private Long path;

	private String owner, name;

	@Unindexed
	private Integer numQuestion;
	
	@Unindexed
	private String gen;

	@Unindexed
	private List<Long> questions;

	protected QuizzDAO(QuizzDTO dto) {
		this.name = dto.getName();
		this.owner = dto.getOwner();
		this.gen = dto.getGen();
		this.questions = dto.getQuestions();
		this.path = dto.getPath();
		if(dto.getQuestions() != null && !dto.getQuestions().isEmpty())
			this.numQuestion = dto.getQuestions().size();
		else
			this.numQuestion = dto.getTotal();
	}
	
	public static QuizzDAO newInstance(QuizzDTO dto) {
		QuizzDAO dao = new QuizzDAO(dto);
		dao.validOrThrow();
		return dao;
	}

	@Override
	public void validOrThrow() {
		if (name == null || (gen == null && (questions == null || questions.size() == 0)))
			throw new BadRequest400Exception(BAD_REQUEST);
	}
}