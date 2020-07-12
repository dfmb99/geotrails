package pt.unl.fct.di.apdc.geotrails.services;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.CONFIRM;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.RESETPWD;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.GAME;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Locked423Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.UpdateRequired426Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.QuestionRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;

@Slf4j
@Service
public class GameService {

	@Autowired
	private QuestionRepository questions;
	
	@Autowired
	private UserRepository users;
	
	public Optional<List<Long>> getGame(int total) {
		log.info(got(GAME, "(no valid id)"));
		return Optional.of(withQuestions(total));
	}
	
	@Transactional
	public Optional<Integer> finishGame(String username, int total) {
		UserDAO user = getUser(username);
		if(user.getScore() == null)	
			user.setScore(total);
		else
			user.setScore(user.getScore() + total);
		users.save(user);
		return Optional.of(user.getScore());
	}
	
	private List<Long> withQuestions(int total) {
		int number = (int) Math.ceil(total / 4.0);
		List<Long> q1 = getRandoms(0, 0 + questions.countByDiff(1) - 1, number);
		List<Long> q2 = getRandoms(500000000, 500000000 + questions.countByDiff(2) - 1, number);
		List<Long> q3 = getRandoms(1000000000, 1000000000 + questions.countByDiff(3) - 1, number);
		List<Long> q4 = getRandoms(1500000000, 1500000000 + questions.countByDiff(4) - 1, number);
		int size = q1.size() + q2.size() + q3.size() + q4.size();
		for (int i = 0; size > total; size--, i++)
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
		return all;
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
	
	private UserDAO getUser(String username) {
		Optional<UserDAO> user = users.findById(username);
		if (user.isPresent()) {
			log.info(got(USER, username));
			UserDAO u = user.get();
			if (!u.getConfirmed())
				throw new Locked423Exception(CONFIRM);
			if (u.getBlocked())
				throw new UpdateRequired426Exception(RESETPWD);
			return u;
		} else
			throw new FailedDependency424Exception(notFound(USER, username));
	}
}