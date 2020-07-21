package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.missing;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.COMMENT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.GROUP;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.PATH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.modified;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.retrieved;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.cloud.language.v1.Sentiment;
import com.google.common.collect.Lists;

import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Unauthorized401Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.CommentRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.GroupRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.NotificationRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.QuizzRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.SentimentAnalysisRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;
import pt.unl.fct.di.apdc.geotrails.utils.types.BadSentiment;

@Slf4j
@Service
public class GroupService {

	@Autowired
	private GroupRepository groups;

	@Autowired
	private CommentRepository comments;

	@Autowired
	private PathRepository paths;

	@Autowired
	private UserRepository users;

	@Autowired
	private NotificationRepository notifs;

	@Autowired
	private QuizzRepository quizzes;

	@Autowired
	private SentimentAnalysisRepository sentiments;

	@Transactional
	public Optional<Long> createGroup(GroupDAO group) {
		getUser(group.getOwner());
		if (groups.existsByOwnerAndName(group.getOwner(), group.getName()))
			throw new Conflict409Exception(
					alreadyExists(GROUP, "owner and name", group.getOwner() + " " + group.getName()));
		groups.save(group);
		log.info(created(GROUP, group.getName()));
		return of(group.getId());
	}

	public GroupDAO getGroup(Long id) {
		Optional<GroupDAO> opt = groups.findById(id);
		if (!opt.isPresent())
			throw new NotFound404Exception(notFound(GROUP, id));
		log.info(got(GROUP, id));
		return opt.get();
	}

