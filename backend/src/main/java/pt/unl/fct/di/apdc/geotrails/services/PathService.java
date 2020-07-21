package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.missing;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.COMMENT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.PATH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.RATING;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.retrieved;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.modified;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Future;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.google.cloud.language.v1.Sentiment;
import com.google.common.collect.Lists;
import ch.hsr.geohash.WGS84Point;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.configuration.BeanUtils;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathFollowerDAO;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.CommentRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.NotificationRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathFollowRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.RatingRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.SentimentAnalysisRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.types.BadSentiment;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Slf4j
@Service
public class PathService {

	@Autowired
	private PathRepository paths;

	@Autowired
	private CommentRepository comments;

	@Autowired
	private UserRepository users;

	@Autowired
	private RatingRepository ratings;

	@Autowired
	private PathFollowRepository follow;

	@Autowired
	private NotificationRepository notifs;

	@Autowired
	private SentimentAnalysisRepository sentiments;

	// PATHS

	@Transactional
	public Optional<PathDAO> addPath(PathDAO path) {
		if (paths.existsByTitleAndOwner(path.getTitle(), path.getOwner()))
			throw new Conflict409Exception(
					alreadyExists(PATH, "title and owner", path.getTitle() + " " + path.getOwner()));
		getUser(path.getOwner());
		paths.save(path);
		log.info(created(PATH, path.getTitle()));
		sentiment(path.getOwner(), PATH, path.getTitle());
		if (path.getTopics() != null)
			path.getTopics().forEach(t -> sentiment(path.getOwner(), t));
		if (path.getPoints() != null)
			path.getPoints().forEach(m -> sentiment(path.getOwner(), m.getTitle(), m.getText()));
		if (path.getRiskZones() != null)
			path.getRiskZones().forEach(r -> sentiment(path.getOwner(), r.getTitle(), r.getText()));
		return of(path);
	}

	@Transactional
	public Optional<Void> setPathPics(Long id, MultipartFile[] files) {
		PathDAO path = doGet(id);
		Set<String> urls = path.getPhotos();
		if (path.getPhotos() == null)
			urls = new HashSet<>(files.length);
		for (MultipartFile file : files)
			urls.add(CloudStorage.uploadPublic(id + UUID.randomUUID().toString(), CloudStorageFolder.PATH_PICS,
					Long.toString(id), file));
		path.setPhotos(urls);
		paths.save(path);
		return empty();
	}

	@Transactional
	public Optional<Void> setPathPicsRaw(Long id, byte[] file) {
		PathDAO path = doGet(id);
		Set<String> urls = path.getPhotos();
		if (path.getPhotos() == null)
			urls = new HashSet<>();
		urls.add(CloudStorage.uploadPublic(id + UUID.randomUUID().toString(), CloudStorageFolder.PATH_PICS,
				Long.toString(id), file));
		path.setPhotos(urls);
		paths.save(path);
		return empty();
	}

	public PathDAO getPath(Long id, String username) {
		PathDAO p = doGet(id);
		List<PathFollowerDAO> followed = follow.findByUsername(username);
		for (PathFollowerDAO f : followed)
			if (f.getPath().equals(p.getId()))
				p.setFavourite(true);
		log.info(got(PATH, id));
		return p;
	}

	@Cacheable("pathOfTheDay")
	public PathDAO getPathOfTheDay() {
		PathDAO p = paths.findByIsOfTheDay(true).get();
		log.info(got(PATH, p.getId()));
		return p;
	}

	@Transactional
	public Optional<PathDAO> editPath(PathDTO path) {
		PathDAO p = doGet(path.getId());
		p.merge(path);
		sentiment(path.getOwner(), PATH, path.getTitle());
		if (path.getTopics() != null)
			path.getTopics().forEach(t -> sentiment(path.getOwner(), t));
		if (path.getPoints() != null)
			path.getPoints().forEach(m -> sentiment(path.getOwner(), m.getTitle(), m.getText()));
		if (path.getRiskZones() != null)
			path.getRiskZones().forEach(r -> sentiment(path.getOwner(), r.getTitle(), r.getText()));
		paths.save(p);
		return of(p);
	}

	@Transactional
	public Optional<Void> deletePath(Long id) {
		PathDAO path = doGet(id);
		if (path.getIsOfTheDay())
			BeanUtils.getBean(CronService.class).dailyPath();
		try {
			paths.delete(path);
			follow.deleteByPath(id);
			comments.deleteAllByPath(id);
		} catch (EmptyResultDataAccessException e) {}
		log.info(deleted(PATH, id));
		return empty();
	}

	// PATH COMMENTS

