package pt.unl.fct.di.apdc.geotrails.utils.types;

import org.springframework.cloud.gcp.data.datastore.core.mapping.Entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "sent")
@Getter
@Setter
public class BadSentiment {
	
	private Long timestamp;
	private String text, type;
	private Double score;
}