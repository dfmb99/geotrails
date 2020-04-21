package pt.unl.fct.di.apdc.geotrails.configuration;

import java.lang.reflect.Type;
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

@Configuration
@ConditionalOnClass(Gson.class)
public class GsonConfig {

	@Bean
	public GsonHttpMessageConverter getGson() {
		return new GsonHttpMessageConverter(new GsonBuilder().setPrettyPrinting()
				.registerTypeAdapter(Page.class, new PageAdapter<>())
				.registerTypeAdapter(Key.class, new KeyAdapter())
				.create());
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
}