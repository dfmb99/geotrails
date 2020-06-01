package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pt.unl.fct.di.apdc.geotrails.daos.GameResultDAO;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameResultDTO {

	private Long id, game;
	private String owner;
	private List<String> access;
	private List<Long> results;
	
	protected GameResultDTO(GameResultDAO res) {
		this.id = res.getId();
		this.game = res.getGame();
		this.owner = res.getOwner();
		this.access = res.getAccess();
		this.results = res.getResults();
	}
	
	public static GameResultDTO newInstance(GameResultDAO res) {
		return new GameResultDTO(res);
	}
}