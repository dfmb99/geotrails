package pt.unl.fct.di.apdc.geotrails.configuration;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import com.google.appengine.api.memcache.Expiration;
import pt.unl.fct.di.apdc.geotrails.configuration.CacheConfiguration.AppengineCache;
import pt.unl.fct.di.apdc.geotrails.configuration.CacheConfiguration.AppengineCacheManager;

@Component
public class CacheFilter implements Filter {

	@Autowired
	private CacheManager caches;
	
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest servletRequest = (HttpServletRequest) request;
        HttpServletResponse servletResponse = (HttpServletResponse) response;
        this.caches = (AppengineCacheManager) caches;
        String ip = getClientIP(servletRequest);
		Cache cache = (AppengineCache) caches.getCache("user-requests");
		if(cache == null)
			cache = ((AppengineCacheManager) caches).registerCache("user-requests", Expiration.byDeltaSeconds(60));
		Integer i = cache.get(ip, Integer.class);
		if(i == null) i = 0;
		if(i > 50) {
			servletResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
			servletResponse.getWriter().write("Too many requests");
			return;
		}
		i++;
		cache.put(ip, i);
		chain.doFilter(request, response);
	}

	private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null){
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
	
	@Override
	public void init(FilterConfig filterConfig) throws ServletException {}
	
	@Override
	public void destroy() {}
}
