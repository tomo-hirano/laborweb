package jp.co.mayekawa.labor.config;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import jp.co.mayekawa.labor.listener.MykriReadLaborJobListener;
import jp.co.mayekawa.labor.listener.MykriReadLaborStepListener;
import jp.co.mayekawa.labor.tasklet.MykriLaborTasklet;

/**
 * 総研向けバッチ設定。
 */
@Configuration
public class MykriBatchConfig {

	@Autowired
	private MykriLaborTasklet tasklet;

	@Autowired
	private MykriReadLaborJobListener jobListener;

	@Autowired
	private MykriReadLaborStepListener stepListener;

	@Bean(name = "mykriReadLaborStep")
	public Step mykriReadLaborStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("MykriReadLaborStep", jobRepository).tasklet(tasklet, transactionManager).listener(stepListener).build();
	}

	@Bean(name = "mykriReadLaborJob")
	public Job mykriReadLaborJob(JobRepository jobRepository,
			@Qualifier(value = "mykriReadLaborStep") Step mykriReadLaborStep) {
		return new JobBuilder("MykriReadLaborJob", jobRepository)
				.incrementer(new RunIdIncrementer())
				.listener(jobListener)
				.start(mykriReadLaborStep).on(ExitStatus.COMPLETED.getExitCode()).end()
				.from(mykriReadLaborStep).on(ExitStatus.STOPPED.getExitCode()).end()
				.from(mykriReadLaborStep).on(ExitStatus.FAILED.getExitCode()).fail().end()
				.build();
	}
}
