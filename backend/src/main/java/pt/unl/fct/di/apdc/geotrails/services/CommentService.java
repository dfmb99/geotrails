package pt.unl.fct.di.apdc.geotrails.services;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.*;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.*;
import static java.util.Optional.empty;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.CommentRepository;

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
		if(comment.isPresent()) {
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
}