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
	public String configKey;

	/**
	 * 設定値
	 */
	public String configValue;

	/**
	 * 備考
	 */
	public String note;
}
