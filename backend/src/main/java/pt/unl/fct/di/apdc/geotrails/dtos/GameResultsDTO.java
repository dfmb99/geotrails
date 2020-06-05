package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.GameResultsDAO;
import pt.unl.fct.di.apdc.geotrails.utils.types.Result;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameResultsDTO {

	private Long id, game;
	private String owner;
	private List<String> access;
	private List<Result> results;
	
	protected GameResultsDTO(GameResultsDAO res) {
		this.id = res.getId();
		this.game = res.getGame();
		this.owner = res.getOwner();
		this.access = res.getAccess();
		this.results = res.getResults();
	}
	
	public static GameResultsDTO newInstance(GameResultsDAO res) {
		return new GameResultsDTO(res);
	}
}