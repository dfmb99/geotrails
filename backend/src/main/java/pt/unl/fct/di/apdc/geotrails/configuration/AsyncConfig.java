package pt.unl.fct.di.apdc.geotrails.configuration;

import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;

@Configuration
@EnableAsync
public class AsyncConfig extends ThreadPoolTaskExecutor {
	
	private static final long serialVersionUID = -115919148778832055L;

	@Override
	public <T> Future<T> submit(Callable<T> task) {
		ListeningExecutorService executor = MoreExecutors.listeningDecorator(getThreadPoolExecutor());
		try {
			return executor.submit(task);
		} catch(RejectedExecutionException ex) {
			throw new TaskRejectedException("Executor[" + executor + "]", ex);
		}
	}
	
	@Override
	public Future<?> submit(Runnable task) {
		ListeningExecutorService executor = MoreExecutors.listeningDecorator(getThreadPoolExecutor());
		try {
			return executor.submit(task);
		} catch(RejectedExecutionException ex) {
			throw new TaskRejectedException("Executor[" + executor + "]", ex);
		}
	}
	
	@Bean
	@Primary
	public Executor async() {
		AsyncConfig exec = new AsyncConfig();
		exec.setMaxPoolSize(4);
		exec.setQueueCapacity(100);
		exec.setThreadNamePrefix("taskExecutor");
		exec.initialize();
		return exec;
	}
}