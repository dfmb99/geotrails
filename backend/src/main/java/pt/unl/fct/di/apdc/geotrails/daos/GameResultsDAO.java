package pt.unl.fct.di.apdc.geotrails.daos;

import java.util.LinkedList;
import java.util.List;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;
import org.springframework.cloud.gcp.data.datastore.core.mapping.Unindexed;
import org.springframework.data.annotation.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.dtos.GameResultsDTO;
import pt.unl.fct.di.apdc.geotrails.utils.types.Result;

@Setter
@Getter
@Entity(name = "game results")
public class GameResultsDAO {

	@Id
	private Long id;
	
	private String owner;
	
	@Unindexed
	private List<String> access;
	
	private Long game;
	
	@Unindexed
	private List<Result> results;
	
	protected GameResultsDAO(GameResultsDTO dto) {
		this.id = null;
		this.owner = dto.getOwner();
		this.game = dto.getGame();
		this.access = new LinkedList<>();
		this.results = new LinkedList<>();
	}
	
	public static GameResultsDAO newInstance(GameResultsDTO dto) {
		return new GameResultsDAO(dto);
	}
}