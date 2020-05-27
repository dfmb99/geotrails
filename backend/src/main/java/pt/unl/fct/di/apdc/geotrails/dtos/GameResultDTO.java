package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameResultDTO {

	private Long id, game;
	private String owner;
	private List<String> access;
	private List<Long> results;
}