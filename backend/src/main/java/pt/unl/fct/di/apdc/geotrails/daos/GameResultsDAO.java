package pt.unl.fct.di.apdc.geotrails.daos;

import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.utils.types.Result;

@Entity(name = "game results")
@Setter
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class GameResultsDAO {

	@Id
	private Long id;
	
	private String owner;
	
	@Unindexed
	private List<String> access;
	
	private Long game;
	
	@Unindexed
	private List<Result> results;
	
	
}