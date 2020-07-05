package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;

@Repository
public interface GroupRepository extends DatastoreRepository<GroupDAO, Long> {

	boolean existsByOwnerAndName(String owner, String name);
	
	Page<GroupDAO> findByOwner(String owner, Pageable page);
	
	Page<GroupDAO> findByName(String name, Pageable page);
}