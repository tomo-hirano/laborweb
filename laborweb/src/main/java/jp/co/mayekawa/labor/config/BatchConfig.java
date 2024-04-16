package jp.co.mayekawa.labor.config;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import jp.co.mayekawa.labor.listener.ReadLaborJobListener;
import jp.co.mayekawa.labor.listener.ReadLaborStepListener;
import jp.co.mayekawa.labor.tasklet.LaborTasklet;

/**
 * バッチ設定。
 */
@Configuration
public class BatchConfig {

	@Autowired
	private LaborTasklet tasklet;

	@Autowired
	private ReadLaborJobListener jobListener;

	@Autowired
	private ReadLaborStepListener stepListener;

	@Autowired
	private JobRepository jobRepository;

	/**
	 * 労務費集計表取込ステップ。
	 * 
	 * @param jobRepository JobRepository
	 * @param transactionManager PlatformTransactionManager
	 * @return 労務費集計表取込ステップ
	 */
	@Bean(name = "readLaborStep")
	public Step readLaborStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
		return new StepBuilder("ReadLaborStep", jobRepository).tasklet(tasklet, transactionManager).listener(stepListener).build();
	}

	/**
	 * 労務費集計表取込ジョブ。
	 * 
	 * @param jobRepository JobRepository
	 * @param readLaborStep 労務費集計表取込ステップ。
	 * @return 労務費集計表取込ジョブ
	 */
	@Bean(name = "readLaborJob")
	public Job readLaborJob(JobRepository jobRepository, @Qualifier(value = "readLaborStep") Step readLaborStep) {
		return new JobBuilder("ReadLaborJob", jobRepository)
				.incrementer(new RunIdIncrementer())
				.listener(jobListener)
				.start(readLaborStep).on(ExitStatus.COMPLETED.getExitCode()).end()
				.from(readLaborStep).on(ExitStatus.STOPPED.getExitCode()).end()
				.from(readLaborStep).on(ExitStatus.FAILED.getExitCode()).fail().end()
				.build();
	}

	/**
	 * JobLancher取得。<br>
	 * 非同期処理を追加するため、JobLauncherを設定する。総研含めたすべてのランチャーはこちらを利用する。
	 * 
	 * @return JobLancher
	 * @throws Exception 例外発生時
	 */
	@Bean(name = "laborJobLauncher")
	public JobLauncher jobLauncher() throws Exception {
		TaskExecutorJobLauncher jobLauncher = new TaskExecutorJobLauncher();
		jobLauncher.setJobRepository(jobRepository);
		jobLauncher.setTaskExecutor(new SimpleAsyncTaskExecutor());
		jobLauncher.afterPropertiesSet();
		return jobLauncher;
	}
}
