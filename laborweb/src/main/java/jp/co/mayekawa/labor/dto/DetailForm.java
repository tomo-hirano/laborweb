package jp.co.mayekawa.labor.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class DetailForm {

	/**
	 * 会計年月
	 */
	@NotEmpty
	private String kkiym;

	/**
	 * 担当者コード
	 */
	@NotEmpty
	private String tancd;

	/**
	 * 備考
	 */
	public String note;
}
