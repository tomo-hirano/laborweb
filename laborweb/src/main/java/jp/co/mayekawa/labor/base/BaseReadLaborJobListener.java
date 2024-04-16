package jp.co.mayekawa.labor.base;

import java.util.Collection;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;

import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;
import jp.co.mayekawa.labor.model.labor.MykBatchResult;

/**
 * 既定労務費集計表取込JobListener。
 */
public abstract class BaseReadLaborJobListener implements JobExecutionListener {

	/**
	 * ロガー
	 */
	private final Logger logger = LoggerFactory.getLogger(this.getClass().getName());

	/**
	 * バッチ結果Mapper取得処理。
	 * 
	 * @return バッチ結果Mapper
	 */
	abstract protected BatchResultMapperImpl getBatchResultMapper();

	@Override
	public void beforeJob(JobExecution jobExecution) {
		
		logger.debug("==================== {} ====================", "JOB開始");

		// 画面パラメータの取得
		// 画面からのパラメータなので、数値であることは前提とする
		int execYear = Integer.parseInt(jobExecution.getJobParameters().getString("param.execyear"));
		int execMonth = Integer.parseInt(jobExecution.getJobParameters().getString("param.execmonth"));
		String note = jobExecution.getJobParameters().getString("param.note");

		if (execMonth > 12) {
			// パラメータが「」を指定している場合は、月の調整を行う
			execMonth = 12;
		}

		String fiscalYm = String.format("%s%s", String.valueOf(execYear),
				StringUtils.leftPad(String.valueOf(execMonth), 2, "0"));

		MykBatchResult entity = new MykBatchResult();
		entity.setJobExecutionId(jobExecution.getId());
		entity.setStatus(jobExecution.getStatus().name());
		entity.setStartTime(jobExecution.getStartTime());
		entity.setKkiym(fiscalYm);
		entity.setNote(note);

		getBatchResultMapper().insert(entity);
	}

	@Override
	public void afterJob(JobExecution jobExecution) {

		if (ExitStatus.COMPLETED.getExitCode().equals(jobExecution.getExitStatus().getExitCode())) {
			// ステータスが完了していた場合、ステップを確認する

			Collection<StepExecution> stepExecutions = jobExecution.getStepExecutions();

			for (StepExecution stepExecution : stepExecutions) {
				if (!StringUtils.equals(ExitStatus.COMPLETED.getExitCode(), stepExecution.getExitStatus().getExitCode())
						|| !StringUtils.isEmpty(stepExecution.getExitStatus().getExitDescription())) {
					jobExecution.setExitStatus(stepExecution.getExitStatus());
					break;
				}
			}
		}

		ExitStatus exitStatus = jobExecution.getExitStatus();

		MykBatchResult entity = new MykBatchResult();
		entity.setJobExecutionId(jobExecution.getId());
		entity.setEndTime(jobExecution.getEndTime());
		entity.setStatus(jobExecution.getStatus().name());
		entity.setExitCode(exitStatus.getExitCode());
		String exitDescription = exitStatus.getExitDescription();
		if (!StringUtils.isEmpty(exitDescription)) {
			// 注意事項があれば、登録する
			entity.setExitMessage(exitDescription);
		}
		entity.setLastUpdated(jobExecution.getLastUpdated());

		getBatchResultMapper().updateAfterJob(entity);

		logger.debug("==================== {} ====================", "JOB終了");
	}
}
