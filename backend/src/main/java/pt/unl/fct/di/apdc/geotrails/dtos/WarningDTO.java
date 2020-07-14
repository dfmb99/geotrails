package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class WarningDTO {

	private String username, cause, decision;
	private boolean banned;
	
}