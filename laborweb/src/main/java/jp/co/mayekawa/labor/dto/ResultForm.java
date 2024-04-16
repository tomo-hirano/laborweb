package jp.co.mayekawa.labor.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * バッチ実行結果画面
 */
@Data
public class ResultForm {

	/**
	 * 対象年月
	 */
	@NotEmpty
	private String closingDate;

	/**
	 * 開始日（From）
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	public LocalDate startDateFrom;

	/**
	 * 開始日（To）
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	public LocalDate startDateTo;

	/**
	 * 実行メモ
	 */
	public String note;
}
