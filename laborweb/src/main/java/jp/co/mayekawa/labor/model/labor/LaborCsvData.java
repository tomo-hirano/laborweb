/**
 * 
 */
package jp.co.mayekawa.labor.model.labor;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

/**
 * CSVレコード。
 */
@Data
@JsonPropertyOrder({ "会計年月", "担当者コード", "日報分類区分", "プロジェクト区分", "プロジェクト番号", "受注番号", "受注行番号", "費用負担部門コード", "作業区分1", "作業区分2", "作業区分3", "作業時間" })
public class LaborCsvData {

	/**
	 * 会計年月
	 */
	@JsonProperty("会計年月")
	public String kkiym;

	/**
	 * 担当者コード
	 */
	@JsonProperty("担当者コード")
	public String tancd;

	/**
	 * 日報分類区分
	 */
	@JsonProperty("日報分類区分")
	public String nipbrityp;

	/**
	 * プロジェクト区分
	 */
	@JsonProperty("プロジェクト区分")
	public String prjcttyp;

	/**
	 * プロジェクト番号
	 */
	@JsonProperty("プロジェクト番号")
	public String prjctno;

	/**
	 * 受注番号
	 */
	@JsonProperty("受注番号")
	public String jcuno;

	/**
	 * 受注行番号
	 */
	@JsonProperty("受注行番号")
	public String jcugyono;

	/**
	 * 費用負担部門コード
	 */
	@JsonProperty("費用負担部門コード")
	public String hiyoftnbmncd;

	/**
	 * 作業区分1
	 */
	@JsonProperty("作業区分1")
	public String sgyotyp1;

	/**
	 * 作業区分2
	 */
	@JsonProperty("作業区分2")
	public String sgyotyp2;

	/**
	 * 作業区分3
	 */
	@JsonProperty("作業区分3")
	public String sgyotyp3;

	/**
	 * 作業時間
	 */
	@JsonIgnore
	public int sgyotime;

	/**
	 * 作業時間(CSV用)
	 */
	@JsonProperty("作業時間")
	public String csvSgyotime;
}
