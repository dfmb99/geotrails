package pt.unl.fct.di.apdc.geotrails.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class EmailChangeDTO {

	private String username, email;
}
