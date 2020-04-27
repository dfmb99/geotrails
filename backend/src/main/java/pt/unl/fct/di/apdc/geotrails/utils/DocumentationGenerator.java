package pt.unl.fct.di.apdc.geotrails.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class DocumentationGenerator {

	private static Gson g = new GsonBuilder().setPrettyPrinting().create();

	private static JsonObject handleMethod(String path, Method m) {
		JsonObject method = new JsonObject();
		method.addProperty("name", m.getName());
		String ret = clear(m.getAnnotatedReturnType().getType().toString());
		method.addProperty("return", ret);
		Annotation[] methodA = m.getAnnotations();
		for (Annotation a : methodA) {
			method = handleAnnotation(a, method, path);
		}
		Parameter[] params = m.getParameters();
		JsonArray parameters = new JsonArray();
		for (Parameter p : params) {
			JsonObject obj = new JsonObject();
			obj.addProperty("name", p.getName());
			obj.addProperty("type", clear(p.getType().getName()));
			obj.addProperty("context", "");
			for (Annotation anot : p.getAnnotations()) {
				if (anot instanceof PathVariable) {
					obj.addProperty("stereotype", "PathVariable");
					obj.addProperty("required", true);
				} else if (anot instanceof RequestParam) {
					obj.addProperty("stereotype", "RequestParam");
					if (!((RequestParam) anot).defaultValue().equals("\n\t\t\n\t\t\n\uE000\uE001\uE002\n\t\t\t\t\n")) {
						obj.addProperty("value", ((RequestParam) anot).defaultValue());
						obj.addProperty("required", false);
					} else
						obj.addProperty("required", true);
				} else if (anot instanceof RequestBody) {
					obj.addProperty("stereotype", "RequestBody");
					obj.addProperty("required", true);
				}
			}
			parameters.add(obj);
		}
		method.add("params", parameters);
		return method;
	}

	private static JsonObject handleAnnotation(Annotation a, JsonObject obj, String path) {
		if (a instanceof Async)
			obj.addProperty("async", true);
		else
			obj.addProperty("async", false);
		String spath = "";
		if (a instanceof PutMapping) {
			if (((PutMapping) a).value().length > 0) {
				spath = ((PutMapping) a).value()[0];
			}
			obj.addProperty("method", "PUT");
		} else if (a instanceof PostMapping) {
			if (((PostMapping) a).value().length > 0) {
				spath = ((PostMapping) a).value()[0];
			}
			obj.addProperty("method", "POST");
		} else if (a instanceof DeleteMapping) {
			if (((DeleteMapping) a).value().length > 0) {
				spath = ((DeleteMapping) a).value()[0];
			}
			obj.addProperty("method", "DELETE");
		} else if (a instanceof GetMapping) {
			if (((GetMapping) a).value().length > 0) {
				spath = ((GetMapping) a).value()[0];
			}
			obj.addProperty("method", "GET");
		} else
			return obj;
		obj.addProperty("path", path + spath);
		return obj;
	}

	public void test(Class<?> clazz) {
		JsonObject element = new JsonObject();
		String path = null;
		Annotation[] annotations = clazz.getAnnotations();
		for (Annotation annotation : annotations)
			if (annotation instanceof RequestMapping)
				path = ((RequestMapping) annotation).value()[0];
		element.addProperty("classPath", path);
		Method[] methods = clazz.getDeclaredMethods();
		JsonArray methodsa = new JsonArray(methods.length);
		for (Method m : methods) {
			methodsa.add(handleMethod(path, m));
		}
		element.add("methods", methodsa);
		try {
			FileWriter writer = new FileWriter("E:\\Workspace\\geotrails\\backend\\src\\main\\resources\\"
					+ clazz.getSimpleName().replace("Controller", "") + "Docs.json");
			writer.write(g.toJson(element));
			writer.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static String clear(String s) {
		return s.replaceAll("org.springframework.http.", "").replaceAll("org.springframework.data.domain.", "")
				.replaceAll("pt.unl.fct.di.apdc.geotrails.dtos.", "")
				.replaceAll("pt.unl.fct.di.apdc.geotrails.daos.", "").replaceAll("java.lang.", "")
				.replaceAll("java.util.", "").replaceAll("org.springframework.web.multipart.", "")
				.replaceAll("javax.servlet.http.", "");
	}
}