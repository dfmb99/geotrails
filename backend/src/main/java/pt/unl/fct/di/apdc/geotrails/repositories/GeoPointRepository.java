package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import pt.unl.fct.di.apdc.geotrails.daos.GeoPointDAO;

@Repository
public interface GeoPointRepository extends DatastoreRepository<GeoPointDAO, Long> {

	Page<GeoPointDAO> findByType(String type, Pageable page);
	
	boolean existsByTitle(String title);
}