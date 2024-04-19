package jp.co.mayekawa.labor.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 労務費集計表取込画面。
 */
@Data
public class ExecForm {

	/**
	 * 対象年月
	 */
	@NotEmpty
	private String closingDate;

	/**
	 * 対象ディレクトリ
	 */
	private String path;

	/**
	 * 実行メモ
	 */
	@NotEmpty(message = "実行メモは必須です。")
	@Size(max = 20, message = "20文字で入力してください。")
	private String note;
}
