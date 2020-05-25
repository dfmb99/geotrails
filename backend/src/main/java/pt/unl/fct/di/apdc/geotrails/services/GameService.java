package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.QUESTION;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuestionDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.GameRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuestionRepository;

@Service
@Slf4j
public class GameService {

	@Autowired
	private QuestionRepository questions;
	
	@Autowired
	private GameRepository games;
	
	@Transactional
	public Optional<Void> addQuestion(QuestionDTO question) {
		QuestionDAO dao = QuestionDAO.newInstance(question, allocateRandom(question.getDiff()));
		questions.save(dao);
		log.info(created(QUESTION, question.getQuestion()));
		return empty();
	}
	
	public Optional<QuestionDAO> getQuestion(Long id) {
		Optional<QuestionDAO> q = questions.findById(id);
		if(!q.isPresent())
			throw new NotFoundException(notFound(QUESTION, id));
		log.info(got(QUESTION, id));
		return q;
	}
	
	@Transactional
	public Optional<Void> delete(Long id) {
		Optional<QuestionDAO> q = getQuestion(id);
		questions.delete(q.get());
		log.info(deleted(QUESTION, id));
		return empty();
	}
	
	/**
	 * 0 - 500 000 000
	 * 500 000 000 - 1 000 000 000
	 * 1 000 000 000 - 1 500 000 000
	 * 1 500 000 000 - 2 000 000 000
	 */
	private int allocateRandom(int diff) {
		switch(diff) {
		case 1:
			return questions.countByDiff(1);
		case 2:
			return questions.countByDiff(2) + 500000000;
		case 3:
			return questions.countByDiff(3) + 1000000000;
		case 4:
			return questions.countByDiff(4) + 1500000000;
		}
		throw new BadRequestException(BAD_REQUEST);
	}
}
