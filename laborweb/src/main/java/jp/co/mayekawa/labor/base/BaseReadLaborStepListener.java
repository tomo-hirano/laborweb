package jp.co.mayekawa.labor.base;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

/**
 * 既定労務費集計表取込StepListener。
 */
public abstract class BaseReadLaborStepListener implements StepExecutionListener {

	/**
	 * ロガー
	 */
	private final Logger logger = LoggerFactory.getLogger(this.getClass().getName());

	@Override
	public void beforeStep(StepExecution stepExecution) {
		logger.debug("==================== {} ====================", "STEP開始");
	}

	@Override
	public ExitStatus afterStep(StepExecution stepExecution) {

		logger.debug("==================== {} ====================", "STEP終了");
		
		if (!StringUtils.equals(ExitStatus.COMPLETED.getExitCode(), stepExecution.getExitStatus().getExitCode())
				|| !StringUtils.isEmpty(stepExecution.getExitStatus().getExitDescription())) {
			// ステップが完了以外、もしくは完了だけど説明が存在する場合は、そちらを戻す
			return stepExecution.getExitStatus();
		}

		return ExitStatus.COMPLETED;
	}

}
