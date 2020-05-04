package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.google.cloud.datastore.LatLng;

import pt.unl.fct.di.apdc.geotrails.daos.RiskZoneDAO;

@Repository
public interface RiskZoneRepository extends DatastoreRepository<RiskZoneDAO, Long> {

	Page<RiskZoneDAO> findByLocation(LatLng location, Pageable page);
	
	boolean existsByLocation(LatLng location);
}