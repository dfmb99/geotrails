package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.GameResultsDAO;

@Repository
public interface GameResultRepository extends DatastoreRepository<GameResultsDAO, Long> {

	boolean existsByOwnerAndGame(String owner, Long game);
}