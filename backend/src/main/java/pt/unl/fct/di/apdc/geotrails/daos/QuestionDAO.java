package pt.unl.fct.di.apdc.geotrails.daos;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;

import java.util.List;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;

import com.google.appengine.tools.cloudstorage.BadRangeException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.QuestionDTO;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = Constants.Sterotype.QUESTION)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionDAO implements DAO {
	
	private static final long serialVersionUID = -4843879860526294086L;

	@Id
	private Long id;
	
	private int diff, random, right;
	
	@Unindexed
	private String question;
	
	private Boolean verified;
	
	@Unindexed
	private List<String> answers;
	
	protected QuestionDAO(QuestionDTO dto, int random, boolean verified) {
		this.random = random;
		this.diff = dto.getDiff();
		this.right = dto.getRight();
		this.question = dto.getQuestion();
		this.answers = dto.getAnswers();
		this.verified = verified;
	}
	
	public static QuestionDAO newInstance(QuestionDTO dto, int random, boolean verified) {
		QuestionDAO dao = new QuestionDAO(dto, random, verified);
		dao.validOrThrow();
		return dao;
	}

	@Override
	public void validOrThrow() {
		if(question == null || answers == null || answers.size() < 2)
			throw new BadRangeException(BAD_REQUEST);
	}
}