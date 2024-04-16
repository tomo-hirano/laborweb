package jp.co.mayekawa.labor.model.labor;

import lombok.Data;

/**
 * 設定。
 */
@Data
public class MykConfig {

	/**
	 * 設定キー
	 */
	private String configKey;

	/**
	 * 設定値
	 */
	private String configValue;

	/**
	 * 備考
	 */
	private String note;
}
