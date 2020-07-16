package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.CONFIRM;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.RESETPWD;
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
import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.Future;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.google.cloud.language.v1.Sentiment;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.Locked423Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.UpdateRequired426Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.CommentRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.GroupRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.NotificationRepository;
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
	private UserRepository users;
	
	@Autowired
	private NotificationRepository notifs;
	
	@Autowired
	private SentimentAnalysisRepository sentiments;
	
	@Transactional
	public Optional<Long> createGroup(GroupDAO group) {
		if(groups.existsByOwnerAndName(group.getOwner(), group.getName()))
			throw new Conflict409Exception(
					alreadyExists(GROUP, "owner and name", group.getOwner() + " " + group.getName()));
		groups.save(group);
		log.info(created(GROUP, group.getName()));
		return of(group.getId());
	}
	
	public GroupDAO getGroup(Long id) {
		Optional<GroupDAO> opt = groups.findById(id);
		if(!opt.isPresent())
			throw new NotFound404Exception(notFound(GROUP, id));
		log.info(got(GROUP, id));
		return opt.get();
	}
	
	@Transactional
	public Optional<Void> addUser(Long id, String user) {
		GroupDAO group = getGroup(id);
		getUser(user);
		group.getUsers().add(user);
		groups.save(group);
		return empty();
	}
	
	@Transactional
	public Optional<Void> removeUser(Long id, Long user) {
		GroupDAO group = getGroup(id);
		getUser(user);
		group.getUsers().remove(user);
		groups.save(group);
		return empty();
	}
	
	@Transactional
	public Optional<Void> addPath(Long id, Long path) {
		GroupDAO group = getGroup(id);
		getUser(user);
		group.getUsers().remove(user);
		groups.save(group);
		return empty();
	}
	
	@Transactional
	public Optional<Void> removePath() {
		
	}
	
	@Transactional
	public Optional<Void> addQuiz() {
		
	}
	
	@Transactional
	public Optional<Void> removeQuiz() {
		
	}
	
	@Transactional
	public Optional<Void> deleteGroup(Long id) {
		GroupDAO group = getGroup(id);
		groups.delete(group);
		log.info(deleted(GROUP, id));
		return empty();
	}
	
	@Transactional
	public Optional<CommentDAO> addComment(CommentDAO comment) {
		GroupDAO group = doGet(comment.getGroup());
		UserDAO u = getUser(comment.getOwner());
		Optional<NotificationDAO> notification = notifs.findByOwnerAndType(u.getUsername(), 3);
		NotificationDAO notif;
		if (!notification.isPresent())
			notif = new NotificationDAO(null, group.getOwner(), System.currentTimeMillis(), new ArrayList<>(),
					Long.toString(group.getId()), group.getName(), 3);
		else
			notif = notification.get();
		if (!group.getOwner().equals(comment.getOwner())) {
			notif.setEventTime(System.currentTimeMillis());
			notif.getParams().add(0, comment.getOwner());
		}
		if (notif.getParams().size() != 0)
			notifs.save(notif);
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
	
	@Async
	public Future<Page<CommentDAO>> findComments(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.commentsPage(by, page, size, order, orderDir);
		Page<CommentDAO> p = null;
		switch (by) {
		case "id":
			p = comments.findAll(pageable);
			break;
		case "group":
			p = comments.findByPath(Long.parseLong(value), pageable);
			break;
		}
		p.getContent().forEach(c -> c.setProfilePic(getUser(c.getOwner()).getPhoto()));
		log.info("" + p.getContent().size());
		return new AsyncResult<Page<CommentDAO>>(p);
	}
	
	@Async
	public Future<Page<GroupDAO>> find(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.groupsPage(page, by, size, order, orderDir);
		switch(by) {
		case "id": 
			return new AsyncResult<Page<GroupDAO>>(groups.findAll(pageable));
		case "owner":
			return new AsyncResult<Page<GroupDAO>>(groups.findByOwner(value, pageable));
		case "name":
			return new AsyncResult<Page<GroupDAO>>(groups.findByName(value, pageable));
		}
		return null;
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
			log.info("SENTIMENT SAVED");
		}
	}
}