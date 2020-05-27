package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.GameResultDAO;

@Repository
public interface GameResultRepository extends DatastoreRepository<GameResultDAO, Long> {

	boolean existsByOwnerAndGame(String owner, Long game);
}