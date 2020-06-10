package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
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
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.exceptions.UnauthorizedException;
import pt.unl.fct.di.apdc.geotrails.repositories.QuizzRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuizzResultRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuestionRepository;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class QuizzService {

	@Autowired
	private QuestionRepository questions;

	@Autowired
	private QuizzRepository games;

	@Autowired
	private QuizzResultRepository results;

	@Transactional
	public Optional<Void> createQuizz(QuizzDAO game) {
		if (game.getGen().equals("random"))
			game = withQuestions(game);
		if (games.existsByOwnerAndName(game.getOwner(), game.getName()))
			throw new ConflictException(alreadyExists(GAME, "ID", game.getId()));
		games.save(game);
		log.info(created(GAME, game.getId()));
		return empty();
	}

	public Optional<QuizzDAO> getQuizz(Long id) {
		Optional<QuizzDAO> game = games.findById(id);
		QuizzDAO g = game.get();
		if (g.getGen().equals("diff"))
			g = withQuestions(g);
		if (!game.isPresent())
			throw new NotFoundException(notFound(GAME, id));
		log.info(got(GAME, id));
		return of(g);
	}

	@Transactional
	public Optional<Void> deleteQuizz(Long id) {
		Optional<QuizzDAO> game = getQuizz(id);
		games.delete(game.get());
		log.info(deleted(GAME, id));
		return empty();
	}

	@Transactional
	public Optional<Void> addResult(QuizzResultsDAO result) {
		results.save(result);
		log.info(created(RESULT, result.getId()));
		return empty();
	}

	public Optional<QuizzResultsDAO> getResult(Long id) {
		Optional<QuizzResultsDAO> res = results.findById(id);
		if (!res.isPresent())
			throw new NotFoundException(notFound(RESULT, id));
		return res;
	}

	@Transactional
	public Optional<Void> rmvResult(Long id) {
		QuizzResultsDAO g = getResult(id).get();
		results.delete(g);
		return empty();
	}

	@Async
	public Future<byte[]> pdfReport(Long id, String username, boolean detailed, boolean frontPage) {
		QuizzDAO quizz = getQuizz(id).get();
		if (!username.equals(quizz.getOwner()))
			throw new UnauthorizedException("");
		return new AsyncResult<>(detailed ? Utils.detailedPdfResult(frontPage, results.findByQuizz(id))
				: Utils.simplePdfResult(frontPage, quizz.getQuestions(), results.findByQuizz(id)));
	}
	
	public Future<byte[]> excelReport(Long id, String username) {
		QuizzDAO quizz = getQuizz(id).get();
		if (!username.equals(quizz.getOwner()))
			throw new UnauthorizedException("");
		return new AsyncResult<byte[]>(Utils.excelReport(quizz, results.findByQuizz(id)));
	}

	@Async
	public Future<Page<QuizzDAO>> findQuizzes(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.gamesPage(page, by, size, order, orderDir);
		switch (by) {
		case "id":
			return new AsyncResult<Page<QuizzDAO>>(games.findAll(pageable));
		case "owner":
			return new AsyncResult<Page<QuizzDAO>>(games.findByOwner(value, pageable));
		case "name":
			return new AsyncResult<Page<QuizzDAO>>(games.findByName(value, pageable));
		}
		return null;
	}

	@Async
	public Future<Page<QuizzResultsDAO>> findResults(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.resultsPage(page, by, size, order, orderDir);
		switch (by) {
		case "id":
			return new AsyncResult<Page<QuizzResultsDAO>>(results.findAll(pageable));
		case "owner":
			return new AsyncResult<Page<QuizzResultsDAO>>(results.findByOwner(value, pageable));
		case "quizz":
			return new AsyncResult<Page<QuizzResultsDAO>>(results.findByQuizz(Long.parseLong(value), pageable));
		}
		return null;
	}

	private QuizzDAO withQuestions(QuizzDAO game) {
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
		Random r = new Random();
		for (int i = 0; i < quantity; i++) {
			long j = r.nextInt((ceil - floor) + 1) + floor;
			if (list.contains((long) j))
				list.add((long) j);
		}
		return list;
	}
}