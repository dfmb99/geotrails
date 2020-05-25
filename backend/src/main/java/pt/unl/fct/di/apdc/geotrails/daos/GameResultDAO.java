package pt.unl.fct.di.apdc.geotrails.daos;

import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Entity(name = "game result")
@Setter
@Getter
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class GameResultDAO {

	@Id
	private Long id;
	
	private String owner;
	
	@Unindexed
	private List<String> access;
	
	private Long game;
	
	@Unindexed
	private List<ResultDAO> results;
	
}