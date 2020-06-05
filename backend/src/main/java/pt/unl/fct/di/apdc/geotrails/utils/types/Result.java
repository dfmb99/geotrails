package pt.unl.fct.di.apdc.geotrails.utils.types;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Entity(name = "result")
@Getter
@Setter
public class Result {

	private String given, expected;
}