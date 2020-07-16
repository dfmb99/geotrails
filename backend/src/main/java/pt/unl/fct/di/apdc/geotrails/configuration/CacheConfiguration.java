package pt.unl.fct.di.apdc.geotrails.configuration;

import java.util.Collection;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.Callable;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.google.appengine.api.memcache.Expiration;
import com.google.appengine.api.memcache.MemcacheService;
import com.google.appengine.api.memcache.MemcacheServiceFactory;

@Configuration
@EnableCaching
public class CacheConfiguration {

	@Bean
    public CacheManager cacheManager(Optional<CacheConfigs> cacheConfiguration) {
        MemcacheService memcacheService;
        memcacheService = MemcacheServiceFactory.getMemcacheService("Geotrails-Cache");
        Expiration expiration =  Expiration.byDeltaSeconds(120);
        AppengineCacheManager manager = new AppengineCacheManager(memcacheService, expiration);
        cacheConfiguration.ifPresent(configuration -> configuration.forEach(manager::registerCache));
        return manager;
    }
	
	static class CacheConfigs extends HashMap<String, Expiration> {

		private static final long serialVersionUID = -217951391309393206L;

	}
	
	public static class AppengineCacheManager implements CacheManager {
	    private final MemcacheService service;
	    private final HashMap<String, AppengineCache> caches = new HashMap<>();
	    private final Expiration defaultExpiration;

	    public AppengineCacheManager(MemcacheService service, Expiration defaultExpiration) {
	        this.service = service;
	        this.defaultExpiration = defaultExpiration;
	    }

	    public MemcacheService getMemcacheService() {
	        return service;
	    }

	    @Override
	    public Cache getCache(String name) {
	        Cache cache = caches.get(name);
	        if (cache == null) return createCache(name, defaultExpiration);
	        return cache;
	    }

	    @Override
	    public Collection<String> getCacheNames() {
	        return caches.keySet();
	    }

	    public AppengineCache registerCache(String name, Expiration expiration) {
	        return createCache(name, expiration);
	    }

	    private AppengineCache createCache(String name, Expiration expiration) {
	        AppengineCache cache = new AppengineCache(service, name, expiration);
	        caches.put(name, cache);
	        return cache;
	    }
	}
	
	public static class AppengineCache implements Cache {
	    private final MemcacheService service;
	    private final String name;
	    private final Expiration expiration;

	    public AppengineCache(MemcacheService service, String name, Expiration expiration) {
	        this.service = service;
	        this.name = name;
	        this.expiration = expiration;
	    }

	    @Override
	    public String getName() {
	        return name;
	    }

	    @Override
	    public Object getNativeCache() {
	        return service;
	    }

	    @Override
	    public ValueWrapper get(Object key) {
	        key = getKey(key);
	        Object value = service.get(key);
	        if (value != null || service.contains(key)) return (() -> value);
	        return null;
	    }

		@Override
		@SuppressWarnings("unchecked")
	    public <T> T get(Object key, Class<T> type) {
	        return (T) service.get(getKey(key));
	    }

		@Override
		@SuppressWarnings("unchecked")
	    public <T> T get(Object key, Callable<T> valueLoader) {
	        Object g = service.get(getKey(key));
	        if (g != null) return (T) g;
	        try {
	            return valueLoader.call();
	        } catch (Exception e) {
	            throw new ValueRetrievalException(key, valueLoader, e);
	        }
	    }

	    @Override
	    public void put(Object key, Object value) {
	        service.put(getKey(key), value, expiration);
	    }

	    @Override
	    public ValueWrapper putIfAbsent(Object key, Object value) {
	        if (service.put(getKey(key), value, expiration, MemcacheService.SetPolicy.ADD_ONLY_IF_NOT_PRESENT)) return null;
	        return () -> service.get(getKey(key));
	    }

	    @Override
	    public void evict(Object key) {
	        service.delete(getKey(key));
	    }

	    @Override
	    public void clear() {
	        service.clearAll();
	    }

	    private Object getKey(Object key) {
	    	//if(key instanceof SimpleKey) return key;
	        if (key instanceof String) return name +"-" + key;
	        return new SimpleKey(name, key);
	    }
	}
}