package pt.unl.fct.di.apdc.geotrails.dtos;

import java.io.Serializable;
import java.util.List;
import com.google.monitoring.v3.TimeSeries;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GCPMetricsDTO implements Serializable {

	private static final long serialVersionUID = 1430340043870660068L;
	
	private List<TimeSeries> series;
}