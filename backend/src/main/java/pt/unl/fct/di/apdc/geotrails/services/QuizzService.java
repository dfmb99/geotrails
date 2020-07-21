package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNAUTHORIZED;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.QUIZZ;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.RESULT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.retrieved;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.Future;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Unauthorized401Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.NotificationRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuestionRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuizzRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuizzResultRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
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

	@Autowired
	private NotificationRepository notifs;

	@Autowired
	private PathRepository paths;

	@Autowired
	private UserRepository users;

	@Transactional
	public Optional<Long> createQuizz(QuizzDAO game) {
		if (game.getGen() != null && game.getGen().equals("random"))
			game = withQuestions(game);
		if (games.existsByOwnerAndName(game.getOwner(), game.getName()))
			throw new Conflict409Exception(alreadyExists(QUIZZ, "name", game.getName()));
		game = games.save(game);
		if (game.getPath() != null) {
			PathDAO p = paths.findById(game.getPath()).get();
			p.setQuizId(game.getId());
			paths.save(p);
		}
		log.info(created(QUIZZ, game.getId()));
		return of(game.getId());
	}

	public Optional<QuizzDAO> getQuizz(Long id) {
		Optional<QuizzDAO> game = games.findById(id);
		if (!game.isPresent())
			throw new NotFound404Exception(notFound(QUIZZ, id));
		QuizzDAO g = game.get();
		if (g.getGen() != null && g.getGen().equals("diff"))
			g = withQuestions(g);
		log.info(got(QUIZZ, id));
		return of(g);
	}

	@Transactional
	public Optional<Void> deleteQuizz(Long id) {
		Optional<QuizzDAO> game = getQuizz(id);
		games.delete(game.get());
		log.info(deleted(QUIZZ, id));
		return empty();
	}

	@Transactional
	public Optional<Void> addResult(QuizzResultsDAO result) {
		QuizzDAO q = getQuizz(result.getQuizz()).get();
		UserDAO u = users.findById(result.getOwner()).orElseThrow(() -> new FailedDependency424Exception(UNAUTHORIZED));
		if (u.getPreferences()[1]) {
			Optional<NotificationDAO> notification = notifs.findByOwnerAndType(result.getOwner(), 1);
			NotificationDAO notif;
			if (!notification.isPresent())
				notif = new NotificationDAO(null, q.getOwner(), null, new ArrayList<String>(), q.getName(), null, 1);
			else
				notif = notification.get();
			notif.setEventTime(System.currentTimeMillis());
			notif.getParams().add(0, result.getOwner());
			notifs.save(notif);
		}
		results.save(result);
		log.info(created(RESULT, result.getId()));
		return empty();
	}

	public Optional<QuizzResultsDAO> getResult(Long id) {
		Optional<QuizzResultsDAO> res = results.findById(id);
		if (!res.isPresent())
			throw new NotFound404Exception(notFound(RESULT, id));
		log.info(got(RESULT, id));
		return res;
	}

	@Transactional
	public Optional<Void> rmvResult(Long id) {
		QuizzResultsDAO g = getResult(id).get();
		results.delete(g);
		log.info(deleted(RESULT, id));
		return empty();
	}

	@Async
	public Future<String> pdfReport(Long id, String username, boolean detailed, boolean frontPage,
			HttpServletRequest request) {
		String lang = request.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		QuizzDAO quizz = getQuizz(id).get();
		if (!username.equals(quizz.getOwner()))
			throw new Unauthorized401Exception(UNAUTHORIZED);
		return new AsyncResult<>(detailed ? Utils.detailedPdfResult(frontPage, results.findByQuizz(id), lang)
				: Utils.simplePdfResult(frontPage, results.findByQuizz(id), lang));
	}

	public Future<String> excelReport(Long id, String username, HttpServletRequest request) {
		String lang = request.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		QuizzDAO quizz = getQuizz(id).get();
		if (!username.equals(quizz.getOwner()))
			throw new Unauthorized401Exception(UNAUTHORIZED);
		return new AsyncResult<>(Utils.excelReport(results.findByQuizz(id), lang));
	}

	@Async
	public Future<Page<QuizzDAO>> findQuizzes(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.gamesPage(page, by, size, order, orderDir);
		Page<QuizzDAO> quizzes = null;
		switch (by) {
		case "id":
			quizzes = games.findAll(pageable);
			break;
		case "owner":
			quizzes = games.findByOwner(value, pageable);
			break;
		case "name":
			quizzes = games.findByName(value, pageable);
			break;
		}
		log.info(retrieved(QUIZZ, quizzes.getTotalElements()));
		return quizzes == null ? null : new AsyncResult<Page<QuizzDAO>>(quizzes);
	}

	@Async
	public Future<Page<QuizzResultsDAO>> findResults(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.resultsPage(page, by, size, order, orderDir);
		Page<QuizzResultsDAO> res = null;
		switch (by) {
		case "id":
			res = results.findAll(pageable);
			break;
		case "owner":
			res = results.findByOwner(value, pageable);
			break;
		case "quizz":
			res = results.findByQuizz(Long.parseLong(value), pageable);
			break;
		}
		log.info(retrieved(RESULT, res.getTotalElements()));
		return res == null ? null : new AsyncResult<Page<QuizzResultsDAO>>(res);
	}

	private QuizzDAO withQuestions(QuizzDAO game) {
		int number = (int) Math.ceil(game.getNumQuestion() / 4.0);
		List<Long> q1 = getRandoms(0, 0 + questions.countByDiff(1) - 1, number);
		List<Long> q2 = getRandoms(500000000, 500000000 + questions.countByDiff(2) - 1, number);
		List<Long> q3 = getRandoms(1000000000, 1000000000 + questions.countByDiff(3) - 1, number);
		List<Long> q4 = getRandoms(1500000000, 1500000000 + questions.countByDiff(4) - 1, number);
		int size = q1.size() + q2.size() + q3.size() + q4.size();
		for (int i = 0; size > game.getNumQuestion(); size--, i++)
			if (i == 0)
				q4.remove(0);
			else if (i == 1)
				q3.remove(0);
			else if (i == 2)
				q2.remove(0);
			else
				q1.remove(0);
		List<Long> all = new LinkedList<>();
		q1.forEach(q -> all.add(questions.findByRandom(q).get().getId()));
		q2.forEach(q -> all.add(questions.findByRandom(q).get().getId()));
		q3.forEach(q -> all.add(questions.findByRandom(q).get().getId()));
		q4.forEach(q -> all.add(questions.findByRandom(q).get().getId()));
		game.setQuestions(all);
		return game;
	}

	private static List<Long> getRandoms(int floor, int ceil, int quantity) {
		List<Long> list = new ArrayList<>(quantity);
		Random r = new Random();
		for (int i = 0; i < quantity; i++) {
			long j = r.nextInt((ceil - floor) + 1) + floor;
			if (!list.contains((long) j))
				list.add((long) j);
		}
		return list;
	}
}