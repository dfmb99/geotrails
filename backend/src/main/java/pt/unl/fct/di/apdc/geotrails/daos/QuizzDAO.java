package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import java.util.List;
import java.util.Set;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Setter
@Getter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.GAME)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizzDAO implements DAO {

	private static final long serialVersionUID = 7563728976015719982L;

	@Id
	private Long id;

	private String owner, name;

	@Unindexed
	private Integer questions;
	
	@Unindexed
	private String gen;

	@Unindexed
	private List<Long> questions1, questions2, questions3, questions4;

	@Unindexed
	private Set<String> users;

	protected QuizzDAO(QuizzDTO dto) {
		this.id = dto.getId();
		this.name = dto.getName();
		this.owner = dto.getOwner();
		this.gen = dto.getGen();
		this.questions1 = dto.getQuestions1();
		this.questions2 = dto.getQuestions2();
		this.questions3 = dto.getQuestions3();
		this.questions4 = dto.getQuestions4();
		this.users = dto.getUsers();
		this.questions = 0;
	}
	
	public static QuizzDAO newInstance(QuizzDTO dto) {
		QuizzDAO dao = new QuizzDAO(dto);
		if(dao.questions1 == null)
			dao.questions += dao.questions1.size();
		if(dao.questions2 == null)
			dao.questions += dao.questions2.size();
		if(dao.questions3 == null)
			dao.questions += dao.questions3.size();
		if(dao.questions4 == null)
			dao.questions += dao.questions4.size();
		dao.validOrThrow();
		return dao;
	}

	@Override
	public void validOrThrow() {
		if (name == null || (!gen.equals("send")
				&& (questions1 == null || questions1.size() < 4 || questions2 == null || questions2.size() < 4
						|| questions3 == null || questions3.size() < 4 || questions4 == null || questions4.size() < 4)))
			throw new BadRequestException(BAD_REQUEST);
	}
}