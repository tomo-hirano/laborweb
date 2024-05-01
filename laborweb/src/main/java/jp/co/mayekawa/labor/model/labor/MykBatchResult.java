package jp.co.mayekawa.labor.model.labor;

import java.time.LocalDateTime;

import org.apache.commons.codec.binary.StringUtils;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;

import lombok.Data;

/**
 * バッチ結果。
 */
@Data
public class MykBatchResult {

	/**
	 * Job実行ID
	 */
	private long jobExecutionId;

	/**
	 * 開始日時
	 */
	private LocalDateTime startTime;

	/**
	 * 終了日時
	 */
	private LocalDateTime endTime;

	/**
	 * 終了ステータス
	 */
	private String status;

	/**
	 * 表示用終了ステータス
	 */
	private String dispStatus;

	/**
	 * 終了コード
	 */
	private String exitCode;

	/**
	 * 表示用終了コード
	 */
	private String dispExitCode;

	/**
	 * 終了メッセージ
	 */
	private String exitMessage;

	/**
	 * 最終更新日
	 */
	private LocalDateTime lastUpdated;

	/**
	 * 会計年月
	 */
	private String kkiym;

	/**
	 * 表示用会計年月
	 */
	private String dispKkiym;

	/**
	 * 備考
	 */
	private String note;

	/**
	 * 詳細表示可否。
	 * 
	 * @return 詳細を表示できる場合はtrue、そうでなければfalse
	 */
	public boolean isViewDetail() {
		return !(StringUtils.equals(BatchStatus.STARTED.name(), this.status)
				|| StringUtils.equals(ExitStatus.FAILED.getExitCode(), this.exitCode)
				|| StringUtils.equals("対象ファイルが存在しなかったため、処理を終了します。", this.exitMessage));
	}
}
