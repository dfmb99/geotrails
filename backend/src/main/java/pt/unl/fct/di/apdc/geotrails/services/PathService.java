package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.missing;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.PATH;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependencyException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageType;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class PathService {

	@Autowired
	private PathRepository repository;

	@Autowired
	private UserRepository users;

	@Transactional
	public Optional<PathDAO> addPath(PathDAO path) {
		if (repository.existsByTitleAndOwner(path.getTitle(), path.getOwner()))
			throw new ConflictException(alreadyExists(PATH, path.getTitle()));
		existsOrThrow(path.getOwner());
		repository.save(path);
		log.info(created(PATH, path.getTitle()));
		return of(path);
	}

	@Transactional
	public Optional<Void> setPathPics(Long id, MultipartFile[] files) {
		PathDAO path = getPath(id);
		List<String> urls = new ArrayList<>(files.length);
		log.info(files.length + "");
		for (MultipartFile file : files)
			urls.add(CloudStorage.uploadPublic(id + file.getOriginalFilename(), CloudStorageFolder.PATH_PICS,
					CloudStorageType.IMAGES, file));
		path.setPhotos(urls);
		repository.save(path);
		return empty();
	}

	public PathDAO getPath(Long id) {
		Optional<PathDAO> path = repository.findById(id);
		if (path.isPresent()) {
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

	@Async
	public Future<Page<PathDAO>> find(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.pathsPage(by, page, size, order);
		switch (by) {
		case "id":
			return new AsyncResult<Page<PathDAO>>(repository.findAll(pageable));
		case "owner":
			return new AsyncResult<Page<PathDAO>>(repository.findByOwner(value, pageable));
		case "title":
			return new AsyncResult<Page<PathDAO>>(repository.findByTitle(value, pageable));
		case "diff":
			return new AsyncResult<Page<PathDAO>>(repository.findByDiff(Integer.parseInt(value), pageable));
		case "euclidean":
			return new AsyncResult<Page<PathDAO>>(repository.findByEuclidean(Double.parseDouble(value), pageable));
		}
		return null;
	}

	private void existsOrThrow(String owner) {
		if (!users.existsById(owner))
			throw new FailedDependencyException(missing(USER, owner));
	}
}