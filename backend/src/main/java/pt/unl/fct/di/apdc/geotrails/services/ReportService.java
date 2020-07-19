package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.QUIZZ;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.REPORT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.modified;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.retrieved;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.NotificationDAO;
import pt.unl.fct.di.apdc.geotrails.daos.ReportDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.ReportDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.NotificationRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.ReportRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.Notifications;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;

@Slf4j
@Service
public class ReportService {

	@Autowired
	private ReportRepository repo;

	@Autowired
	private UserRepository users;

	@Autowired
	private NotificationRepository notifs;

	@Transactional
	public Optional<Long> createReport(ReportDAO report, HttpServletRequest req) {
		String lang = req.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		UserDAO user = getUser(report.getOwner());
		repo.save(report);
		Notifications.reportEmail(user.getEmail(), user.getUsername(), lang, report.getType(), report.getDescription());
		List<NotificationDAO> notifications = new LinkedList<>();
		users.findByRole(2).forEach(u -> {
			if (u.getPreferences()[3]) {
				Optional<NotificationDAO> notification = notifs.findByOwnerAndType(u.getUsername(), 3);
				NotificationDAO notif;
				if (!notification.isPresent())
					notif = new NotificationDAO(null, report.getOwner(), System.currentTimeMillis(), new ArrayList<>(),
							Long.toString(report.getId()), null, 3);
				else
					notif = notification.get();
				notif.getParams().add(u.getUsername());
				notif.setEventTime(System.currentTimeMillis());
				notifications.add(notif);
			}
		});
		if (notifications.size() != 0)
			notifs.saveAll(notifications);
		log.info(created(REPORT, report.getId()));
		return Optional.of(report.getId());
	}

	@Transactional
	public Optional<Void> addPhotos(Long id, MultipartFile[] pics) {
		ReportDAO report = getReport(id).get();
		List<String> urls = report.getScreenshots();
		if (urls == null)
			urls = new ArrayList<String>(pics.length);
		for (MultipartFile file : pics)
			urls.add(CloudStorage.uploadPublic(id + file.getOriginalFilename(), CloudStorageFolder.REPORT_PICS,
					Long.toString(id), file));
		report.setScreenshots(urls);
		repo.save(report);
		return empty();
	}

	public Optional<ReportDAO> getReport(Long id) {
		Optional<ReportDAO> report = repo.findById(id);
		if (!report.isPresent())
			throw new NotFound404Exception(notFound(REPORT, id));
		log.info(got(QUIZZ, id));
		return report;
	}

	@Transactional
	public Optional<Void> deleteReport(Long id) {
		ReportDAO report = getReport(id).get();
		repo.delete(report);
		log.info(deleted(REPORT, id));
		return empty();
	}

	@Transactional
	public Optional<Void> changeStatus(ReportDTO rep, HttpServletRequest req) {
		String lang = req.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		ReportDAO report = getReport(rep.getId()).get();
		report.setStatus(rep.getStatus());
		UserDAO user = getUser(report.getOwner());
		if (rep.getStatus() == 3 && report.getFeedback())
			Notifications.reportFeedbackEmail(user.getEmail(), user.getUsername(), lang, report.getStatus(),
					report.getDescription(), rep.getDescription());
		repo.save(report);
		log.info(modified(REPORT, rep.getId()));
		return empty();
	}

	@Async
	public Future<Page<ReportDAO>> find(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.reportsPage(page, by, size, order, orderDir);
		Page<ReportDAO> rep = null;
		switch (by) {
		case "id":
			rep = repo.findAll(pageable);
			break;
		case "owner":
			rep = repo.findByOwner(value, pageable);
			break;
		case "type":
			rep = repo.findByType(value, pageable);
			break;
		case "status":
			rep = repo.findByStatus(Integer.parseInt(value), pageable);
			break;
		}
		log.info(retrieved(REPORT, rep.getTotalElements()));
		return rep == null ? null : new AsyncResult<Page<ReportDAO>>(rep);
	}

	private UserDAO getUser(String username) {
		Optional<UserDAO> user = users.findById(username);
		if (user.isPresent()) {
			log.info(got(USER, username));
			return user.get();
		} else
			throw new FailedDependency424Exception(notFound(USER, username));
	}
}