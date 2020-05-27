package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.BAD_REQUEST;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.QUESTION;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.RESULT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.GAME;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.Future;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.GameDAO;
import pt.unl.fct.di.apdc.geotrails.daos.GameResultDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuestionDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuestionDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.BadRequestException;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.GameRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.GameResultRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuestionRepository;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class GameService {

	@Autowired
	private QuestionRepository questions;

	@Autowired
	private GameRepository games;
	
	@Autowired
	private GameResultRepository results;

	@Transactional
	public Optional<Void> addQuestion(QuestionDTO question) {
		QuestionDAO dao = QuestionDAO.newInstance(question, allocateRandom(question.getDiff()));
		questions.save(dao);
		log.info(created(QUESTION, question.getQuestion()));
		return empty();
	}

	public Optional<QuestionDAO> getQuestion(Long id) {
		Optional<QuestionDAO> q = questions.findById(id);
		if (!q.isPresent())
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

	@Transactional
	public Optional<Void> createGame(GameDAO game) {
		if (game.getGen().equals("random"))
			game = withQuestions(game);
		games.save(game);
		log.info(created(GAME, game.getId()));
		return empty();
	}

	public Optional<GameDAO> getGame(Long id) {
		Optional<GameDAO> game = games.findById(id);
		GameDAO g = game.get();
		if(g.getGen().equals("diff"))
			g = withQuestions(g);
		if (!game.isPresent())
			throw new NotFoundException(notFound(GAME, id));
		log.info(got(GAME, id));
		return of(g);
	}

	@Transactional
	public Optional<Void> deleteGame(Long id) {
		Optional<GameDAO> game = getGame(id);
		games.delete(game.get());
		log.info(deleted(GAME, id));
		return empty();
	}

	
	@Transactional
	public Optional<Void> addResult(GameResultDAO result) {
		if(results.existsByOwnerAndGame(result.getOwner(), result.getGame())) 
			throw new ConflictException(alreadyExists(RESULT, "game + owner", result.getGame()));
		results.save(result);
		log.info(created(RESULT, result.getId()));
		return empty();
	}
	
	
	
	
	
	@Async
	public Future<Page<QuestionDAO>> findQuestions(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.questionPage(page, by, size, order);
		switch (by) {
		case "id":
			return new AsyncResult<Page<QuestionDAO>>(questions.findAll(pageable));
		case "diff":
			return new AsyncResult<Page<QuestionDAO>>(questions.findByDiff(Integer.parseInt(value), pageable));
		case "random":
			return new AsyncResult<Page<QuestionDAO>>(questions.findByRandom(Integer.parseInt(value), pageable));
		}
		return null;
	}
	
	@Async
	public Future<Page<GameDAO>> findGames(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.gamesPage(page, by, size, order);
		switch(by) {
		case "id": 
			return new AsyncResult<Page<GameDAO>>(games.findAll(pageable));
		case "owner":
			return new AsyncResult<Page<GameDAO>>(games.findByOwner(value, pageable));
		case "name":
			return new AsyncResult<Page<GameDAO>>(games.findByName(value, pageable));
		}
		return null;
	}

	private GameDAO withQuestions(GameDAO game) {
		int number = (int) Math.ceil(game.getQuestions() / 4.0);
		List<Long> q1 = getRandoms(questions.countByDiff(1), 0, number);
		List<Long> q2 = getRandoms(questions.countByDiff(2) + 500000000, 1000000000, number);
		List<Long> q3 = getRandoms(questions.countByDiff(2) + 1000000000, 1500000000, number);
		List<Long> q4 = getRandoms(questions.countByDiff(2) + 1500000000, 2000000000, number);
		int size = q1.size() + q2.size() + q3.size() + q4.size();
		for (int i = 0; size > game.getQuestions(); size--, i++)
			if (i == 0)
				q4.remove(0);
			else if (i == 1)
				q3.remove(0);
			else if (i == 2)
				q2.remove(0);
			else
				q1.remove(0);
		game.setQuestions1(q1);
		game.setQuestions2(q2);
		game.setQuestions3(q3);
		game.setQuestions4(q4);
		return game;
	}

	private static List<Long> getRandoms(int ceil, int floor, int quantity) {
		List<Long> list = new ArrayList<>(quantity);
		for (int i = 0; i < quantity; i++)
			list.add((long) getRandom(ceil, floor));
		return list;
	}

	private static int getRandom(int ceil, int floor) {
		return new Random().nextInt((ceil - floor) + 1) + floor;
	}

	/**
	 * 0 - 500 000 000 
	 * 500 000 000 - 1 000 000 000 
	 * 1 000 000 000 - 1 500 000 000
	 * 1 500 000 000 - 2 000 000 000
	 */
	private int allocateRandom(int diff) {
		switch (diff) {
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