package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;

@Repository
public interface QuizzRepository extends DatastoreRepository<QuizzDAO, Long> {
	
	boolean existsByOwnerAndName(String owner, String name);
	
	Page<QuizzDAO> findByOwner(String owner, Pageable page);
	
	Page<QuizzDAO> findByName(String name, Pageable page);
	
	void deleteByOwner(String owner);
}