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
import pt.unl.fct.di.apdc.geotrails.daos.RiskZoneDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.ConflictException;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFoundException;
import pt.unl.fct.di.apdc.geotrails.repositories.RiskZoneRepository;

@Service
@Slf4j
public class RiskZoneService {

	@Autowired
	private RiskZoneRepository repository;
	
	@Transactional
	public Optional<Void> addRiskZone(RiskZoneDAO risk) {
		if(repository.existsByLocation(risk.getLocation()))
			throw new ConflictException(alreadyExists(RISK, risk.getId()));
		repository.save(risk);
		log.info(created(RISK, risk.getId()));
		return empty();
	}
	
	public RiskZoneDAO getRiskZone(Long id) {
		Optional<RiskZoneDAO> riskZone = repository.findById(id);
		if(riskZone.isPresent()) {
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
}