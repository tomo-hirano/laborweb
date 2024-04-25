package jp.co.mayekawa.labor.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 取込結果確認画面
 */
@Data
public class ResultForm {

	/**
	 * 対象年月
	 */
	@NotEmpty
	private String closingDate;

	/**
	 * 実行メモ
	 */
	public String note;
}
