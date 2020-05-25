package pt.unl.fct.di.apdc.geotrails.dtos;

import java.util.List;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameDTO {

	private Long id;

	private String name, gen, owner;

	private List<Long> questions1, questions2, questions3, questions4;

	private Set<String> users;
	
}