package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.List;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;

@Repository
public interface LogRepository extends DatastoreRepository<LogDAO, String> {

	Page<LogDAO> findByUsername(String username, Pageable page);
	
	List<LogDAO> findByLoginInstantLessThan(Long instant);
}