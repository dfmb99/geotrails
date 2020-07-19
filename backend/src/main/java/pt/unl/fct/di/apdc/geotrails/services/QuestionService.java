package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.of;
import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.QUESTION;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.retrieved;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuestionDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequest400Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.QuestionRepository;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Slf4j
@Service
public class QuestionService {

	@Autowired
	private QuestionRepository repository;

	@Transactional
	public Optional<Void> addQuestion(QuestionDTO question, int role) {
		QuestionDAO dao = QuestionDAO.newInstance(question, allocateRandom(question.getDiff()), role > 2);
		repository.save(dao);
		log.info(created(QUESTION, question.getQuestion()));
		return empty();
	}
	
	@Transactional
	public Optional<List<Long>> addQuestions(List<QuestionDTO> dto) {
		List<QuestionDAO> daos = new LinkedList<>();
		dto.forEach(q -> daos.add(QuestionDAO.newInstance(q, allocateRandom(q.getDiff()), true)));
		Iterable<QuestionDAO> it = repository.saveAll(daos);
		List<Long> ids = new LinkedList<>();
		it.forEach(q -> ids.add(q.getId()));
		log.info(created(QUESTION, daos.size()));
		return of(ids);
	}

	public Optional<QuestionDAO> getQuestion(Long id) {
		Optional<QuestionDAO> q = repository.findById(id);
		if (!q.isPresent())
			throw new NotFound404Exception(notFound(QUESTION, id));
		log.info(got(QUESTION, id));
		return q;
	}
	
	@Async
	public Future<List<QuestionDAO>> findAllById(Long[] ids) {
		List<QuestionDAO> ret = new LinkedList<>();
		for(Long id : ids)
			ret.add(getQuestion(id).get());
		log.info(retrieved(QUESTION, ret.size()));
		return new AsyncResult<List<QuestionDAO>>(ret);
	}

	@Transactional
	public Optional<Void> deleteQuestion(Long id) {
		Optional<QuestionDAO> q = getQuestion(id);
		repository.delete(q.get());
		log.info(deleted(QUESTION, id));
		return empty();
	}

	@Async
	public Future<Page<QuestionDAO>> findQuestions(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.questionPage(page, by, size, order, orderDir);
		Page<QuestionDAO> questions = null;
		switch (by) {
		case "id":
			questions = repository.findAll(pageable);
			break;
		case "diff":
			questions = repository.findByDiff(Integer.parseInt(value), pageable);
			break;
		case "random":
			questions = repository.findByRandom(Integer.parseInt(value), pageable);
			break;
		case "verified":
			questions = repository.findByVerified(pageable);
			break;
		}
		if(questions != null)
			log.info(retrieved(QUESTION, questions.getTotalElements()));
		return questions == null ? null : new AsyncResult<Page<QuestionDAO>>(questions);
	}

	/**
	 * 0 - 500 000 000 500 000 000 - 1 000 000 000 1 000 000 000 - 1 500 000 000 1
	 * 500 000 000 - 2 000 000 000
	 */
	private int allocateRandom(int diff) {
		switch (diff) {
		case 1:
			return repository.countByDiff(1);
		case 2:
			return repository.countByDiff(2) + 500000000;
		case 3:
			return repository.countByDiff(3) + 1000000000;
		case 4:
			return repository.countByDiff(4) + 1500000000;
		case 5:
			return repository.countByDiff(5) + 2000000000;
		}
		throw new BadRequest400Exception(BAD_REQUEST);
	}
}