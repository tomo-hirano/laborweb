package jp.co.mayekawa.labor.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 設定確認・変更画面。
 */
@Data
public class ConfigForm {

	/**
	 * 取込月切替日
	 */
	@NotEmpty
	private String k001;
}