	@Transactional
	public Optional<CommentDAO> addComment(CommentDAO comment) {
		PathDAO p = doGet(comment.getPath());
		UserDAO u = getUser(comment.getOwner());
		if (u.getPreferences()[2]) {
			Optional<NotificationDAO> notification = notifs.findByOwnerAndType(u.getUsername(), 2);
			NotificationDAO notif;
			if (!notification.isPresent())
				notif = new NotificationDAO(null, p.getOwner(), System.currentTimeMillis(), new ArrayList<>(),
						Long.toString(p.getId()), p.getTitle(), 2);
			else
				notif = notification.get();
			if (!p.getOwner().equals(comment.getOwner())) {
				notif.setEventTime(System.currentTimeMillis());
				notif.getParams().add(0, comment.getOwner());
			}
			if (notif.getParams().size() != 0)
				notifs.save(notif);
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

	// PATH RATINGS

	@Transactional
	public Optional<Void> addRating(RatingDAO rating) {
		existsById(rating.getPath());
		UserDAO user = getUser(rating.getOwner());
		PathDAO path = doGet(rating.getPath());
		if (rating.getRating() == -1) {
			path.getFollowers().add(user.getUsername());
			paths.save(path);
			log.info(modified(PATH, path.getId()));
			return empty();
		}
		int count = ratings.countByPath(rating.getPath());
		Optional<RatingDAO> prev = ratings.findByOwnerAndPath(rating.getOwner(), rating.getPath());
		if (!prev.isPresent()) {
			if (path.getRating() == null)
				path.setRating((double) rating.getRating());
			else
				path.setRating(((path.getRating() * count) + rating.getRating()) / (count + 1));
			ratings.save(rating);
			log.info(created(RATING, rating.getId()));
		} else {
			RatingDAO rat = prev.get();
			double removed = (path.getRating() * count) - rat.getRating();
			double New = (removed + rating.getRating()) / count;
			rat.setRating(rating.getRating());
			path.setRating(New);
			ratings.save(rat);
			log.info(modified(RATING, rat.getId()));
		}
		path.getFollowers().add(user.getUsername());
		paths.save(path);
		return empty();
	}

	@Transactional
	public Optional<Void> deleteRating(Long id) {
		Optional<RatingDAO> rating = ratings.findById(id);
		if (!rating.isPresent())
			throw new NotFound404Exception(notFound(RATING, id));
		RatingDAO rat = rating.get();
		PathDAO path = doGet(rat.getPath());
		int count = ratings.countByPath(rat.getPath());
		path.setRating((path.getRating() * count - rat.getRating()) / count - 1);
		paths.save(path);
		ratings.delete(rating.get());
		log.info(deleted(RATING, id));
		return empty();
	}

	// BULK

	@Async
	public Future<Page<UserDAO>> followers(Long path, Integer page, Integer size) {
		Page<PathFollowerDAO> pa = follow.findByPath(path, Utils.followsPage(page, "path", size, "username", "ASC"));
		List<UserDAO> users = new ArrayList<>(pa.getNumberOfElements());
		pa.forEach(p -> users.add(this.users.findById(p.getUsername()).get()));
		log.info(retrieved(USER, users.size()));
		return new AsyncResult<Page<UserDAO>>(new PageImpl<>(users, pa.getPageable(), pa.getTotalElements()));
	}

	@Async
	public Future<Page<PathDAO>> findPaths(String by, String value, Integer page, Integer size, String order,
			String orderDir, String username) {
		Pageable pageable = Utils.pathsPage(by, page, size, order, orderDir);
		Page<PathDAO> p = null;
		switch (by) {
		case "id":
			p = withFavourites(paths.findAll(pageable), username);
			break;
		case "owner":
			p = withFavourites(paths.findByOwner(value, pageable), username);
			break;
		case "title":
			p = withFavourites(paths.findByTitle(value, pageable), username);
			break;
		case "diff":
			p = withFavourites(paths.findByDiff(Integer.parseInt(value), pageable), username);
			break;
		case "euclidean":
			p = withFavourites(paths.findByEuclidean(Double.parseDouble(value), pageable), username);
			break;
		}
		if (p != null)
			log.info(retrieved(PATH, p.getTotalElements()));
		return p == null ? null : new AsyncResult<Page<PathDAO>>(p);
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
		case "path":
			p = comments.findByPath(Long.parseLong(value), pageable);
			break;
		}
		p.getContent().forEach(c -> c.setProfilePic(getUser(c.getOwner()).getPhoto()));
		if (p != null)
			log.info(retrieved(PATH, p.getTotalElements()));
		return p == null ? null : new AsyncResult<Page<CommentDAO>>(p);
	}

	@Async
	public Future<Page<RatingDAO>> findRatings(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.ratingsPage(page, by, size, order, orderDir);
		Page<RatingDAO> p = null;
		switch (by) {
		case "id":
			p = ratings.findAll(pageable);
			break;
		case "owner":
			p = ratings.findByOwner(value, pageable);
			break;
		case "path":
			p = ratings.findByPath(Long.parseLong(value), pageable);
			break;
		}
		if (p != null)
			log.info(retrieved(USER, p.getTotalElements()));
		return p == null ? null : new AsyncResult<Page<RatingDAO>>(p);
	}

	@Async
	public Future<List<PathDAO>> findCloseby(Double latitude, Double longitude, int distance) {
		List<PathDAO> paths = Lists.newArrayList(this.paths.findAll());
		WGS84Point point = new WGS84Point(latitude, longitude);
		for (int i = 0; i < paths.size();) {
			if (!Utils.isClose(point, paths.get(i).getPoints(), distance))
				paths.remove(i);
			else
				i++;
		}
		log.info(retrieved(USER, paths.size()));
		return new AsyncResult<List<PathDAO>>(paths);
	}

	private Page<PathDAO> withFavourites(Page<PathDAO> page, String username) {
		List<PathDAO> paths = page.getContent();
		List<PathFollowerDAO> followers = follow.findByUsername(username);
		for (PathDAO path : paths) {
			for (PathFollowerDAO p : followers) {
				if (path.getId().equals(p.getPath()))
					path.setFavourite(true);
			}
		}
		return page;
	}

	// PATH COMMENTS

	private UserDAO getUser(String username) {
		Optional<UserDAO> user = users.findById(username);
		if (user.isPresent()) {
			log.info(got(USER, username));
			return user.get();
		} else
			throw new FailedDependency424Exception(notFound(USER, username));
	}

	private PathDAO doGet(Long id) {
		Optional<PathDAO> path = paths.findById(id);
		if (!path.isPresent())
			throw new FailedDependency424Exception(missing(PATH, id));
		return path.get();
	}

	private void existsById(Long path) {
		if (!paths.existsById(path))
			throw new FailedDependency424Exception(missing(PATH, path));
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