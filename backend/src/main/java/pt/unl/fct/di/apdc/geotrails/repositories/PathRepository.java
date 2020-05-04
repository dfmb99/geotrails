package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;

@Repository
public interface PathRepository extends DatastoreRepository<PathDAO, Long> {

	boolean existsByTitleAndOwner(String title, String owner);
}