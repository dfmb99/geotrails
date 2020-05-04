package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.COMMENT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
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
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.CommentRepository;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class CommentService {

	@Autowired
	private CommentRepository repository;

	@Transactional
	public Optional<Void> addComment(CommentDAO comment) {
		repository.save(comment);
		log.info(created(COMMENT, comment.getId()));
		return empty();
	}

	public CommentDAO getComment(Long id) {
		Optional<CommentDAO> comment = repository.findById(id);
		if (comment.isPresent()) {
			log.info(got(COMMENT, id));
			return comment.get();
		} else
			throw new NotFoundException(notFound(COMMENT, id));
	}

	@Transactional
	public Optional<Void> deleteComment(Long id) {
		CommentDAO comment = getComment(id);
		repository.delete(comment);
		log.info(deleted(COMMENT, id));
		return empty();
	}

	@Async
	public Future<Page<CommentDAO>> find(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.commentsPage(by, page, size, order);
		switch (by) {
		case "id":
			return new AsyncResult<Page<CommentDAO>>(repository.findAll(pageable));
		case "owner":
			return new AsyncResult<Page<CommentDAO>>(repository.findByOwner(value, pageable));
		case "path":
			return new AsyncResult<Page<CommentDAO>>(repository.findByPath(Long.parseLong(value), pageable));
		case "instant":
			return new AsyncResult<Page<CommentDAO>>(repository.findByInstant(value, pageable));
		}
		return null;
	}
}