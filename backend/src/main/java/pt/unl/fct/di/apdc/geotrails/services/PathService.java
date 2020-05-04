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
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;

@Service
@Slf4j
public class PathService {

	@Autowired
	private PathRepository repository;
	
	@Autowired
	private UserService users;
	
	@Transactional
	public Optional<Void> addPath(PathDAO path) {
		if(repository.existsByTitleAndOwner(path.getTitle(), path.getOwner()))
			throw new ConflictException(alreadyExists(PATH, path.getTitle()));
		users.getUser(path.getOwner());
		repository.save(path);
		log.info(created(PATH, path.getTitle()));
		return empty();
	}
	
	public PathDAO getPath(Long id) {
		Optional<PathDAO> path = repository.findById(id);
		if(path.isPresent()) {
			log.info(got(PATH, id));
			return path.get();
		} else
			throw new NotFoundException(notFound(PATH, id));
	}
	
	@Transactional
	public Optional<Void> deletePath(Long id) {
		PathDAO path = getPath(id);
		repository.delete(path);
		log.info(deleted(PATH, id));
		return empty();
	}
}