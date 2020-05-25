package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.GameDAO;

@Repository
public interface GameRepository extends DatastoreRepository<GameDAO, Long> {
	
	Page<GameDAO> findByOwner(String owner, Pageable page);
	
	Page<GameDAO> findByName(String name, Pageable page);
}