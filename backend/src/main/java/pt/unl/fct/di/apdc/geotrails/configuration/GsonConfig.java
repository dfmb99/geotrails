package pt.unl.fct.di.apdc.geotrails.configuration;

import java.lang.reflect.Type;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;
import org.springframework.http.converter.json.GsonHttpMessageConverter;
import com.google.cloud.datastore.Key;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
<<<<<<< HEAD
import com.google.monitoring.v3.Point;
import com.google.monitoring.v3.TimeSeries;
import pt.unl.fct.di.apdc.geotrails.dtos.GCPMetrics;
=======
>>>>>>> parent of 40bb188... 1.4.3

@Configuration
@ConditionalOnClass(Gson.class)
public class GsonConfig {

	@Bean
	public GsonHttpMessageConverter getGson() {
		return new GsonHttpMessageConverter(new GsonBuilder().setPrettyPrinting()
<<<<<<< HEAD
				.registerTypeAdapter(Page.class, new PageAdapter<>()).registerTypeAdapter(Key.class, new KeyAdapter())
				.registerTypeAdapter(GCPMetrics.class, new TimeSeriesAdapter()).create());
=======
				.registerTypeAdapter(Page.class, new PageAdapter<>())
				.registerTypeAdapter(Key.class, new KeyAdapter())
				.create());
>>>>>>> parent of 40bb188... 1.4.3
	}

	static class KeyAdapter implements JsonSerializer<Key> {

		@Override
		public JsonElement serialize(Key src, Type typeOfSrc, JsonSerializationContext context) {
			JsonPrimitive json = new JsonPrimitive(src.getParent().getName());
			return json;
		}
	}

	static class PageAdapter<T> implements JsonSerializer<Page<T>> {

		@Override
		public JsonElement serialize(Page<T> src, Type typeOfSrc, JsonSerializationContext context) {
			JsonObject object = new JsonObject();
			object.addProperty("pageSize", src.getSize());
			object.addProperty("page", src.getNumber());
			object.addProperty("elements", src.getNumberOfElements());
			object.addProperty("totalPages", src.getTotalPages());
			object.addProperty("total", src.getTotalElements());
			JsonArray array = new JsonArray();
			src.getContent().forEach((item) -> array.add(context.serialize(item)));
			object.add("content", array);
			return object;
		}
	}
<<<<<<< HEAD

	static class TimeSeriesAdapter implements JsonSerializer<GCPMetrics> {

		@Override
		public JsonElement serialize(GCPMetrics source, Type typeOfSrc, JsonSerializationContext context) {
			List<TimeSeries> src = source.getSeries();
			JsonArray array = new JsonArray();
			for (int i = 0; i < src.get(0).getPointsList().size(); i++) {
				JsonObject object = new JsonObject();
				for (int j = 0; j < src.size(); j++) {
					TimeSeries ts = src.get(j);
					List<Point> pts = ts.getPointsList();
					String tag = ts.getMetric().getLabelsMap().get("state");
					if (tag.equals(""))
						continue;
					object.addProperty("timestamp", pts.get(i).getInterval().getStartTime().getSeconds());
					object.addProperty(tag, pts.get(i).getValue().getDoubleValue());
				}
				array.add(object);
			}
			return array;
		}
	}
=======
>>>>>>> parent of 40bb188... 1.4.3
}