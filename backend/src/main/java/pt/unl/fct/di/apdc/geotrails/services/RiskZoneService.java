package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.RISK;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import java.util.Optional;
import java.util.concurrent.Future;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.google.cloud.datastore.LatLng;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.RiskZoneDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.RiskZoneRepository;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class RiskZoneService {

	@Autowired
	private RiskZoneRepository repository;

	@Transactional
	public Optional<Void> addRiskZone(RiskZoneDAO risk) {
		if (repository.existsByLocation(risk.getLocation()))
			throw new ConflictException(alreadyExists(RISK, "id", risk.getId()));
		repository.save(risk);
		log.info(created(RISK, risk.getId()));
		return empty();
	}

	public RiskZoneDAO getRiskZone(Long id) {
		Optional<RiskZoneDAO> riskZone = repository.findById(id);
		if (riskZone.isPresent()) {
			log.info(created(RISK, id));
			return riskZone.get();
		} else
			throw new NotFoundException(notFound(RISK, id));
	}

	@Transactional
	public Optional<Void> deleteRiskZone(Long id) {
		RiskZoneDAO risk = getRiskZone(id);
		repository.delete(risk);
		log.info(deleted(RISK, id));
		return empty();
	}

	@Async
	public Future<Page<RiskZoneDAO>> find(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.riskPage(page, by, size, order);
		switch (by) {
		case "id":
			return new AsyncResult<Page<RiskZoneDAO>>(repository.findAll(pageable));
		case "location":
			return new AsyncResult<Page<RiskZoneDAO>>(repository.findByLocation(fromString(value), pageable));
		}
		return null;
	}

	private static LatLng fromString(String s) {
		String[] strs = s.split(",");
		return LatLng.of(Double.parseDouble(strs[0]), Double.parseDouble(strs[1]));
	}
}