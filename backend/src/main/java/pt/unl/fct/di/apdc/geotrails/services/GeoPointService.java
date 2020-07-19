package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.GEOPOINT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.retrieved;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Future;
import javax.jdo.annotations.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.google.common.collect.Lists;
import ch.hsr.geohash.BoundingBox;
import ch.hsr.geohash.WGS84Point;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.GeoPointDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.GeoPointRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;
import pt.unl.fct.di.apdc.geotrails.utils.types.LatLng;

@Slf4j
@Service
public class GeoPointService {

	@Autowired
	private GeoPointRepository repository;

	@Transactional
	public Optional<Long> createPoint(GeoPointDAO point) {
		if (repository.existsByTitle(point.getTitle()))
			throw new Conflict409Exception(alreadyExists(GEOPOINT, "title", point.getTitle()));
		repository.save(point);
		log.info(created(GEOPOINT, point.getTitle()));
		return of(point.getId());
	}

	public GeoPointDAO getPoint(Long id) {
		Optional<GeoPointDAO> opt = repository.findById(id);
		if (opt.isPresent()) {
			log.info(got(GEOPOINT, id));
			return opt.get();
		}
		throw new NotFound404Exception(notFound(GEOPOINT, id));
	}

	@Transactional
	public Optional<Void> setPointPics(Long id, MultipartFile[] files) {
		GeoPointDAO point = getPoint(id);
		List<String> urls = point.getPhotos() == null ?  new ArrayList<String>(files.length) : point.getPhotos();
		for (MultipartFile file : files)
			urls.add(CloudStorage.uploadPublic(id + UUID.randomUUID().toString(), CloudStorageFolder.POINT_PICS,
					Long.toString(id), file));
		point.setPhotos(urls);
		repository.save(point);
		return empty();
	}

	@Transactional
	public Optional<Void> deletePoint(Long id) {
		GeoPointDAO point = getPoint(id);
		repository.delete(point);
		log.info(deleted(GEOPOINT, id));
		return empty();
	}

	@Async
	public Future<List<GeoPointDAO>> findCloseby(LatLng southwest, LatLng northeast) {
		List<GeoPointDAO> points = Lists.newArrayList(repository.findAll());
		BoundingBox box = new BoundingBox(new WGS84Point(southwest.getLat(), southwest.getLng()),
				new WGS84Point(northeast.getLat(), northeast.getLng()));
		for (int i = 0; i < points.size();)
			if (!Utils.isClose(points.get(i).getPoint(), box))
				points.remove(i);
			else
				i++;
		log.info(retrieved(GEOPOINT, points.size()));
		return new AsyncResult<List<GeoPointDAO>>(points);
	}

	@Async
	public Future<Page<GeoPointDAO>> find(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.pointsPage(page, by, size, order, orderDir);
		Page<GeoPointDAO> points = null;
		switch (by) {
		case "id":
			points = repository.findAll(pageable);
			break;
		case "type":
			points = repository.findByType(value, pageable);
			break;
		}
		if (points != null)
			log.info(retrieved(GEOPOINT, points.getNumberOfElements()));
		return points == null ? null : new AsyncResult<Page<GeoPointDAO>>(points);
	}
}