	@Transactional
	public Optional<Void> deleteGroup(Long id) {
		GroupDAO group = getGroup(id);
		groups.delete(group);
		comments.deleteAllByGroup(id);
		log.info(deleted(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<CommentDAO> addComment(CommentDAO comment) {
		GroupDAO group = doGet(comment.getGroup());
		UserDAO u = getUser(comment.getOwner());
		if (u.getPreferences()[4]) {
			Optional<NotificationDAO> notification = notifs.findByOwnerAndType(u.getUsername(), 4);
			NotificationDAO notif;
			if (!notification.isPresent())
				notif = new NotificationDAO(null, group.getOwner(), System.currentTimeMillis(), new ArrayList<>(),
						Long.toString(group.getId()), group.getName(), 4);
			else
				notif = notification.get();
			if (!group.getOwner().equals(comment.getOwner())) {
				notif.setEventTime(System.currentTimeMillis());
				notif.getParams().add(0, comment.getOwner());
				notifs.save(notif);
			}
		}
		comments.save(comment);
		sentiment(comment.getOwner(), COMMENT, comment.getText());
		u.setPhoto(u.getPhone());
		log.info(created(COMMENT, comment.getId()));
		return of(comment);
	}

	public CommentDAO getComment(Long id) {
		Optional<CommentDAO> comment = comments.findById(id);
		if (comment.isPresent()) {
			log.info(got(COMMENT, id));
			CommentDAO c = comment.get();
			UserDAO u = getUser(c.getOwner());
			c.setProfilePic(u.getPhoto());
			return c;
		} else
			throw new NotFound404Exception(notFound(COMMENT, id));
	}

	@Transactional
	public Optional<Void> deleteComment(Long id) {
		CommentDAO comment = getComment(id);
		comments.delete(comment);
		log.info(deleted(COMMENT, id));
		return empty();
	}

	@Transactional
	public Optional<Void> addUser(Long id, String user) {
		GroupDAO group = getGroup(id);
		getUser(user);
		group.getUsers().add(user);
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<Void> removeUser(Long id, String user) {
		GroupDAO group = getGroup(id);
		getUser(user);
		group.getUsers().remove(user);
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<Void> addPath(Long id, Long path, String username) {
		GroupDAO group = getGroup(id);
		if (!group.getOwner().equals(username))
			throw new Unauthorized401Exception("");
		List<NotificationDAO> notifications = new LinkedList<>();
		group.getUsers().forEach(u -> {
			UserDAO user = users.findById(u).orElseThrow(() -> new FailedDependency424Exception(""));
			if (user.getPreferences()[5]) {
				Optional<NotificationDAO> notification = notifs.findByOwnerAndType(u, 5);
				NotificationDAO notif;
				if (!notification.isPresent())
					notif = new NotificationDAO(null, group.getOwner(), System.currentTimeMillis(), new ArrayList<>(),
							Long.toString(group.getId()), group.getName(), 5);
				else
					notif = notification.get();
				if (!group.getOwner().equals(u)) {
					notif.getParams().add(u);
					notif.setEventTime(System.currentTimeMillis());
					notifications.add(notif);
				}
			}
		});
		if (notifications.size() != 0)
			notifs.saveAll(notifications);
		if (group.getPaths() == null)
			group.setPaths(new HashMap<Long, String>());
		group.getPaths().put(path, existsPath(path));
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<Void> removePath(Long id, Long path, String username) {
		GroupDAO group = getGroup(id);
		if (!group.getOwner().equals(username))
			throw new Unauthorized401Exception("");
		existsPath(path);
		group.getPaths().remove(path);
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<Void> addQuiz(Long id, Long quiz, String username) {
		GroupDAO group = getGroup(id);
		if (!group.getOwner().equals(username))
			throw new Unauthorized401Exception("");
		List<NotificationDAO> notifications = new LinkedList<>();
		group.getUsers().forEach(u -> {
			UserDAO user = users.findById(u).orElseThrow(() -> new FailedDependency424Exception(""));
			if (user.getPreferences()[5]) {
				Optional<NotificationDAO> notification = notifs.findByOwnerAndType(u, 6);
				NotificationDAO notif;
				if (!notification.isPresent())
					notif = new NotificationDAO(null, group.getOwner(), System.currentTimeMillis(), new ArrayList<>(),
							Long.toString(group.getId()), group.getName(), 6);
				else
					notif = notification.get();
				if (!group.getOwner().equals(u)) {
					notif.getParams().add(u);
					notif.setEventTime(System.currentTimeMillis());
					notifications.add(notif);
				}
			}
		});
		if (notifications.size() != 0)
			notifs.saveAll(notifications);
		if (group.getQuizzes() == null)
			group.setQuizzes(new HashMap<Long, String>());
		group.getQuizzes().put(quiz, existsQuiz(quiz));
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<Void> removeQuiz(Long id, Long quiz, String username) {
		GroupDAO group = getGroup(id);
		if (!group.getOwner().equals(username))
			throw new Unauthorized401Exception("");
		existsQuiz(quiz);
		group.getQuizzes().remove(quiz);
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<Void> addTitle(Long id, String title) {
		GroupDAO group = getGroup(id);
		if (group.getTitles() == null)
			group.setTitles(new ArrayList<String>());
		group.getTitles().add(title);
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Transactional
	public Optional<Void> removeTitle(Long id, String title) {
		GroupDAO group = getGroup(id);
		group.getTitles().remove(title);
		groups.save(group);
		log.info(modified(GROUP, id));
		return empty();
	}

	@Async
	public Future<Page<CommentDAO>> findComments(Long group, String title, Integer page, Integer size, String order, String orderDir) {
		Page<CommentDAO> p = comments.findByGroupAndTitle(group, title, PageRequest.of(page, size, Sort.by(Direction.valueOf(orderDir), order)));
		p.getContent().forEach(c -> c.setProfilePic(getUser(c.getOwner()).getPhoto()));
		log.info(retrieved(GROUP, p.getNumberOfElements()));
		return new AsyncResult<Page<CommentDAO>>(p);
	}

	@Async
	public Future<List<GroupDAO>> find(String username) {
		List<GroupDAO> groups = Lists.newArrayList(this.groups.findAll());
		for (int i = 0; i < groups.size();) {
			GroupDAO g = groups.get(i);
			if (g.getUsers().contains(username))
				i++;
			else
				groups.remove(i);
		}
		log.info(retrieved(GROUP, groups.size()));
		return new AsyncResult<List<GroupDAO>>(groups);
	}

	private UserDAO getUser(String username) {
		Optional<UserDAO> user = users.findById(username);
		if (user.isPresent()) {
			log.info(got(USER, username));
			return user.get();
		} else
			throw new FailedDependency424Exception(notFound(USER, username));
	}

	private String existsPath(Long id) {
		return paths.findById(id).orElseThrow(() -> new FailedDependency424Exception("")).getTitle();
	}

	private String existsQuiz(Long id) {
		return quizzes.findById(id).orElseThrow(() -> new FailedDependency424Exception("")).getName();
	}

	private GroupDAO doGet(Long id) {
		Optional<GroupDAO> path = groups.findById(id);
		if (!path.isPresent())
			throw new FailedDependency424Exception(missing(PATH, id));
		return path.get();
	}

	private void sentiment(String owner, final String type, String... text) {
		Optional<SentimentAnalysisDAO> opt = sentiments.findByOwner(owner);
		SentimentAnalysisDAO sentiment = null;
		for (String s : text) {
			Sentiment sent = Utils.evaluate(s);
			if (sent != null && sent.getScore() < 0f) {
				sentiment = opt.isPresent() ? opt.get()
						: new SentimentAnalysisDAO(null, owner, null, null, null, new ArrayList<BadSentiment>());
				sentiment.getOccurrences()
						.add(new BadSentiment(System.currentTimeMillis(), s, type, (double) sent.getScore()));
			}
		}
		if (sentiment != null) {
			sentiments.save(sentiment);
		}
	}
}